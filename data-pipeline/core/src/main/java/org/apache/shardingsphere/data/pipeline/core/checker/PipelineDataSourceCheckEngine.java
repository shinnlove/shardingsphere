/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.shardingsphere.data.pipeline.core.checker;

import org.apache.shardingsphere.data.pipeline.core.exception.job.PrepareJobWithTargetTableNotEmptyException;
import org.apache.shardingsphere.data.pipeline.core.sqlbuilder.sql.PipelinePrepareSQLBuilder;
import org.apache.shardingsphere.database.connector.core.checker.DialectDatabasePrivilegeChecker;
import org.apache.shardingsphere.database.connector.core.checker.PrivilegeCheckType;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.external.sql.type.wrapper.SQLWrapperException;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedTable;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

/**
 * 数据管道中的{@code PipelineDataSourceCheckEngine}，保存数据库方言类型、{@code sqlBuilder}。
 * Pipeline data source check engine.
 */
public final class PipelineDataSourceCheckEngine {
    
    private final DatabaseType databaseType;
    
    private final PipelinePrepareSQLBuilder sqlBuilder;
    
    /**
     * 初始化 {@code sqlBuilder}，由 {@code PipelinePrepareSQLBuilder} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     */
    public PipelineDataSourceCheckEngine(final DatabaseType databaseType) {
        this.databaseType = databaseType;
        sqlBuilder = new PipelinePrepareSQLBuilder(databaseType);
    }
    
    /**
     * 检查连接。
     * Check data source connections.
     *
     * @param dataSource 数据源 (data source)
     * @throws SQLWrapperException SQL wrapper exception
     */
    public void checkConnection(final DataSource dataSource) {
        try {
            dataSource.getConnection().close();
        } catch (final SQLException ex) {
            throw new SQLWrapperException(ex);
        }
    }
    
    /**
     * 检查来源数据源。
     * Check source data source.
     *
     * @param dataSource 数据源 (to be checked source data source)
     */
    public void checkSourceDataSource(final DataSource dataSource) {
        checkConnection(dataSource);
        DatabaseTypedSPILoader.findService(DialectDatabasePrivilegeChecker.class, databaseType).ifPresent(optional -> optional.check(dataSource, PrivilegeCheckType.PIPELINE));
        DatabaseTypedSPILoader.findService(DialectPipelineDatabaseVariableChecker.class, databaseType).ifPresent(optional -> optional.check(dataSource));
    }
    
    /**
     * 检查目标数据源。
     * Check target data source.
     *
     * @param dataSource 数据源 (to be checked target data sources)
     * @param qualifiedTables qualified tables
     */
    public void checkTargetDataSource(final DataSource dataSource, final Collection<QualifiedTable> qualifiedTables) {
        checkConnection(dataSource);
        checkEmptyTable(dataSource, qualifiedTables);
    }
    
    /**
     * 检查空表.
     *
     * @param dataSource 数据源
     * @param qualifiedTables qualified tables
     * @throws SQLWrapperException 命中方法体中的异常分支
     */
    private void checkEmptyTable(final DataSource dataSource, final Collection<QualifiedTable> qualifiedTables) {
        try {
            for (QualifiedTable qualifiedTable : qualifiedTables) {
                ShardingSpherePreconditions.checkState(checkEmptyTable(dataSource, qualifiedTable), () -> new PrepareJobWithTargetTableNotEmptyException(qualifiedTable.getTableName()));
            }
        } catch (final SQLException ex) {
            throw new SQLWrapperException(ex);
        }
    }
    
    /**
     * 检查空表。
     * Check whether empty table.
     *
     * @param dataSource 数据源 (data source)
     * @param qualifiedTable qualified table
     * @return empty or not
     * @throws SQLException if there's database operation failure
     */
    public boolean checkEmptyTable(final DataSource dataSource, final QualifiedTable qualifiedTable) throws SQLException {
        String sql = sqlBuilder.buildCheckEmptyTableSQL(qualifiedTable.getSchemaName(), qualifiedTable.getTableName());
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()) {
            return !resultSet.next();
        }
    }
}

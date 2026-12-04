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

package org.apache.shardingsphere.proxy.backend.mysql.connector.jdbc;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.DialectJdbcQueryResultFactory;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.BitSet;
import java.util.Optional;

/**
 * 通过 {@link DialectJdbcQueryResultFactory} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * JDBC query result factory for native MySQL YEAR values.
 */
public final class MySQLJdbcQueryResultFactory implements DialectJdbcQueryResultFactory {
    
    /**
     * 满足 {@code !"MySQL".equals(storageType.getType())}时返回 {@code Optional.empty()}.
     *
     * @see DialectJdbcQueryResultFactory#create
     */
    @Override
    @HighFrequencyInvocation
    public Optional<QueryResult> create(final ResultSet resultSet, final ConnectionMode connectionMode, final DatabaseType storageType) throws SQLException {
        if (!"MySQL".equals(storageType.getType())) {
            return Optional.empty();
        }
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();
        int firstYearColumnIndex = findFirstYearColumnIndex(metaData, columnCount);
        if (0 == firstYearColumnIndex) {
            return Optional.empty();
        }
        BitSet yearColumnIndexes = new BitSet(columnCount + 1);
        yearColumnIndexes.set(firstYearColumnIndex);
        for (int columnIndex = firstYearColumnIndex + 1; columnIndex <= columnCount; columnIndex++) {
            if ("YEAR".equalsIgnoreCase(metaData.getColumnTypeName(columnIndex))) {
                yearColumnIndexes.set(columnIndex);
            }
        }
        return Optional.of(new MySQLYearQueryResult(resultSet, connectionMode, storageType, yearColumnIndexes));
    }
    
    /**
     * 为 {@link #create} 计算所需结果，返回路径使用 {@code 0}.
     *
     * @param metaData 元数据
     * @param columnCount 列数量
     * @return {@code int} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private int findFirstYearColumnIndex(final ResultSetMetaData metaData, final int columnCount) throws SQLException {
        for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
            if ("YEAR".equalsIgnoreCase(metaData.getColumnTypeName(columnIndex))) {
                return columnIndex;
            }
        }
        return 0;
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}

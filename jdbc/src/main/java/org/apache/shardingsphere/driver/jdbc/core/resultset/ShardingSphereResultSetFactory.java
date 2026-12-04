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

package org.apache.shardingsphere.driver.jdbc.core.resultset;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.merge.MergeEngine;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.query.QueryContext;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 把各目标返回的 QueryResult 接到归并引擎，向 JDBC 调用方暴露可按逻辑列读取的 ResultSet。
 * ShardingSphere result set factory.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
public final class ShardingSphereResultSetFactory {
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    private final Collection<Statement> statements;
    
    /**
     * 将物理结果集与 MergeEngine 返回的归并游标组合成 JDBC 结果集，保留逻辑语句和列标签映射。
     * Create new instance of shardingSphere result set.
     *
     * @param database 数据库 (database)
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @param queryResults 各目标返回的查询结果 (query results)
     * @param statement 语句 (statement)
     * @param columnLabelAndIndexMap 结果列标签与下标的映射 column label and index map, or {@code null} to build it from result set metadata
     * @return JDBC 结果集 (created instance)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public ResultSet newInstance(final ShardingSphereDatabase database, final QueryContext queryContext, final List<QueryResult> queryResults,
                                 final Statement statement, final Map<String, Integer> columnLabelAndIndexMap) throws SQLException {
        List<ResultSet> resultSets = getResultSets(queryResults);
        MergedResult mergedResult = new MergeEngine(metaData, database, props, connectionContext).merge(queryResults, queryContext);
        return new ShardingSphereResultSet(resultSets, mergedResult, statement, queryContext.getSqlStatementContext(), columnLabelAndIndexMap);
    }
    
    /**
     * 结果非空时返回 {@code result}.
     *
     * @param queryResults 各目标返回的查询结果
     * @return 结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private List<ResultSet> getResultSets(final Collection<QueryResult> queryResults) throws SQLException {
        List<ResultSet> result = new ArrayList<>(statements.size());
        for (QueryResult each : queryResults) {
            Optional<ResultSet> jdbcResultSet = each.getJDBCResultSet();
            jdbcResultSet.ifPresent(result::add);
        }
        if (!result.isEmpty()) {
            return result;
        }
        for (Statement each : statements) {
            ResultSet resultSet = each.getResultSet();
            if (null != resultSet) {
                result.add(resultSet);
            }
        }
        return result;
    }
}

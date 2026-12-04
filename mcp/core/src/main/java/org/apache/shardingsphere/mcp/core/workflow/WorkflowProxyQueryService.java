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

package org.apache.shardingsphere.mcp.core.workflow;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.mcp.api.exception.MCPUnavailableException;
import org.apache.shardingsphere.mcp.core.session.MCPSessionManager;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapability;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapabilityProvider;
import org.apache.shardingsphere.mcp.support.database.exception.DatabaseCapabilityNotFoundException;
import org.apache.shardingsphere.mcp.support.database.exception.MCPDatabaseQueryFailedException;
import org.apache.shardingsphere.mcp.support.database.exception.MCPJDBCErrorCategory;
import org.apache.shardingsphere.mcp.support.database.exception.MCPJDBCExceptionClassifier;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseConfiguration;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureQueryFacade;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowSQLUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * MCP 服务中的{@code WorkflowProxyQueryService}，保存{@code sessionManager}、{@code databaseCapabilityProvider}。
 * Direct query service for Proxy-backed workflow reads.
 */
@RequiredArgsConstructor
public final class WorkflowProxyQueryService implements MCPFeatureQueryFacade {
    
    private final MCPSessionManager sessionManager;
    
    private final MCPDatabaseCapabilityProvider databaseCapabilityProvider;
    
    /**
     * 此方法实现 {@link MCPFeatureQueryFacade#query} 定义的契约.
     */
    @Override
    public List<Map<String, Object>> query(final String databaseName, final String sql) {
        String actualDatabaseName = WorkflowSQLUtils.normalizeIdentifier(databaseName);
        try (
                Connection connection = openConnection(actualDatabaseName);
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            return extractRows(resultSet);
        } catch (final SQLException ex) {
            throw createQueryFailedException(actualDatabaseName, ex);
        }
    }
    
    /**
     * 此方法实现 {@link MCPFeatureQueryFacade#queryWithAnyDatabase} 定义的契约.
     */
    @Override
    public List<Map<String, Object>> queryWithAnyDatabase(final String sql) {
        String databaseName = sessionManager.getTransactionResourceManager().getRuntimeDatabases().keySet().stream().findFirst()
                .orElseThrow(() -> new MCPUnavailableException("No runtime database is configured."));
        return query(databaseName, sql);
    }
    
    /**
     * 在此实现中调用 {@code getDatabaseCapability}.
     *
     * @see MCPFeatureQueryFacade#checkDatabaseCapability
     */
    @Override
    public void checkDatabaseCapability(final String databaseName) {
        getDatabaseCapability(databaseName);
    }
    
    /**
     * 此方法实现 {@link MCPFeatureQueryFacade#isSameIdentifier} 定义的契约.
     */
    @Override
    public boolean isSameIdentifier(final String databaseName, final IdentifierScope identifierScope, final String identifier, final String existingIdentifier) {
        return WorkflowSQLUtils.isSameIdentifier(getDatabaseCapability(databaseName).getIdentifierContext(), identifierScope, identifier, existingIdentifier);
    }
    
    /**
     * 为 {@link #query} 计算所需结果，返回路径使用 {@code new MCPDatabaseQueryFailedException(category, cause)}.
     *
     * @param databaseName 逻辑数据库名称
     * @param cause cause
     * @return {@code MCPDatabaseQueryFailedException} 类型的结果
     */
    private MCPDatabaseQueryFailedException createQueryFailedException(final String databaseName, final SQLException cause) {
        Optional<MCPDatabaseCapability> databaseCapability = databaseCapabilityProvider.provide(databaseName);
        MCPJDBCErrorCategory category = databaseCapability.isPresent()
                ? MCPJDBCExceptionClassifier.classify(databaseCapability.get().getDatabaseType(), cause)
                : MCPJDBCExceptionClassifier.classify(cause);
        return new MCPDatabaseQueryFailedException(category, cause);
    }
    
    /**
     * {@code runtimeDatabaseConfig}为空时抛出 {@code MCPUnavailableException}.
     *
     * @param databaseName 逻辑数据库名称
     * @return 数据库连接
     * @throws SQLException 处理过程中抛出此异常
     * @throws MCPUnavailableException 命中方法体中的异常分支
     */
    private Connection openConnection(final String databaseName) throws SQLException {
        RuntimeDatabaseConfiguration runtimeDatabaseConfig = sessionManager.getTransactionResourceManager().getRuntimeDatabases().get(databaseName);
        if (null == runtimeDatabaseConfig) {
            throw new MCPUnavailableException(String.format("Database `%s` is not configured.", databaseName));
        }
        return runtimeDatabaseConfig.openConnection(databaseName);
    }
    
    /**
     * 由 {@link #checkDatabaseCapability} 和 {@link #isSameIdentifier} 复用该处理步骤.
     *
     * @param databaseName 逻辑数据库名称
     * @return {@code MCPDatabaseCapability} 类型的结果
     */
    private MCPDatabaseCapability getDatabaseCapability(final String databaseName) {
        return databaseCapabilityProvider.provide(WorkflowSQLUtils.normalizeIdentifier(databaseName)).orElseThrow(DatabaseCapabilityNotFoundException::new);
    }
    
    /**
     * 提取数据行.
     *
     * @param resultSet JDBC 结果集
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<Map<String, Object>> extractRows(final ResultSet resultSet) throws SQLException {
        ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
        List<Map<String, Object>> result = new LinkedList<>();
        while (resultSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>(resultSetMetaData.getColumnCount(), 1F);
            for (int index = 1; index <= resultSetMetaData.getColumnCount(); index++) {
                row.put(resultSetMetaData.getColumnLabel(index).toLowerCase(Locale.ENGLISH), resultSet.getObject(index));
            }
            result.add(row);
        }
        return result;
    }
    
}

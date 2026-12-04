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

package org.apache.shardingsphere.proxy.frontend.mysql.command.query.binary.prepare;

import com.google.common.base.Throwables;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.connection.kernel.KernelProcessor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.PreparedStatementMetadataResolutionException;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContextBuilder;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rewrite.SQLRewriteEntry;
import org.apache.shardingsphere.infra.rewrite.engine.result.SQLRewriteResult;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.engine.SQLRouteEngine;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.proxy.backend.connector.ProxyDatabaseConnectionManager;
import org.apache.shardingsphere.proxy.backend.context.ProxyContext;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.frontend.mysql.command.query.binary.MySQLServerPreparedStatement;

import javax.annotation.Nullable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 从 {@link #createMetadataExecutionUnits} 可进入Proxy 前端协议的处理逻辑。
 * Metadata factory for MySQL prepared statements.
 */
@HighFrequencyInvocation
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MySQLPreparedStatementMetadataFactory {
    
    /**
     * 取 {@code load} 的返回值作为本次调用结果。
     * Load actual prepared statement for metadata access.
     *
     * @param connectionSession 客户端连接会话 (connection session)
     * @param preparedStatement 预编译语句 (prepared statement)
     * @return actual prepared statement
     * @throws SQLException SQL exception
     */
    public static PreparedStatement load(final ConnectionSession connectionSession, final MySQLServerPreparedStatement preparedStatement) throws SQLException {
        return load(connectionSession, preparedStatement, false);
    }
    
    /**
     * 本方法包含 {@link QueryContext}、{@link KernelProcessor}、{@link PreparedStatementMetadataResolutionException} 的构造逻辑。
     * Load actual prepared statement with storage filtering.
     *
     * @param connectionSession 客户端连接会话 (connection session)
     * @param preparedStatement 预编译语句 (prepared statement)
     * @param mysqlOnly whether to restrict metadata access to MySQL storage
     * @return prepared statement, or null when MySQL storage is required but not selected
     * @throws SQLException SQL exception
     */
    @Nullable
    static PreparedStatement load(final ConnectionSession connectionSession, final MySQLServerPreparedStatement preparedStatement, final boolean mysqlOnly) throws SQLException {
        ShardingSphereMetaData metaData = ProxyContext.getInstance().getContextManager().getMetaDataContexts().getMetaData();
        QueryContext queryContext = new QueryContext(preparedStatement.getSqlStatementContext(), preparedStatement.getSql(),
                Collections.emptyList(), preparedStatement.getHintValueContext(), connectionSession.getConnectionContext(), metaData);
        Collection<ExecutionUnit> executionUnits = mysqlOnly
                ? createMetadataExecutionUnits(queryContext, metaData)
                : new KernelProcessor().generateExecutionContext(queryContext, metaData.getGlobalRuleMetaData(), metaData.getProps()).getExecutionUnits();
        ShardingSpherePreconditions.checkNotEmpty(executionUnits, () -> new PreparedStatementMetadataResolutionException("no execution unit was generated"));
        ExecutionUnit executionUnit = executionUnits.iterator().next();
        if (mysqlOnly && !"MySQL".equals(queryContext.getUsedDatabase().getResourceMetaData().getStorageUnits().get(executionUnit.getDataSourceName()).getStorageType().getType())) {
            return null;
        }
        ProxyDatabaseConnectionManager databaseConnectionManager = connectionSession.getDatabaseConnectionManager();
        List<Connection> connections = databaseConnectionManager.getConnections(
                queryContext.getUsedDatabase().getName(), executionUnit.getDataSourceName(), 0, 1, ConnectionMode.CONNECTION_STRICTLY);
        ShardingSpherePreconditions.checkNotEmpty(connections,
                () -> new PreparedStatementMetadataResolutionException("no backend connection was acquired"));
        Connection connection = connections.iterator().next();
        return mysqlOnly ? createNativePreparedStatement(connection, executionUnit.getSqlUnit().getSql()) : connection.prepareStatement(executionUnit.getSqlUnit().getSql());
    }
    
    /**
     * 创建元数据待执行的物理 SQL 单元.构造过程使用 {@link SQLRouteEngine}.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param metaData 元数据
     * @return 结果集合，元素类型为 {@code ExecutionUnit}
     */
    private static Collection<ExecutionUnit> createMetadataExecutionUnits(final QueryContext queryContext, final ShardingSphereMetaData metaData) {
        ShardingSphereDatabase database = queryContext.getUsedDatabase();
        RouteContext routeContext = new SQLRouteEngine(database.getRuleMetaData().getRules(), metaData.getProps()).route(queryContext, metaData.getGlobalRuleMetaData(), database);
        QueryContext rewriteQueryContext = new QueryContext(queryContext.getSqlStatementContext(), queryContext.getSql(),
                Collections.nCopies(queryContext.getSqlStatementContext().getSqlStatement().getParameterCount(), null), queryContext.getHintValueContext(), queryContext.getConnectionContext(),
                metaData);
        SQLRewriteResult rewriteResult = new SQLRewriteEntry(database, metaData.getGlobalRuleMetaData(), metaData.getProps()).rewrite(rewriteQueryContext, routeContext);
        return ExecutionContextBuilder.build(database, rewriteResult, queryContext.getSqlStatementContext());
    }
    
    /**
     * 创建原生预编译语句.
     *
     * @param connection 数据库连接
     * @param sql SQL
     * @return 预编译语句
     * @throws SQLException 处理过程中抛出此异常
     */
    private static PreparedStatement createNativePreparedStatement(final Connection connection, final String sql) throws SQLException {
        try {
            Method nativePrepareMethod = connection.getMetaData().getDriverMajorVersion() >= 8
                    ? Class.forName("com.mysql.cj.jdbc.JdbcConnection").getMethod("serverPrepareStatement", String.class)
                    : Class.forName("com.mysql.jdbc.Connection").getMethod("serverPrepareStatement", String.class);
            return (PreparedStatement) nativePrepareMethod.invoke(connection.unwrap(nativePrepareMethod.getDeclaringClass()), sql);
        } catch (final InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            Throwables.throwIfUnchecked(cause);
            throw (SQLException) cause;
        } catch (final ReflectiveOperationException ex) {
            throw new SQLException("Can not prepare native MySQL result metadata.", ex);
        }
    }
}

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

package org.apache.shardingsphere.proxy.backend.connector;

import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DDLCommitPolicy;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.database.exception.core.SQLExceptionTransformEngine;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSetMetaData;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSetUtils;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CursorHeldSQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CursorStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.connection.kernel.KernelProcessor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.EmptyStorageUnitException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.rule.EmptyRuleException;
import org.apache.shardingsphere.infra.executor.checker.PushDownSQLExecutionCheckEngine;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContext;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.SQLExecutorExceptionHandler;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.result.ExecuteResult;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.stream.JDBCStreamQueryResult;
import org.apache.shardingsphere.infra.executor.sql.execute.result.update.UpdateResult;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.DriverExecutionPrepareEngine;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.StatementOption;
import org.apache.shardingsphere.infra.merge.MergeEngine;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.merge.result.impl.stream.IteratorStreamMergedResult;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.util.SystemSchemaUtils;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;
import org.apache.shardingsphere.infra.session.connection.cursor.CursorConnectionContext;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.metadata.MetaDataContexts;
import org.apache.shardingsphere.mode.metadata.refresher.federation.FederationMetaDataRefreshEngine;
import org.apache.shardingsphere.mode.metadata.refresher.pushdown.PushDownMetaDataRefreshEngine;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.callback.ProxyJDBCExecutorCallback;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.callback.ProxyJDBCExecutorCallbackFactory;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.statement.JDBCBackendStatement;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.transaction.ProxyBackendTransactionManager;
import org.apache.shardingsphere.proxy.backend.context.ProxyContext;
import org.apache.shardingsphere.proxy.backend.response.data.QueryResponseCell;
import org.apache.shardingsphere.proxy.backend.response.data.QueryResponseRow;
import org.apache.shardingsphere.proxy.backend.response.header.ResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryHeader;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryHeaderBuilderEngine;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.update.UpdateResponseHeader;
import org.apache.shardingsphere.proxy.backend.session.transaction.TransactionStatus;
import org.apache.shardingsphere.proxy.backend.util.TransactionUtils;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.cursor.CursorNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.CursorSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CloseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sqlfederation.context.SQLFederationContext;
import org.apache.shardingsphere.transaction.api.TransactionType;
import org.apache.shardingsphere.transaction.implicit.ImplicitTransactionCallback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proxy 对普通数据库请求的执行入口。先判断是否走联邦执行，常规路径由 KernelProcessor 生成执行上下文，再将结果组织为协议层需要的响应。
 * Standard database proxy connector.
 */
public final class StandardDatabaseProxyConnector implements DatabaseProxyConnector {
    
    private final JDBCDriverType driverType;
    
    /** 本次查询的语句、实参及连接上下文.  */
    private final QueryContext queryContext;
    
    /** 后端连接管理器.  */
    private final ProxyDatabaseConnectionManager databaseConnectionManager;
    
    /** 管理当前实例元数据和运行状态的上下文.  */
    private final ContextManager contextManager;
    
    /** 数据库.  */
    private final ShardingSphereDatabase database;
    
    private final boolean containsDerivedProjections;
    
    private final ProxySQLExecutor proxySQLExecutor;
    
    private final Collection<Statement> cachedStatements = Collections.newSetFromMap(new ConcurrentHashMap<>());
    
    private final Collection<ResultSet> cachedResultSets = Collections.newSetFromMap(new ConcurrentHashMap<>());
    
    private List<QueryHeader> queryHeaders;
    
    /** 归并后的结果游标.  */
    private MergedResult mergedResult;
    
    /**
     * 由 {@code ProxyContext.getInstance().getContextManager()} 初始化 {@code contextManager}.
     *
     * @param driverType 驱动类型
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param databaseConnectionManager 后端连接管理器
     */
    public StandardDatabaseProxyConnector(final JDBCDriverType driverType, final QueryContext queryContext, final ProxyDatabaseConnectionManager databaseConnectionManager) {
        this.driverType = driverType;
        this.queryContext = queryContext;
        this.databaseConnectionManager = databaseConnectionManager;
        contextManager = ProxyContext.getInstance().getContextManager();
        database = queryContext.getUsedDatabase();
        SQLStatementContext sqlStatementContext = queryContext.getSqlStatementContext();
        checkBackendReady(sqlStatementContext);
        containsDerivedProjections = sqlStatementContext instanceof SelectStatementContext && ((SelectStatementContext) sqlStatementContext).containsDerivedProjections();
        if (sqlStatementContext.getSqlStatement().getAttributes().findAttribute(CursorSQLStatementAttribute.class).isPresent()) {
            prepareCursorStatementContext(sqlStatementContext);
        }
        proxySQLExecutor = new ProxySQLExecutor(driverType, databaseConnectionManager, this, sqlStatementContext);
    }
    
    private void checkBackendReady(final SQLStatementContext sqlStatementContext) {
        boolean isSystemSchema = SystemSchemaUtils.containsSystemSchema(sqlStatementContext.getSqlStatement().getDatabaseType(), sqlStatementContext.getTablesContext().getSchemaNames(), database);
        ShardingSpherePreconditions.checkState(isSystemSchema || database.containsDataSource(), () -> new EmptyStorageUnitException(database.getName()));
        ShardingSpherePreconditions.checkState(isSystemSchema || database.isComplete(), () -> new EmptyRuleException(database.getName()));
    }
    
    private void prepareCursorStatementContext(final SQLStatementContext sqlStatementContext) {
        Optional<CursorNameSegment> cursorName = sqlStatementContext.getSqlStatement().getAttributes().getAttribute(CursorSQLStatementAttribute.class).getCursorName();
        cursorName.ifPresent(optional -> prepareCursorStatementContext(sqlStatementContext, optional.getIdentifier().getValue().toLowerCase()));
        if (sqlStatementContext.getSqlStatement() instanceof CloseStatement && ((CloseStatement) sqlStatementContext.getSqlStatement()).isCloseAll()) {
            databaseConnectionManager.getConnectionSession().getConnectionContext().clearCursorContext();
        }
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalArgumentException} 说明失败原因.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param cursorName cursor name
     */
    private void prepareCursorStatementContext(final SQLStatementContext sqlStatementContext, final String cursorName) {
        CursorConnectionContext cursorContext = databaseConnectionManager.getConnectionSession().getConnectionContext().getCursorContext();
        if (sqlStatementContext instanceof CursorStatementContext) {
            cursorContext.getCursorStatementContexts().put(cursorName, (CursorStatementContext) sqlStatementContext);
        }
        if (sqlStatementContext instanceof CursorHeldSQLStatementContext) {
            ShardingSpherePreconditions.checkContainsKey(
                    cursorContext.getCursorStatementContexts(), cursorName, () -> new IllegalArgumentException(String.format("Cursor %s does not exist.", cursorName)));
            ((CursorHeldSQLStatementContext) sqlStatementContext).setCursorStatementContext(cursorContext.getCursorStatementContexts().get(cursorName));
        }
        if (sqlStatementContext.getSqlStatement() instanceof CloseStatement) {
            cursorContext.removeCursor(cursorName);
        }
    }
    
    /**
     * 将调用交给 {@code cachedStatements.add}.
     *
     * @param statement 语句
     */
    @Override
    public void add(final Statement statement) {
        cachedStatements.add(statement);
    }
    
    /**
     * 将调用交给 {@code cachedResultSets.add}.
     *
     * @param resultSet JDBC 结果集
     */
    @Override
    public void add(final ResultSet resultSet) {
        cachedResultSets.add(resultSet);
    }
    
    /**
     * 本方法包含 {@link FederationMetaDataRefreshEngine}、{@link UpdateResponseHeader} 的构造逻辑.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler#execute
     */
    @Override
    public ResponseHeader execute() throws SQLException {
        if (proxySQLExecutor.getSqlFederationEngine().decide(queryContext, contextManager.getMetaDataContexts().getMetaData().getGlobalRuleMetaData())) {
            return doExecuteFederation();
        }
        FederationMetaDataRefreshEngine federationMetaDataRefreshEngine = new FederationMetaDataRefreshEngine(queryContext.getSqlStatementContext());
        if (proxySQLExecutor.getSqlFederationEngine().isSQLFederationEnabled() && federationMetaDataRefreshEngine.isNeedRefresh()) {
            federationMetaDataRefreshEngine.refresh(contextManager.getPersistServiceFacade().getModeFacade().getMetaDataManagerService(), database);
            return new UpdateResponseHeader(queryContext.getSqlStatementContext().getSqlStatement());
        }
        ExecutionContext executionContext = generateExecutionContext();
        return isNeedImplicitCommitTransaction(queryContext.getSqlStatementContext().getSqlStatement(), executionContext.getExecutionUnits().size() > 1)
                ? doExecuteWithImplicitCommitTransaction(() -> doExecute(executionContext))
                : doExecute(executionContext);
    }
    
    /**
     * 把 Proxy 会话中准备的 QueryContext 传给与 JDBC 共用的 KernelProcessor.
     *
     * @return 可下推的执行上下文
     */
    private ExecutionContext generateExecutionContext() {
        ShardingSphereMetaData metaData = contextManager.getMetaDataContexts().getMetaData();
        return new KernelProcessor().generateExecutionContext(queryContext, metaData.getGlobalRuleMetaData(), metaData.getProps());
    }
    
    /**
     * 满足 {@code !databaseConnectionManager.getConnectionSession().isAutoCommit()}时返回 {@code false}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param multiExecutionUnits multi execution units
     * @return 条件满足时返回 true
     */
    private boolean isNeedImplicitCommitTransaction(final SQLStatement sqlStatement, final boolean multiExecutionUnits) {
        if (!databaseConnectionManager.getConnectionSession().isAutoCommit()) {
            return false;
        }
        TransactionType transactionType = TransactionUtils.getTransactionType(databaseConnectionManager.getConnectionSession().getConnectionContext().getTransactionContext());
        TransactionStatus transactionStatus = databaseConnectionManager.getConnectionSession().getTransactionStatus();
        return multiExecutionUnits && TransactionType.isDistributedTransaction(transactionType) && !transactionStatus.isInTransaction() && isWriteDMLStatement(sqlStatement);
    }
    
    /**
     * 以 {@code sqlStatement instanceof DMLStatement && !(sqlStatement instanceof SelectStatement)} 的结果判断当前条件.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isWriteDMLStatement(final SQLStatement sqlStatement) {
        return sqlStatement instanceof DMLStatement && !(sqlStatement instanceof SelectStatement);
    }
    
    /**
     * 处理 {@code doExecuteWithImplicitCommitTransaction} 时使用 {@link ProxyBackendTransactionManager}.
     *
     * @param callback 执行回调
     * @param <T> 此调用使用的类型参数
     * @return 结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private <T> T doExecuteWithImplicitCommitTransaction(final ImplicitTransactionCallback<T> callback) throws SQLException {
        T result;
        ProxyBackendTransactionManager transactionManager = new ProxyBackendTransactionManager(databaseConnectionManager);
        try {
            transactionManager.begin();
            result = callback.execute();
            transactionManager.commit();
            // CHECKSTYLE:OFF
        } catch (final Exception ex) {
            // CHECKSTYLE:ON
            transactionManager.rollback();
            throw SQLExceptionTransformEngine.toSQLException(ex, database.getProtocolType());
        }
        return result;
    }
    
    /**
     * 处理 {@code doExecute} 时使用 {@link UpdateResponseHeader}、{@link PushDownSQLExecutionCheckEngine}.
     *
     * @param executionContext 下推执行上下文
     * @return {@code ResponseHeader} 类型的结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @HighFrequencyInvocation
    private ResponseHeader doExecute(final ExecutionContext executionContext) throws SQLException {
        if (executionContext.getExecutionUnits().isEmpty()) {
            return new UpdateResponseHeader(queryContext.getSqlStatementContext().getSqlStatement());
        }
        new PushDownSQLExecutionCheckEngine().check(database, executionContext);
        proxySQLExecutor.checkExecutePrerequisites(executionContext.getSqlStatementContext());
        Collection<AdvancedProxySQLExecutor> advancedExecutors = ShardingSphereServiceLoader.getServiceInstances(AdvancedProxySQLExecutor.class);
        List<ExecuteResult> executeResults = advancedExecutors.isEmpty()
                ? proxySQLExecutor.execute(executionContext)
                : advancedExecutors.iterator().next().execute(executionContext, contextManager, database, this);
        if (isCurrentTransactionCommitRequired(queryContext.getSqlStatementContext().getSqlStatement())) {
            ProxyBackendTransactionManager transactionManager = new ProxyBackendTransactionManager(databaseConnectionManager);
            transactionManager.commit();
        }
        PushDownMetaDataRefreshEngine pushDownMetaDataRefreshEngine = new PushDownMetaDataRefreshEngine(queryContext.getSqlStatementContext());
        if (pushDownMetaDataRefreshEngine.isNeedRefresh()) {
            pushDownMetaDataRefreshEngine.refresh(contextManager.getPersistServiceFacade().getModeFacade().getMetaDataManagerService(),
                    database, contextManager.getMetaDataContexts().getMetaData().getProps(), executionContext.getRouteContext().getRouteUnits());
        }
        Object executeResultSample = executeResults.iterator().next();
        if (executeResultSample instanceof QueryResult) {
            List<QueryResult> queryResults = new ArrayList<>(executeResults.size());
            for (ExecuteResult each : executeResults) {
                queryResults.add((QueryResult) each);
            }
            return processExecuteQuery(queryContext.getSqlStatementContext(), queryResults, (QueryResult) executeResultSample);
        }
        Collection<UpdateResult> updateResults = new ArrayList<>(executeResults.size());
        for (ExecuteResult each : executeResults) {
            updateResults.add((UpdateResult) each);
        }
        return processExecuteUpdate(updateResults);
    }
    
    /**
     * 处理 {@code isCurrentTransactionCommitRequired} 时使用 {@link DatabaseTypeRegistry}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isCurrentTransactionCommitRequired(final SQLStatement sqlStatement) {
        DialectTransactionOption transactionOption = new DatabaseTypeRegistry(sqlStatement.getDatabaseType()).getDialectDatabaseMetaData().getTransactionOption();
        return !databaseConnectionManager.getConnectionSession().isAutoCommit() && sqlStatement instanceof DDLStatement
                && DDLCommitPolicy.COMMIT_CURRENT_TRANSACTION == transactionOption.getDDLCommitPolicy();
    }
    
    /**
     * 处理 {@code doExecuteFederation} 时使用 {@link DatabaseTypeRegistry}、{@link SQLFederationContext}.
     *
     * @return {@code ResponseHeader} 类型的结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private ResponseHeader doExecuteFederation() throws SQLException {
        SQLStatement sqlStatement = queryContext.getSqlStatementContext().getSqlStatement();
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(sqlStatement.getDatabaseType()).getDialectDatabaseMetaData();
        boolean isReturnGeneratedKeys = ProxySQLExecutor.isReturnGeneratedKeys(queryContext.getSqlStatementContext(), dialectDatabaseMetaData, queryContext.getParameters());
        DatabaseType protocolType = database.getProtocolType();
        ProxyJDBCExecutorCallback callback = ProxyJDBCExecutorCallbackFactory.newInstance(driverType, protocolType, database.getResourceMetaData(),
                sqlStatement, this, isReturnGeneratedKeys, SQLExecutorExceptionHandler.isExceptionThrown(), true, ignored -> Optional.empty());
        DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> prepareEngine = createDriverExecutionPrepareEngine(isReturnGeneratedKeys, contextManager.getMetaDataContexts());
        SQLFederationContext context = new SQLFederationContext(false, queryContext, contextManager.getMetaDataContexts().getMetaData(),
                databaseConnectionManager.getConnectionSession().getProcessId());
        return processExecuteQueryFederation(proxySQLExecutor.getSqlFederationEngine().executeQuery(prepareEngine, callback, context));
    }
    
    /**
     * 创建驱动执行准备物理连接和语句的执行引擎.
     *
     * @param isReturnGeneratedKeys is return generated keys
     * @param metaData 元数据
     * @return {@code DriverExecutionPrepareEngine<JDBCExecutionUnit,Connection>} 类型的结果
     */
    private DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> createDriverExecutionPrepareEngine(final boolean isReturnGeneratedKeys, final MetaDataContexts metaData) {
        int maxConnectionsSizePerQuery = metaData.getMetaData().getProps().<Integer>getValue(ConfigurationPropertyKey.MAX_CONNECTIONS_SIZE_PER_QUERY);
        JDBCBackendStatement statementManager = (JDBCBackendStatement) databaseConnectionManager.getConnectionSession().getStatementManager();
        return new DriverExecutionPrepareEngine<>(driverType, maxConnectionsSizePerQuery, databaseConnectionManager, statementManager,
                new StatementOption(isReturnGeneratedKeys), database.getRuleMetaData().getRules(), metaData.getMetaData());
    }
    
    /**
     * 处理 {@code processExecuteQueryFederation} 时使用 {@link ShardingSphereResultSetMetaData}、{@link QueryHeaderBuilderEngine}.
     *
     * @param resultSet JDBC 结果集
     * @return {@code ResponseHeader} 类型的结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private ResponseHeader processExecuteQueryFederation(final ResultSet resultSet) throws SQLException {
        ShardingSphereResultSetMetaData resultSetMetaData = new ShardingSphereResultSetMetaData(resultSet.getMetaData(), database, queryContext.getSqlStatementContext());
        int columnCount = resultSetMetaData.getColumnCount();
        queryHeaders = new ArrayList<>(columnCount);
        QueryHeaderBuilderEngine queryHeaderBuilderEngine = new QueryHeaderBuilderEngine(null == database ? null : database.getProtocolType());
        for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
            queryHeaders.add(queryHeaderBuilderEngine.build(resultSetMetaData, database, columnIndex));
        }
        mergedResult = new IteratorStreamMergedResult(Collections.singletonList(new JDBCStreamQueryResult(resultSet)));
        return new QueryResponseHeader(queryHeaders);
    }
    
    /**
     * 处理 {@code processExecuteQuery} 时使用 {@link QueryResponseHeader}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param queryResults 各目标返回的查询结果
     * @param queryResultSample 用于取得公共列信息的结果样本
     * @return {@code QueryResponseHeader} 类型的结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private QueryResponseHeader processExecuteQuery(final SQLStatementContext sqlStatementContext, final List<QueryResult> queryResults, final QueryResult queryResultSample) throws SQLException {
        queryHeaders = createQueryHeaders(sqlStatementContext, queryResultSample);
        mergedResult = mergeQuery(queryResults);
        return new QueryResponseHeader(queryHeaders);
    }
    
    /**
     * 处理 {@code createQueryHeaders} 时使用 {@link QueryHeaderBuilderEngine}、{@link ShardingSphereResultSetMetaData}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param queryResultSample 用于取得公共列信息的结果样本
     * @return 结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private List<QueryHeader> createQueryHeaders(final SQLStatementContext sqlStatementContext, final QueryResult queryResultSample) throws SQLException {
        int columnCount = getColumnCount(sqlStatementContext, queryResultSample);
        List<QueryHeader> result = new ArrayList<>(columnCount);
        QueryHeaderBuilderEngine queryHeaderBuilderEngine = new QueryHeaderBuilderEngine(database.getProtocolType());
        ShardingSphereResultSetMetaData resultSetMetaData = new ShardingSphereResultSetMetaData(queryResultSample.getMetaData().getResultSetMetaData(), database, sqlStatementContext);
        for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
            result.add(queryHeaderBuilderEngine.build(sqlStatementContext, resultSetMetaData, database, columnIndex));
        }
        Optional<ResultSet> jdbcResultSet = queryResultSample.getJDBCResultSet();
        if (jdbcResultSet.isPresent()) {
            queryHeaderBuilderEngine.appendProtocolAttributes(result, jdbcResultSet.get());
        }
        queryHeaderBuilderEngine.appendQueryResultProtocolAttributes(result, queryResultSample);
        return result;
    }
    
    /**
     * 返回列的数量.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param queryResultSample 用于取得公共列信息的结果样本
     * @return 列数量
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private int getColumnCount(final SQLStatementContext sqlStatementContext, final QueryResult queryResultSample) throws SQLException {
        return containsDerivedProjections
                ? ShardingSphereResultSetUtils.getVisibleColumnCount((SelectStatementContext) sqlStatementContext, queryResultSample.getMetaData().getResultSetMetaData())
                : queryResultSample.getMetaData().getColumnCount();
    }
    
    /**
     * 使用当前逻辑数据库和会话信息归并物理结果，供协议前端迭代读取.
     *
     * @param queryResults 各目标返回的查询结果
     * @return 归并结果游标
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private MergedResult mergeQuery(final List<QueryResult> queryResults) throws SQLException {
        MergeEngine mergeEngine = new MergeEngine(contextManager.getMetaDataContexts().getMetaData(),
                database, contextManager.getMetaDataContexts().getMetaData().getProps(), databaseConnectionManager.getConnectionSession().getConnectionContext());
        return mergeEngine.merge(queryResults, queryContext);
    }
    
    /**
     * 处理 {@code processExecuteUpdate} 时使用 {@link UpdateResponseHeader}.
     *
     * @param updateResults 更新结果集
     * @return 结果
     */
    private UpdateResponseHeader processExecuteUpdate(final Collection<UpdateResult> updateResults) {
        Optional<GeneratedKeyContext> generatedKeyContext = queryContext.getSqlStatementContext() instanceof InsertStatementContext
                ? ((InsertStatementContext) queryContext.getSqlStatementContext()).getGeneratedKeyContext()
                : Optional.empty();
        Collection<Comparable<?>> autoIncrementGeneratedValues = generatedKeyContext.filter(GeneratedKeyContext::isSupportAutoIncrement)
                .filter(GeneratedKeyContext::isGenerated)
                .map(GeneratedKeyContext::getGeneratedValues).orElseGet(Collections::emptyList);
        
        UpdateResponseHeader result = new UpdateResponseHeader(queryContext.getSqlStatementContext().getSqlStatement(), updateResults, autoIncrementGeneratedValues);
        if (isNeedAccumulate()) {
            result.mergeUpdateCount();
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #processExecuteUpdate}.
     *
     * @return 条件满足时返回 true
     */
    private boolean isNeedAccumulate() {
        Collection<String> tableNames = queryContext.getSqlStatementContext().getTablesContext().getTableNames();
        for (DataNodeRuleAttribute each : database.getRuleMetaData().getAttributes(DataNodeRuleAttribute.class)) {
            if (each.isNeedAccumulate(tableNames)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 最终按 {@code null != mergedResult && mergedResult.next()} 判断.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler#next
     */
    @Override
    public boolean next() throws SQLException {
        return null != mergedResult && mergedResult.next();
    }
    
    /**
     * 取得行数据.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler#getRowData
     */
    @Override
    public QueryResponseRow getRowData() throws SQLException {
        List<QueryResponseCell> cells = new ArrayList<>(queryHeaders.size());
        for (int columnIndex = 1; columnIndex <= queryHeaders.size(); columnIndex++) {
            Object data = mergedResult.getValue(columnIndex, Object.class);
            cells.add(new QueryResponseCell(queryHeaders.get(columnIndex - 1).getColumnType(), data, queryHeaders.get(columnIndex - 1).getColumnTypeName()));
        }
        return new QueryResponseRow(cells);
    }
    
    /**
     * 结果为空时提前结束本次处理.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler#close
     */
    @Override
    public void close() throws SQLException {
        Collection<SQLException> result = new LinkedList<>();
        result.addAll(closeResultSets());
        result.addAll(closeStatements());
        closeSQLFederationEngine().ifPresent(result::add);
        if (result.isEmpty()) {
            return;
        }
        SQLException ex = new SQLException();
        result.forEach(ex::setNextException);
        throw ex;
    }
    
    /**
     * 对 {@code cachedResultSets} 执行清空已有条目操作.
     *
     * @return 结果
     */
    private Collection<SQLException> closeResultSets() {
        Collection<SQLException> result = new LinkedList<>();
        for (ResultSet each : cachedResultSets) {
            try {
                each.close();
            } catch (final SQLException ex) {
                result.add(ex);
            }
        }
        cachedResultSets.clear();
        return result;
    }
    
    /**
     * 对 {@code cachedStatements} 执行清空已有条目操作.
     *
     * @return 结果
     */
    private Collection<SQLException> closeStatements() {
        Collection<SQLException> result = new LinkedList<>();
        for (Statement each : cachedStatements) {
            if (isCachedPreparedStatement(each)) {
                continue;
            }
            try {
                if (!isClosed(each)) {
                    each.cancel();
                }
                each.close();
            } catch (final SQLException ex) {
                result.add(ex);
            }
        }
        cachedStatements.clear();
        return result;
    }
    
    private boolean isCachedPreparedStatement(final Statement statement) {
        return statement instanceof PreparedStatement && databaseConnectionManager.getConnectionSession().getPreparedStatementCacheContext().contains(statement);
    }
    
    private boolean isClosed(final Statement statement) {
        try {
            return statement.isClosed();
        } catch (final SQLException ignored) {
            return false;
        }
    }
    
    private Optional<SQLException> closeSQLFederationEngine() {
        if (null != proxySQLExecutor.getSqlFederationEngine()) {
            try {
                proxySQLExecutor.getSqlFederationEngine().close();
            } catch (final SQLException ex) {
                return Optional.of(ex);
            }
        }
        return Optional.empty();
    }
}

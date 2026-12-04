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

import com.google.common.base.Strings;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.keygen.DialectGeneratedKeyOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.database.exception.core.exception.transaction.TableModifyInTransactionException;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.segment.insert.values.InsertValueContext;
import org.apache.shardingsphere.infra.binder.context.segment.table.TablesContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.executor.kernel.ExecutorEngine;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupReportContext;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContext;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.SQLExecutorExceptionHandler;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutor;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.raw.RawExecutor;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.raw.RawSQLExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.raw.callback.RawSQLExecutorCallback;
import org.apache.shardingsphere.infra.executor.sql.execute.result.ExecuteResult;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.DriverExecutionPrepareEngine;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.StatementOption;
import org.apache.shardingsphere.infra.executor.sql.prepare.raw.RawExecutionPrepareEngine;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.raw.RawExecutionRuleAttribute;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionConnectionContext;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;
import org.apache.shardingsphere.mode.metadata.MetaDataContexts;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.DialectJDBCResultMetadataChecker;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.DialectJdbcQueryResultFactory;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.ProxyJDBCExecutor;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.statement.JDBCBackendStatement;
import org.apache.shardingsphere.proxy.backend.connector.sane.DialectSaneQueryResultEngine;
import org.apache.shardingsphere.proxy.backend.context.BackendExecutorContext;
import org.apache.shardingsphere.proxy.backend.context.ProxyContext;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.backend.session.transaction.TransactionStatus;
import org.apache.shardingsphere.proxy.backend.util.TransactionUtils;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionIsolationLevel;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex.CommonExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CloseStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CursorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.FetchStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.MoveStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.TruncateStatement;
import org.apache.shardingsphere.sqlfederation.engine.SQLFederationEngine;
import org.apache.shardingsphere.transaction.api.TransactionType;
import org.apache.shardingsphere.transaction.spi.TransactionHook;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * Proxy 常规下推执行器。根据启用规则和配置选择 JDBC 驱动或原始执行路径，将一个 ExecutionContext 的各物理任务交给对应后端。
 * Proxy SQL Executor.
 */
public final class ProxySQLExecutor {
    
    /** 类型.  */
    private final JDBCDriverType type;
    
    /** 后端连接管理器.  */
    private final ProxyDatabaseConnectionManager databaseConnectionManager;
    
    private final ProxyJDBCExecutor regularExecutor;
    
    private final RawExecutor rawExecutor;
    
    @Getter
    private final SQLFederationEngine sqlFederationEngine;
    
    @SuppressWarnings("rawtypes")
    private final Map<ShardingSphereRule, TransactionHook> transactionHooks = OrderedSPILoader.getServices(
            TransactionHook.class, ProxyContext.getInstance().getContextManager().getMetaDataContexts().getMetaData().getGlobalRuleMetaData().getRules());
    
    /**
     * 初始化 {@code rawExecutor}，由 {@code RawExecutor} 承担该对象内的相应职责.
     *
     * @param type 类型
     * @param databaseConnectionManager 后端连接管理器
     * @param databaseProxyConnector database proxy connector
     * @param sqlStatementContext 已绑定的语句上下文
     */
    public ProxySQLExecutor(final JDBCDriverType type,
                            final ProxyDatabaseConnectionManager databaseConnectionManager, final DatabaseProxyConnector databaseProxyConnector, final SQLStatementContext sqlStatementContext) {
        this.type = type;
        this.databaseConnectionManager = databaseConnectionManager;
        ExecutorEngine executorEngine = BackendExecutorContext.getInstance().getExecutorEngine();
        ConnectionContext connectionContext = databaseConnectionManager.getConnectionSession().getConnectionContext();
        JDBCExecutor jdbcExecutor = new JDBCExecutor(executorEngine, connectionContext);
        regularExecutor = new ProxyJDBCExecutor(type, databaseConnectionManager.getConnectionSession(), databaseProxyConnector, jdbcExecutor);
        rawExecutor = new RawExecutor(executorEngine, connectionContext);
        MetaDataContexts metaDataContexts = ProxyContext.getInstance().getContextManager().getMetaDataContexts();
        String currentDatabaseName = Strings.isNullOrEmpty(databaseConnectionManager.getConnectionSession().getCurrentDatabaseName())
                ? databaseConnectionManager.getConnectionSession().getUsedDatabaseName()
                : databaseConnectionManager.getConnectionSession().getCurrentDatabaseName();
        ShardingSphereDatabase currentDatabase = metaDataContexts.getMetaData().getDatabase(currentDatabaseName);
        String currentSchemaName = getSchemaName(sqlStatementContext, currentDatabase);
        sqlFederationEngine = new SQLFederationEngine(currentDatabaseName, currentSchemaName, metaDataContexts.getMetaData(), metaDataContexts.getStatistics(), jdbcExecutor);
    }
    
    /**
     * 取得Schema名.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param database 数据库
     * @return Schema名
     */
    private String getSchemaName(final SQLStatementContext sqlStatementContext, final ShardingSphereDatabase database) {
        return sqlStatementContext.getTablesContext().getSchemaName().orElseGet(database::getDefaultSchemaName);
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}。
     * Check execute prerequisites.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (execution context)
     */
    public void checkExecutePrerequisites(final SQLStatementContext sqlStatementContext) {
        ShardingSpherePreconditions.checkState(
                isValidExecutePrerequisites(sqlStatementContext.getSqlStatement()), () -> new TableModifyInTransactionException(getTableName(sqlStatementContext.getTablesContext())));
    }
    
    /**
     * 非 DDL 可通过此项前置判断。DDL 则交给数据库类型和当前事务相关的检查进一步判定.
     *
     * @param sqlStatement 待检查的 SQL 语句
     * @return 本项执行前置条件通过时为 true
     */
    private boolean isValidExecutePrerequisites(final SQLStatement sqlStatement) {
        return !(sqlStatement instanceof DDLStatement) || isSupportDDLInTransaction(sqlStatement.getDatabaseType(), (DDLStatement) sqlStatement);
    }
    
    /**
     * 处理 {@code isSupportDDLInTransaction} 时使用 {@link DatabaseTypeRegistry}.
     *
     * @param databaseType 数据库方言类型
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isSupportDDLInTransaction(final DatabaseType databaseType, final DDLStatement sqlStatement) {
        DialectTransactionOption transactionOption = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getTransactionOption();
        boolean isDDLWithoutMetaDataChanged = isDDLWithoutMetaDataChanged(sqlStatement);
        if (isInXATransaction()) {
            return transactionOption.isSupportDDLInXATransaction() && (isDDLWithoutMetaDataChanged || transactionOption.isSupportMetaDataRefreshInTransaction());
        }
        if (isInLocalTransaction()) {
            return transactionOption.isSupportMetaDataRefreshInTransaction() || isDDLWithoutMetaDataChanged;
        }
        return true;
    }
    
    /**
     * 上层入口见 {@link #isSupportDDLInTransaction}.
     *
     * @return 条件满足时返回 true
     */
    private boolean isInXATransaction() {
        TransactionType transactionType = TransactionUtils.getTransactionType(databaseConnectionManager.getConnectionSession().getConnectionContext().getTransactionContext());
        TransactionStatus transactionStatus = databaseConnectionManager.getConnectionSession().getTransactionStatus();
        return TransactionType.XA == transactionType && transactionStatus.isInTransaction();
    }
    
    /**
     * 从当前后端连接会话的事务状态读取 isInTransaction 标记.
     *
     * @return 当前会话已标记处于事务中时为 true
     */
    private boolean isInLocalTransaction() {
        return databaseConnectionManager.getConnectionSession().getTransactionStatus().isInTransaction();
    }
    
    // TODO should be removed after metadata refresh supported for all database.
    /**
     * 以 {@code isCursorStatement(sqlStatement) || sqlStatement instanceof TruncateStatement} 的结果判断当前条件.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isDDLWithoutMetaDataChanged(final DDLStatement sqlStatement) {
        return isCursorStatement(sqlStatement) || sqlStatement instanceof TruncateStatement;
    }
    
    /**
     * 检查是否属于此处单独处理的游标声明、关闭、移动或提取语句.
     *
     * @param sqlStatement 待检查的 SQL 语句
     * @return 语句属于四类游标操作之一时为 true
     */
    private boolean isCursorStatement(final DDLStatement sqlStatement) {
        return sqlStatement instanceof CursorStatement || sqlStatement instanceof CloseStatement || sqlStatement instanceof MoveStatement || sqlStatement instanceof FetchStatement;
    }
    
    /**
     * 取得表名.
     *
     * @param tablesContext 表集合上下文
     * @return 表名
     */
    private String getTableName(final TablesContext tablesContext) {
        return tablesContext.getSimpleTables().isEmpty() ? "unknown_table" : tablesContext.getSimpleTables().iterator().next().getTableName().getIdentifier().getValue();
    }
    
    /**
     * 从当前会话的逻辑库读取规则和单库连接上限，判断是否返回生成键。存在原始执行规则时进入 rawExecute，其余请求走驱动执行分支.
     * Execute SQL.
     *
     * @param executionContext 下推执行上下文 (execution context)
     * @return execute results
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public List<ExecuteResult> execute(final ExecutionContext executionContext) throws SQLException {
        String databaseName = databaseConnectionManager.getConnectionSession().getUsedDatabaseName();
        Collection<ShardingSphereRule> rules = ProxyContext.getInstance().getContextManager().getMetaDataContexts().getMetaData().getDatabase(databaseName).getRuleMetaData().getRules();
        int maxConnectionsSizePerQuery = ProxyContext.getInstance()
                .getContextManager().getMetaDataContexts().getMetaData().getProps().<Integer>getValue(ConfigurationPropertyKey.MAX_CONNECTIONS_SIZE_PER_QUERY);
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(executionContext.getSqlStatementContext().getSqlStatement().getDatabaseType()).getDialectDatabaseMetaData();
        boolean isReturnGeneratedKeys = isReturnGeneratedKeys(executionContext.getSqlStatementContext(), dialectDatabaseMetaData, executionContext.getQueryContext().getParameters());
        return hasRawExecutionRule(rules)
                ? rawExecute(executionContext, rules, maxConnectionsSizePerQuery)
                : useDriverToExecute(executionContext, rules, maxConnectionsSizePerQuery, isReturnGeneratedKeys, SQLExecutorExceptionHandler.isExceptionThrown());
    }
    
    /**
     * 逐条查找 RawExecutionRuleAttribute，首条具备该属性的规则即可启用调用方的原始执行分支.
     *
     * @param rules 当前数据库已构建的规则集合
     * @return 存在声明原始执行属性的规则时为 true
     */
    private boolean hasRawExecutionRule(final Collection<ShardingSphereRule> rules) {
        for (ShardingSphereRule each : rules) {
            if (each.getAttributes().findAttribute(RawExecutionRuleAttribute.class).isPresent()) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 处理 {@code rawExecute} 时使用 {@link RawExecutionPrepareEngine}、{@link ExecutionGroupReportContext}.
     *
     * @param executionContext 下推执行上下文
     * @param rules 本次处理的规则集合
     * @param maxConnectionsSizePerQuery max connections size per query
     * @return 结果集合，元素类型为 {@code ExecuteResult}
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private List<ExecuteResult> rawExecute(final ExecutionContext executionContext, final Collection<ShardingSphereRule> rules, final int maxConnectionsSizePerQuery) throws SQLException {
        RawExecutionPrepareEngine prepareEngine = new RawExecutionPrepareEngine(maxConnectionsSizePerQuery, rules);
        ExecutionGroupContext<RawSQLExecutionUnit> executionGroupContext;
        try {
            String databaseName = databaseConnectionManager.getConnectionSession().getUsedDatabaseName();
            executionGroupContext = prepareEngine.prepare(databaseName, executionContext, executionContext.getExecutionUnits(),
                    new ExecutionGroupReportContext(databaseConnectionManager.getConnectionSession().getProcessId(),
                            databaseName, databaseConnectionManager.getConnectionSession().getConnectionContext().getGrantee()));
        } catch (final SQLException ex) {
            return getSaneExecuteResults(executionContext, ex);
        }
        // TODO handle query header
        return rawExecutor.execute(executionGroupContext, executionContext.getQueryContext(), new RawSQLExecutorCallback());
    }
    
    /**
     * 处理 {@code useDriverToExecute} 时使用 {@link DriverExecutionPrepareEngine}、{@link StatementOption}.
     *
     * @param executionContext 下推执行上下文
     * @param rules 本次处理的规则集合
     * @param maxConnectionsSizePerQuery max connections size per query
     * @param isReturnGeneratedKeys is return generated keys
     * @param isExceptionThrown is exception thrown
     * @return 结果集合，元素类型为 {@code ExecuteResult}
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @HighFrequencyInvocation
    private List<ExecuteResult> useDriverToExecute(final ExecutionContext executionContext, final Collection<ShardingSphereRule> rules,
                                                   final int maxConnectionsSizePerQuery, final boolean isReturnGeneratedKeys, final boolean isExceptionThrown) throws SQLException {
        JDBCBackendStatement statementManager = (JDBCBackendStatement) databaseConnectionManager.getConnectionSession().getStatementManager();
        String databaseName = databaseConnectionManager.getConnectionSession().getUsedDatabaseName();
        DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> prepareEngine = new DriverExecutionPrepareEngine<>(
                type, maxConnectionsSizePerQuery, databaseConnectionManager, statementManager, new StatementOption(isReturnGeneratedKeys), rules,
                ProxyContext.getInstance().getContextManager().getMetaDataContexts().getMetaData());
        ExecutionGroupContext<JDBCExecutionUnit> executionGroupContext;
        try {
            executionGroupContext = prepareEngine.prepare(databaseName, executionContext, executionContext.getExecutionUnits(),
                    new ExecutionGroupReportContext(databaseConnectionManager.getConnectionSession().getProcessId(),
                            databaseName, databaseConnectionManager.getConnectionSession().getConnectionContext().getGrantee()));
        } catch (final SQLException ex) {
            return getSaneExecuteResults(executionContext, ex);
        }
        if (executionContext.getExecutionUnits().size() > 1) {
            DatabaseType databaseType = ProxyContext.getInstance().getContextManager().getDatabase(databaseName).getProtocolType();
            Optional<DialectJDBCResultMetadataChecker> checker = DatabaseTypedSPILoader.findService(DialectJDBCResultMetadataChecker.class, databaseType);
            if (checker.isPresent()) {
                JDBCExecutionUnit sample = executionGroupContext.getInputGroups().iterator().next().getInputs().get(0);
                checker.get().check(executionContext.getExecutionUnits(), sample.getStorageResource(), sample.getExecutionUnit().getSqlUnit().getSql());
            }
        }
        executeTransactionHooksBeforeExecuteSQL(databaseConnectionManager.getConnectionSession());
        return regularExecutor.execute(executionContext.getQueryContext(), executionGroupContext, isReturnGeneratedKeys, isExceptionThrown, this::findDialectQueryResultFactory);
    }
    
    /**
     * 满足 {@code !getTransactionContext(connectionSession).isInTransaction()}时提前结束本次处理.
     *
     * @param connectionSession 客户端连接会话
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void executeTransactionHooksBeforeExecuteSQL(final ConnectionSession connectionSession) throws SQLException {
        if (!getTransactionContext(connectionSession).isInTransaction()) {
            return;
        }
        for (Entry<ShardingSphereRule, TransactionHook> entry : transactionHooks.entrySet()) {
            entry.getValue().beforeExecuteSQL(entry.getKey(), ProxyContext.getInstance().getContextManager().getDatabaseType(),
                    connectionSession.getDatabaseConnectionManager().getCachedConnections().values(), getTransactionContext(connectionSession),
                    connectionSession.getIsolationLevel().orElse(TransactionIsolationLevel.READ_COMMITTED));
        }
    }
    
    /**
     * 取得事务上下文.
     *
     * @param connectionSession 客户端连接会话
     * @return 事务上下文
     */
    private TransactionConnectionContext getTransactionContext(final ConnectionSession connectionSession) {
        return connectionSession.getDatabaseConnectionManager().getConnectionSession().getConnectionContext().getTransactionContext();
    }
    
    /**
     * 仅在 SQL 联邦功能关闭且未发现高级 Proxy 执行器时，按协议类型查找方言结果工厂。调用方通过 Optional 区分是否拿到工厂.
     *
     * @param protocolType 前端连接使用的数据库协议类型
     * @return 该分支可选的协议方言结果工厂
     */
    @HighFrequencyInvocation
    private Optional<DialectJdbcQueryResultFactory> findDialectQueryResultFactory(final DatabaseType protocolType) {
        return !sqlFederationEngine.isSQLFederationEnabled() && ShardingSphereServiceLoader.getServiceInstances(AdvancedProxySQLExecutor.class).isEmpty()
                ? DatabaseTypedSPILoader.findService(DialectJdbcQueryResultFactory.class, protocolType)
                : Optional.empty();
    }
    
    /**
     * 由 {@link #rawExecute} 和 {@link #useDriverToExecute} 复用该处理步骤.
     *
     * @param executionContext 下推执行上下文
     * @param originalException 原始异常
     * @return 结果集合，元素类型为 {@code ExecuteResult}
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private List<ExecuteResult> getSaneExecuteResults(final ExecutionContext executionContext, final SQLException originalException) throws SQLException {
        DatabaseType databaseType = ProxyContext.getInstance().getContextManager().getDatabase(databaseConnectionManager.getConnectionSession().getUsedDatabaseName()).getProtocolType();
        Optional<ExecuteResult> executeResult = DatabaseTypedSPILoader.findService(DialectSaneQueryResultEngine.class, databaseType)
                .flatMap(optional -> optional.getSaneQueryResult(executionContext.getSqlStatementContext().getSqlStatement(), originalException));
        return executeResult.map(Collections::singletonList).orElseThrow(() -> originalException);
    }
    
    /**
     * 满足 {@code !insertStatementContext.getGeneratedKeyContext().isPresent()}时返回 {@code false}。
     * Judge whether to return generated keys.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (SQL statement context)
     * @param dialectDatabaseMetaData 数据库方言元数据 (dialect database meta data)
     * @param params 当前调用的参数列表 (SQL parameters)
     * @return whether to return generated keys
     */
    public static boolean isReturnGeneratedKeys(final SQLStatementContext sqlStatementContext, final DialectDatabaseMetaData dialectDatabaseMetaData, final List<Object> params) {
        if (!(sqlStatementContext instanceof InsertStatementContext) || !dialectDatabaseMetaData.getGeneratedKeyOption().isPresent()) {
            return false;
        }
        InsertStatementContext insertStatementContext = (InsertStatementContext) sqlStatementContext;
        if (!insertStatementContext.getGeneratedKeyContext().isPresent()) {
            return false;
        }
        
        GeneratedKeyContext generatedKeyContext = insertStatementContext.getGeneratedKeyContext().get();
        if (generatedKeyContext.isGenerated()) {
            return true;
        }
        
        DialectGeneratedKeyOption generatedKeyOption = dialectDatabaseMetaData.getGeneratedKeyOption().get();
        return isReturnGeneratedKeysForExplicit(insertStatementContext, params, generatedKeyOption, generatedKeyContext.getColumnName());
    }
    
    /**
     * 判断是否满足 {@code isReturnGeneratedKeysForExplicit} 的条件，具体匹配项见本方法的分支.
     *
     * @param insertStatementContext 插入语句上下文
     * @param params 当前调用的参数列表
     * @param generatedKeyOption 生成的键选项
     * @param columnName 列名
     * @return 条件满足时返回 true
     */
    private static boolean isReturnGeneratedKeysForExplicit(final InsertStatementContext insertStatementContext, final List<Object> params,
                                                            final DialectGeneratedKeyOption generatedKeyOption, final String columnName) {
        int columnIndex = -1;
        int index = 0;
        for (String each : insertStatementContext.getColumnNames()) {
            if (each.equalsIgnoreCase(columnName)) {
                columnIndex = index;
                break;
            }
            index++;
        }
        if (-1 != columnIndex) {
            for (InsertValueContext each : insertStatementContext.getInsertValueContexts()) {
                if (isReturnGeneratedKeysForExplicit(each, columnIndex, params, generatedKeyOption)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * 判断是否满足 {@code isReturnGeneratedKeysForExplicit} 的条件，具体匹配项见本方法的分支.
     *
     * @param insertValueContext 插入值上下文
     * @param columnIndex 列下标
     * @param params 当前调用的参数列表
     * @param generatedKeyOption 生成的键选项
     * @return 条件满足时返回 true
     */
    private static boolean isReturnGeneratedKeysForExplicit(final InsertValueContext insertValueContext, final int columnIndex, final List<Object> params,
                                                            final DialectGeneratedKeyOption generatedKeyOption) {
        List<ExpressionSegment> expressions = insertValueContext.getValueExpressions();
        if (null != expressions && columnIndex < expressions.size()) {
            ExpressionSegment expr = expressions.get(columnIndex);
            return isReturnGeneratedKeysFromExpression(expr, params, generatedKeyOption);
        }
        return false;
    }
    
    /**
     * 占位符按下标取实参，字面量取解析值，普通表达式取文本，再由方言选项判定是否触发生成键。缺少绑定值或不支持的表达式类型返回 false.
     *
     * @param expr INSERT 中待判定的表达式
     * @param params 当前 SQL 的绑定参数
     * @param generatedKeyOption 当前方言对生成键触发值的判定规则
     * @return 当前表达式提供了方言认可的生成键触发值时为 true
     */
    private static boolean isReturnGeneratedKeysFromExpression(final ExpressionSegment expr, final List<Object> params, final DialectGeneratedKeyOption generatedKeyOption) {
        if (expr instanceof ParameterMarkerExpressionSegment) {
            int markerIndex = ((ParameterMarkerExpressionSegment) expr).getParameterMarkerIndex();
            if (params.size() > markerIndex) {
                return generatedKeyOption.isGeneratedKeyTriggerValue(params.get(markerIndex));
            }
            return false;
        }
        if (expr instanceof LiteralExpressionSegment) {
            return generatedKeyOption.isGeneratedKeyTriggerValue(((LiteralExpressionSegment) expr).getLiterals());
        }
        if (expr instanceof CommonExpressionSegment) {
            return generatedKeyOption.isGeneratedKeyTriggerValue(expr.getText());
        }
        return false;
    }
}

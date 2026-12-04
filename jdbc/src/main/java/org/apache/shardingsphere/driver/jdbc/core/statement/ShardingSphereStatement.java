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

package org.apache.shardingsphere.driver.jdbc.core.statement;

import lombok.AccessLevel;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.keygen.DialectGeneratedKeyOption;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.database.exception.core.SQLExceptionTransformEngine;
import org.apache.shardingsphere.database.exception.core.exception.SQLDialectException;
import org.apache.shardingsphere.database.exception.core.exception.protocol.DatabaseProtocolException;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.UnknownDatabaseException;
import org.apache.shardingsphere.distsql.statement.DistSQLStatement;
import org.apache.shardingsphere.driver.executor.callback.add.StatementAddCallback;
import org.apache.shardingsphere.driver.executor.callback.execute.StatementExecuteCallback;
import org.apache.shardingsphere.driver.executor.callback.execute.StatementExecuteUpdateCallback;
import org.apache.shardingsphere.driver.executor.callback.replay.StatementReplayCallback;
import org.apache.shardingsphere.driver.executor.engine.batch.statement.BatchStatementExecutor;
import org.apache.shardingsphere.driver.executor.engine.facade.DriverExecutorFacade;
import org.apache.shardingsphere.driver.jdbc.adapter.AbstractStatementAdapter;
import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.GeneratedKeysResultSet;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.CommonSQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.binder.engine.SQLBindEngine;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnknownSQLException;
import org.apache.shardingsphere.infra.exception.kernel.syntax.EmptySQLException;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.StatementOption;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.hint.SQLHintUtils;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.parser.rule.SQLParserRule;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 接收每次调用传入的 SQL，准备查询上下文并交给驱动执行门面。与 PreparedStatement 共用分片内核，但语句文本的生命周期不同。
 * ShardingSphere statement.
 */
@HighFrequencyInvocation
public final class ShardingSphereStatement extends AbstractStatementAdapter {
    
    /** 数据库连接.  */
    @Getter
    private final ShardingSphereConnection connection;
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    /** 创建物理语句时使用的 JDBC 选项.  */
    private final StatementOption statementOption;
    
    @Getter(AccessLevel.PROTECTED)
    private final StatementManager statementManager;
    
    private final DriverExecutorFacade driverExecutorFacade;
    
    private final DistSQLStatementExecutor distSQLStatementExecutor;
    
    private final BatchStatementExecutor batchStatementExecutor;
    
    private final List<Statement> statements;
    
    @Getter
    private String usedDatabaseName;
    
    /** 本次查询的语句、实参及连接上下文.  */
    private QueryContext queryContext;
    
    /** 是否返回生成的键.  */
    private boolean returnGeneratedKeys;
    
    private ResultSet currentResultSet;
    
    public ShardingSphereStatement(final ShardingSphereConnection connection) {
        this(connection, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT);
    }
    
    public ShardingSphereStatement(final ShardingSphereConnection connection, final int resultSetType, final int resultSetConcurrency) {
        this(connection, resultSetType, resultSetConcurrency, ResultSet.HOLD_CURSORS_OVER_COMMIT);
    }
    
    /**
     * 初始化 {@code statementManager}，由 {@code StatementManager} 承担该对象内的相应职责.
     *
     * @param connection 数据库连接
     * @param resultSetType JDBC 结果集类型
     * @param resultSetConcurrency JDBC 结果集并发模式
     * @param resultSetHoldability 提交事务时的结果集保持方式
     */
    public ShardingSphereStatement(final ShardingSphereConnection connection, final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) {
        this.connection = connection;
        metaData = connection.getContextManager().getMetaDataContexts().getMetaData();
        statementOption = new StatementOption(resultSetType, resultSetConcurrency, resultSetHoldability);
        ShardingSphereDatabase currentDatabase = connection.getContextManager().getDatabase(connection.getCurrentDatabaseName());
        statementManager = new StatementManager();
        connection.registerStatementManager(statementManager);
        driverExecutorFacade = new DriverExecutorFacade(connection, statementOption, statementManager, JDBCDriverType.STATEMENT, currentDatabase);
        distSQLStatementExecutor = new DistSQLStatementExecutor(connection, statementManager, this);
        batchStatementExecutor = new BatchStatementExecutor(this);
        statements = new LinkedList<>();
        usedDatabaseName = connection.getCurrentDatabaseName();
    }
    
    /**
     * 处理 {@code executeQuery}，将结果作为 {@code ResultSet} 交还调用方.
     *
     * @param sql SQL
     * @return JDBC 结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public ResultSet executeQuery(final String sql) throws SQLException {
        QueryContext queryContext = createQueryContext(sql);
        try {
            prepareExecute(queryContext);
            if (queryContext.getSqlStatementContext().getSqlStatement() instanceof DistSQLStatement) {
                currentResultSet = distSQLStatementExecutor.executeQuery(queryContext);
                return currentResultSet;
            }
            ShardingSphereDatabase usedDatabase = metaData.getDatabase(usedDatabaseName);
            currentResultSet = driverExecutorFacade.executeQuery(usedDatabase, metaData, queryContext, this, null,
                    (StatementAddCallback<Statement>) (statements, parameterSets) -> this.statements.addAll(statements), createReplayCallback());
            return currentResultSet;
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            currentResultSet = null;
            throw toSQLException(ex);
        }
    }
    
    /**
     * 由 {@link #executeQuery} 和 {@link #executeDistSQL} 复用该处理步骤.
     *
     * @param cause cause
     * @return {@code SQLException} 类型的结果
     */
    private SQLException toSQLException(final Exception cause) {
        if (cause instanceof SQLDialectException && !(cause instanceof DatabaseProtocolException)) {
            ShardingSphereDatabase usedDatabase = metaData.getDatabase(usedDatabaseName);
            return null == usedDatabase ? new UnknownSQLException(cause).toSQLException() : SQLExceptionTransformEngine.toSQLException(cause, usedDatabase.getProtocolType());
        }
        return SQLExceptionTransformEngine.toSQLException(cause, metaData.getProtocolType());
    }
    
    /**
     * 实现中调用 {@code executeUpdate}.
     *
     * @param sql SQL
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public int executeUpdate(final String sql) throws SQLException {
        try {
            return executeUpdate(sql, (actualSQL, statement) -> statement.executeUpdate(actualSQL));
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw toSQLException(ex);
        }
    }
    
    /**
     * 处理 {@code executeUpdate}，将结果作为 {@code int} 交还调用方.
     *
     * @param sql SQL
     * @param autoGeneratedKeys JDBC 生成键选项，取 Statement.RETURN_GENERATED_KEYS 或 Statement.NO_GENERATED_KEYS
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public int executeUpdate(final String sql, final int autoGeneratedKeys) throws SQLException {
        if (RETURN_GENERATED_KEYS == autoGeneratedKeys) {
            returnGeneratedKeys = true;
        }
        try {
            return executeUpdate(sql, (actualSQL, statement) -> statement.executeUpdate(actualSQL, autoGeneratedKeys));
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw toSQLException(ex);
        }
    }
    
    /**
     * 处理 {@code executeUpdate}，将结果作为 {@code int} 交还调用方.
     *
     * @param sql SQL
     * @param columnIndexes 列索引集合
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public int executeUpdate(final String sql, final int[] columnIndexes) throws SQLException {
        returnGeneratedKeys = true;
        try {
            return executeUpdate(sql, (actualSQL, statement) -> statement.executeUpdate(actualSQL, columnIndexes));
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw toSQLException(ex);
        }
    }
    
    /**
     * 处理 {@code executeUpdate}，将结果作为 {@code int} 交还调用方.
     *
     * @param sql SQL
     * @param columnNames 列名集合
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public int executeUpdate(final String sql, final String[] columnNames) throws SQLException {
        returnGeneratedKeys = true;
        try {
            return executeUpdate(sql, (actualSQL, statement) -> statement.executeUpdate(actualSQL, columnNames));
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw toSQLException(ex);
        }
    }
    
    /**
     * 返回值取自 {@code executeUpdate} 的调用结果，类型为 {@code int}.
     *
     * @param sql SQL
     * @param updateCallback update callback
     * @return {@code int} 类型的结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private int executeUpdate(final String sql, final StatementExecuteUpdateCallback updateCallback) throws SQLException {
        QueryContext queryContext = createQueryContext(sql);
        prepareExecute(queryContext);
        if (queryContext.getSqlStatementContext().getSqlStatement() instanceof DistSQLStatement) {
            distSQLStatementExecutor.executeUpdate(queryContext);
            setLocalUpdateCount(0);
            return 0;
        }
        ShardingSphereDatabase usedDatabase = metaData.getDatabase(usedDatabaseName);
        return driverExecutorFacade.executeUpdate(usedDatabase, metaData, queryContext,
                updateCallback, (StatementAddCallback<Statement>) (statements, parameterSets) -> this.statements.addAll(statements), createReplayCallback());
    }
    
    /**
     * 实现中调用 {@code execute}.
     *
     * @param sql SQL
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public boolean execute(final String sql) throws SQLException {
        try {
            return execute(sql, (actualSQL, statement) -> statement.execute(actualSQL));
            // CHECKSTYLE:OFF
        } catch (final SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw ex;
        }
    }
    
    /**
     * 实现中调用 {@code execute}.
     *
     * @param sql SQL
     * @param autoGeneratedKeys JDBC 生成键选项，取 Statement.RETURN_GENERATED_KEYS 或 Statement.NO_GENERATED_KEYS
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public boolean execute(final String sql, final int autoGeneratedKeys) throws SQLException {
        try {
            if (RETURN_GENERATED_KEYS == autoGeneratedKeys) {
                returnGeneratedKeys = true;
            }
            return execute(sql, (actualSQL, statement) -> statement.execute(actualSQL, autoGeneratedKeys));
            // CHECKSTYLE:OFF
        } catch (final SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw ex;
        }
    }
    
    /**
     * 实现中调用 {@code execute}.
     *
     * @param sql SQL
     * @param columnIndexes 列索引集合
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public boolean execute(final String sql, final int[] columnIndexes) throws SQLException {
        try {
            returnGeneratedKeys = true;
            return execute(sql, (actualSQL, statement) -> statement.execute(actualSQL, columnIndexes));
            // CHECKSTYLE:OFF
        } catch (final SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw ex;
        }
    }
    
    /**
     * 实现中调用 {@code execute}.
     *
     * @param sql SQL
     * @param columnNames 列名集合
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public boolean execute(final String sql, final String[] columnNames) throws SQLException {
        try {
            returnGeneratedKeys = true;
            return execute(sql, (actualSQL, statement) -> statement.execute(actualSQL, columnNames));
            // CHECKSTYLE:OFF
        } catch (final SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw ex;
        }
    }
    
    private boolean execute(final String sql, final StatementExecuteCallback statementExecuteCallback) throws SQLException {
        QueryContext queryContext = createQueryContext(sql);
        prepareExecute(queryContext);
        if (queryContext.getSqlStatementContext().getSqlStatement() instanceof DistSQLStatement) {
            return executeDistSQL(queryContext);
        }
        ShardingSphereDatabase usedDatabase = metaData.getDatabase(usedDatabaseName);
        return driverExecutorFacade.execute(usedDatabase, metaData, queryContext, statementExecuteCallback,
                (StatementAddCallback<Statement>) (statements, parameterSets) -> this.statements.addAll(statements), createReplayCallback());
    }
    
    private boolean executeDistSQL(final QueryContext queryContext) throws SQLException {
        try {
            if (distSQLStatementExecutor.isQuery(queryContext)) {
                currentResultSet = distSQLStatementExecutor.executeQuery(queryContext);
                return true;
            }
            distSQLStatementExecutor.executeUpdate(queryContext);
            setLocalUpdateCount(0);
            return false;
            // CHECKSTYLE:OFF
        } catch (final RuntimeException ex) {
            // CHECKSTYLE:ON
            throw toSQLException(ex);
        }
    }
    
    /**
     * 提取 Hint、解析普通 Statement 的 SQL，再对普通语句做元数据绑定。空 SQL 会在流程入口被拒绝.
     *
     * @param originSQL 调用方传入的原始 SQL
     * @return 本次查询的语句、实参及连接上下文
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private QueryContext createQueryContext(final String originSQL) throws SQLException {
        ShardingSpherePreconditions.checkNotEmpty(originSQL, () -> new EmptySQLException().toSQLException());
        HintValueContext hintValueContext = SQLHintUtils.extractHint(originSQL);
        String sql = SQLHintUtils.removeHint(originSQL);
        ShardingSphereDatabase currentDatabase = metaData.getDatabase(usedDatabaseName);
        ShardingSpherePreconditions.checkNotNull(currentDatabase, () -> SQLExceptionTransformEngine.toSQLException(new UnknownDatabaseException(usedDatabaseName), metaData.getProtocolType()));
        DatabaseType databaseType = currentDatabase.getProtocolType();
        SQLStatement sqlStatement = metaData.getGlobalRuleMetaData().getSingleRule(SQLParserRule.class).getSQLParserEngine(databaseType).parse(sql, false);
        SQLStatementContext sqlStatementContext = sqlStatement instanceof DistSQLStatement
                ? new CommonSQLStatementContext(sqlStatement)
                : new SQLBindEngine(metaData, connection.getCurrentDatabaseName(), hintValueContext).bind(sqlStatement);
        return new QueryContext(sqlStatementContext, sql, Collections.emptyList(), hintValueContext, connection.getDatabaseConnectionManager().getConnectionContext(), metaData);
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalStateException} 说明失败原因.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void prepareExecute(final QueryContext queryContext) throws SQLException {
        if (null != this.queryContext && this.queryContext.getSqlStatementContext().getSqlStatement() instanceof DistSQLStatement && null != currentResultSet) {
            currentResultSet.close();
        }
        currentResultSet = null;
        setLocalUpdateCount(-1);
        handleAutoCommitBeforeExecution(queryContext.getSqlStatementContext().getSqlStatement(), connection);
        this.queryContext = queryContext;
        ShardingSpherePreconditions.checkNotNull(this.queryContext, () -> new IllegalStateException("Query context can not be null"));
        usedDatabaseName = queryContext.getSqlStatementContext().getTablesContext().getDatabaseName().orElse(connection.getCurrentDatabaseName());
        connection.getDatabaseConnectionManager().getConnectionContext().setCurrentDatabaseName(connection.getCurrentDatabaseName());
        clearStatements();
    }
    
    /**
     * 对 {@code statements} 执行清空已有条目操作.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void clearStatements() throws SQLException {
        for (Statement each : statements) {
            each.close();
        }
        statements.clear();
    }
    
    /**
     * 创建重放语句设置及参数的回调.
     *
     * @return {@code StatementReplayCallback} 类型的结果
     */
    private StatementReplayCallback createReplayCallback() {
        return this::replay;
    }
    
    private void replay() throws SQLException {
        replayStatements(statements);
    }
    
    /**
     * 重放语句集合.
     *
     * @param statements 语句集合
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void replayStatements(final Collection<? extends Statement> statements) throws SQLException {
        for (Statement each : statements) {
            getMethodInvocationRecorder().replay(each);
        }
    }
    
    /**
     * 将调用交给 {@code batchStatementExecutor.addBatch}.
     *
     * @param sql SQL
     */
    @Override
    public void addBatch(final String sql) {
        batchStatementExecutor.addBatch(sql);
    }
    
    /**
     * 将调用交给 {@code batchStatementExecutor.clear}.
     */
    @Override
    public void clearBatch() {
        batchStatementExecutor.clear();
    }
    
    @Override
    public int[] executeBatch() throws SQLException {
        setLocalUpdateCount(-1);
        return batchStatementExecutor.executeBatch();
    }
    
    /**
     * {@code currentResultSet}有值时返回 {@code currentResultSet}.
     *
     * @return JDBC 结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public ResultSet getResultSet() throws SQLException {
        if (null != queryContext && queryContext.getSqlStatementContext().getSqlStatement() instanceof DistSQLStatement) {
            return currentResultSet;
        }
        if (null != currentResultSet) {
            return currentResultSet;
        }
        driverExecutorFacade.getResultSet(metaData.getDatabase(usedDatabaseName), queryContext, this, statements).ifPresent(optional -> currentResultSet = optional);
        return currentResultSet;
    }
    
    /**
     * 取 {@code statementOption.getResultSetType} 的返回值作为本次调用结果.
     */
    @SuppressWarnings("MagicConstant")
    @Override
    public int getResultSetType() {
        return statementOption.getResultSetType();
    }
    
    /**
     * 取 {@code statementOption.getResultSetConcurrency} 的返回值作为本次调用结果.
     */
    @SuppressWarnings("MagicConstant")
    @Override
    public int getResultSetConcurrency() {
        return statementOption.getResultSetConcurrency();
    }
    
    /**
     * 取 {@code statementOption.getResultSetHoldability} 的返回值作为本次调用结果.
     */
    @Override
    public int getResultSetHoldability() {
        return statementOption.getResultSetHoldability();
    }
    
    /**
     * 此方法实现 {@link AbstractStatementAdapter#isAccumulate} 定义的契约.
     */
    @Override
    public boolean isAccumulate() {
        for (DataNodeRuleAttribute each : metaData.getDatabase(usedDatabaseName).getRuleMetaData().getAttributes(DataNodeRuleAttribute.class)) {
            if (each.isNeedAccumulate(queryContext.getSqlStatementContext().getTablesContext().getTableNames())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 返回语句集合.
     *
     * @see AbstractStatementAdapter#getRoutedStatements
     */
    @Override
    public Collection<Statement> getRoutedStatements() {
        return statements;
    }
    
    /**
     * 取得生成的键集合.
     *
     * @return JDBC 结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public ResultSet getGeneratedKeys() throws SQLException {
        Optional<GeneratedKeyContext> generatedKey = findGeneratedKey();
        if (returnGeneratedKeys && generatedKey.isPresent() && !generatedKey.get().getGeneratedValues().isEmpty()) {
            return new GeneratedKeysResultSet(getGeneratedKeysColumnName(generatedKey.get().getColumnName()), generatedKey.get().getGeneratedValues().iterator(), this);
        }
        String columnName = generatedKey.map(GeneratedKeyContext::getColumnName).orElse(null);
        String generatedKeysColumnName = getGeneratedKeysColumnName(columnName);
        Collection<Comparable<?>> generatedValues = new LinkedList<>();
        for (Statement each : statements) {
            ResultSet resultSet = each.getGeneratedKeys();
            while (resultSet.next()) {
                generatedValues.add(GeneratedValueUtils.getGeneratedValue(resultSet, generatedKeysColumnName, columnName));
            }
        }
        return new GeneratedKeysResultSet(generatedKeysColumnName, generatedValues.iterator(), this);
    }
    
    /**
     * 本次查询的语句、实参及连接上下文为空时返回 {@code Optional.empty()}.
     *
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<GeneratedKeyContext> findGeneratedKey() {
        if (null == queryContext) {
            return Optional.empty();
        }
        SQLStatementContext sqlStatementContext = queryContext.getSqlStatementContext();
        return sqlStatementContext instanceof InsertStatementContext ? ((InsertStatementContext) sqlStatementContext).getGeneratedKeyContext() : Optional.empty();
    }
    
    /**
     * 取得生成的键集合列名.
     *
     * @param columnName 列名
     * @return 生成键的列名
     */
    private String getGeneratedKeysColumnName(final String columnName) {
        Optional<DialectGeneratedKeyOption> generatedKeyOption =
                new DatabaseTypeRegistry(connection.getContextManager().getDatabase(usedDatabaseName).getProtocolType()).getDialectDatabaseMetaData().getGeneratedKeyOption();
        return generatedKeyOption.isPresent() ? generatedKeyOption.get().getColumnName() : columnName;
    }
    
    /**
     * 对 {@code driverExecutorFacade} 执行关闭资源操作.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see AbstractStatementAdapter#closeExecutor
     */
    @Override
    protected void closeExecutor() throws SQLException {
        if (null != queryContext && queryContext.getSqlStatementContext().getSqlStatement() instanceof DistSQLStatement && null != currentResultSet) {
            currentResultSet.close();
        }
        driverExecutorFacade.close();
    }
}

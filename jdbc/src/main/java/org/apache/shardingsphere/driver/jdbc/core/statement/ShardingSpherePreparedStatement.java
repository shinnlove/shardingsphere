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
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.database.exception.core.SQLExceptionTransformEngine;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.UnknownDatabaseException;
import org.apache.shardingsphere.distsql.statement.DistSQLStatement;
import org.apache.shardingsphere.driver.executor.callback.add.StatementAddCallback;
import org.apache.shardingsphere.driver.executor.callback.replay.StatementReplayCallback;
import org.apache.shardingsphere.driver.executor.engine.batch.preparedstatement.DriverExecuteBatchExecutor;
import org.apache.shardingsphere.driver.executor.engine.facade.DriverExecutorFacade;
import org.apache.shardingsphere.driver.jdbc.adapter.AbstractPreparedStatementAdapter;
import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.GeneratedKeysResultSet;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSet;
import org.apache.shardingsphere.driver.jdbc.core.statement.metadata.ShardingSphereParameterMetaData;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.aware.ParameterAware;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.CommonSQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.binder.engine.SQLBindEngine;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.syntax.EmptySQLException;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.StatementOption;
import org.apache.shardingsphere.infra.hint.HintManager;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.hint.SQLHintUtils;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;
import org.apache.shardingsphere.infra.rule.attribute.resoure.StorageConnectorReusableRuleAttribute;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.parser.rule.SQLParserRule;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

import java.sql.ParameterMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 持有一次 prepare 的语句结构和绑定上下文。执行时取本次参数生成 QueryContext。仅在语句允许复用且已有物理语句的快捷路径中直接重放参数。
 * ShardingSphere prepared statement.
 */
@HighFrequencyInvocation
public final class ShardingSpherePreparedStatement extends AbstractPreparedStatementAdapter {
    
    /** 数据库连接.  */
    @Getter
    private final ShardingSphereConnection connection;
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    /** SQL.  */
    private final String sql;
    
    /** 从 SQL 提取的 Hint 信息.  */
    private final HintValueContext hintValueContext;
    
    /** 准备阶段得到的语句上下文，执行时可结合新参数绑定.  */
    private final SQLStatementContext sqlStatementContext;
    
    /** 本次语句实际使用的逻辑数据库.  */
    @Getter
    private final ShardingSphereDatabase usedDatabase;
    
    /** 创建物理语句时使用的 JDBC 选项.  */
    private final StatementOption statementOption;
    
    @Getter(AccessLevel.PROTECTED)
    private final StatementManager statementManager;
    
    @Getter
    private final ParameterMetaData parameterMetaData;
    
    private final DriverExecutorFacade driverExecutorFacade;
    
    private final DistSQLStatementExecutor distSQLStatementExecutor;
    
    private final DriverExecuteBatchExecutor executeBatchExecutor;
    
    private final List<PreparedStatement> statements = new ArrayList<>();
    
    /** 与实际语句对应的参数列表，改写后可能不同于应用最初提交的参数.  */
    private final List<List<Object>> parameterSets = new ArrayList<>();
    
    private final Collection<Comparable<?>> generatedValues = new LinkedList<>();
    
    private boolean hasBatchGeneratedValues;
    
    /** 构造时根据本库规则的复用属性及当时的线程 Hint 状态计算，之后每次执行都读取这个固定值.  */
    private final boolean statementsCacheable;
    
    /** 结果列标签与下标的映射.  */
    private Map<String, Integer> columnLabelAndIndexMap;
    
    private ResultSet currentResultSet;
    
    private ResultSet currentBatchGeneratedKeysResultSet;
    
    /** 本次查询的语句、实参及连接上下文.  */
    private QueryContext queryContext;
    
    public ShardingSpherePreparedStatement(final ShardingSphereConnection connection, final String sql) throws SQLException {
        this(connection, sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT, false, null);
    }
    
    public ShardingSpherePreparedStatement(final ShardingSphereConnection connection, final String sql, final int resultSetType, final int resultSetConcurrency) throws SQLException {
        this(connection, sql, resultSetType, resultSetConcurrency, ResultSet.HOLD_CURSORS_OVER_COMMIT, false, null);
    }
    
    public ShardingSpherePreparedStatement(final ShardingSphereConnection connection, final String sql, final int autoGeneratedKeys) throws SQLException {
        this(connection, sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT, RETURN_GENERATED_KEYS == autoGeneratedKeys, null);
    }
    
    public ShardingSpherePreparedStatement(final ShardingSphereConnection connection, final String sql, final String[] columns) throws SQLException {
        this(connection, sql, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY, ResultSet.HOLD_CURSORS_OVER_COMMIT, true, columns);
    }
    
    public ShardingSpherePreparedStatement(final ShardingSphereConnection connection, final String sql, final int resultSetType, final int resultSetConcurrency,
                                           final int resultSetHoldability) throws SQLException {
        this(connection, sql, resultSetType, resultSetConcurrency, resultSetHoldability, false, null);
    }
    
    /**
     * 初始化 {@code statementManager}，由 {@code StatementManager} 承担该对象内的相应职责.
     *
     * @param connection 数据库连接
     * @param originSQL 调用方传入的原始 SQL
     * @param resultSetType JDBC 结果集类型
     * @param resultSetConcurrency JDBC 结果集并发模式
     * @param resultSetHoldability 提交事务时的结果集保持方式
     * @param returnGeneratedKeys 是否返回生成的键
     * @param columns 列集合
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private ShardingSpherePreparedStatement(final ShardingSphereConnection connection, final String originSQL, final int resultSetType, final int resultSetConcurrency,
                                            final int resultSetHoldability, final boolean returnGeneratedKeys, final String[] columns) throws SQLException {
        ShardingSpherePreconditions.checkNotEmpty(originSQL, () -> new EmptySQLException().toSQLException());
        this.connection = connection;
        metaData = connection.getContextManager().getMetaDataContexts().getMetaData();
        sql = SQLHintUtils.removeHint(originSQL);
        hintValueContext = SQLHintUtils.extractHint(originSQL);
        ShardingSphereDatabase currentDatabase = metaData.getDatabase(connection.getCurrentDatabaseName());
        ShardingSpherePreconditions.checkNotNull(currentDatabase,
                () -> SQLExceptionTransformEngine.toSQLException(new UnknownDatabaseException(connection.getCurrentDatabaseName()), metaData.getProtocolType()));
        // 此处解析带占位符的 SQL 结构，实际分片键值在执行时才提供。
        SQLStatement sqlStatement = metaData.getGlobalRuleMetaData().getSingleRule(SQLParserRule.class).getSQLParserEngine(currentDatabase.getProtocolType()).parse(sql, true);
        // 管理语句只建立通用上下文，普通 SQL 需要通过绑定器结合当前库的元数据。
        sqlStatementContext = sqlStatement instanceof DistSQLStatement
                ? new CommonSQLStatementContext(sqlStatement)
                : new SQLBindEngine(metaData, connection.getCurrentDatabaseName(), hintValueContext).bind(sqlStatement);
        String usedDatabaseName = sqlStatementContext.getTablesContext().getDatabaseName().orElse(connection.getCurrentDatabaseName());
        connection.getDatabaseConnectionManager().getConnectionContext().setCurrentDatabaseName(connection.getCurrentDatabaseName());
        usedDatabase = metaData.getDatabase(usedDatabaseName);
        ShardingSpherePreconditions.checkNotNull(usedDatabase, () -> SQLExceptionTransformEngine.toSQLException(new UnknownDatabaseException(usedDatabaseName), currentDatabase.getProtocolType()));
        statementOption = returnGeneratedKeys ? new StatementOption(true, columns) : new StatementOption(resultSetType, resultSetConcurrency, resultSetHoldability);
        statementManager = new StatementManager();
        connection.registerStatementManager(statementManager);
        distSQLStatementExecutor = new DistSQLStatementExecutor(connection, statementManager, this);
        parameterMetaData = new ShardingSphereParameterMetaData(sqlStatement);
        driverExecutorFacade = new DriverExecutorFacade(connection, statementOption, statementManager, JDBCDriverType.PREPARED_STATEMENT, currentDatabase);
        executeBatchExecutor = new DriverExecuteBatchExecutor(connection, metaData, statementOption, statementManager, usedDatabase);
        statementsCacheable = isStatementsCacheable();
    }
    
    /**
     * 要求当前库的全部规则都暴露可重用存储连接器的属性，且没有实例化 HintManager，才允许复用已创建的物理语句.
     *
     * @return 布尔值
     */
    private boolean isStatementsCacheable() {
        return usedDatabase.getRuleMetaData().getAttributes(StorageConnectorReusableRuleAttribute.class).size() == usedDatabase.getRuleMetaData().getRules().size()
                && !HintManager.isInstantiated();
    }
    
    /**
     * 设置参数.
     *
     * @param parameterIndex 参数位置
     * @param value 值
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see AbstractPreparedStatementAdapter#setParameter
     */
    @Override
    protected void setParameter(final int parameterIndex, final Object value) throws SQLException {
        int parameterCount = getParameterMetaData().getParameterCount();
        ShardingSpherePreconditions.checkState(parameterIndex >= 1 && parameterIndex <= parameterCount,
                () -> new SQLException(String.format("Parameter index '%d' is out of range. Number of parameters: %d.", parameterIndex, parameterCount)));
        super.setParameter(parameterIndex, value);
    }
    
    /**
     * 先读取构造时保存的复用标志。标志开启且已有物理语句时重放参数，其他情况按本次实参创建 QueryContext，分派 DistSQL 或普通查询.
     *
     * @return JDBC 结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see java.sql.PreparedStatement#executeQuery()
     */
    @Override
    public ResultSet executeQuery() throws SQLException {
        try {
            // 构造时已允许复用且当前持有物理语句时重放参数，否则进入常规分派。
            if (statementsCacheable && !statements.isEmpty()) {
                resetParameters();
                return statements.iterator().next().executeQuery();
            }
            clearPrevious();
            QueryContext queryContext = createQueryContext();
            this.queryContext = queryContext;
            handleAutoCommitBeforeExecution(queryContext.getSqlStatementContext().getSqlStatement(), connection);
            if (sqlStatementContext.getSqlStatement() instanceof DistSQLStatement) {
                currentResultSet = distSQLStatementExecutor.executeQuery(queryContext);
                return currentResultSet;
            }
            findGeneratedKey().ifPresent(optional -> generatedValues.addAll(optional.getGeneratedValues()));
            currentResultSet =
                    driverExecutorFacade.executeQuery(usedDatabase, metaData, queryContext, this, columnLabelAndIndexMap, (StatementAddCallback<PreparedStatement>) this::addStatements,
                            createReplayCallback());
            if (currentResultSet instanceof ShardingSphereResultSet) {
                columnLabelAndIndexMap = ((ShardingSphereResultSet) currentResultSet).getColumnLabelAndIndexMap();
            }
            return currentResultSet;
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw SQLExceptionTransformEngine.toSQLException(ex, usedDatabase.getProtocolType());
        } finally {
            executeBatchExecutor.clear();
            clearParameters();
        }
    }
    
    /**
     * 添加语句集合.
     *
     * @param statements 语句集合
     * @param parameterSets parameter sets
     */
    private void addStatements(final Collection<PreparedStatement> statements, final Collection<List<Object>> parameterSets) {
        this.statements.addAll(statements);
        this.parameterSets.addAll(parameterSets);
    }
    
    private void resetParameters() throws SQLException {
        replaySetParameter(statements, Collections.singletonList(getParameters()));
    }
    
    /**
     * 执行当前预编译更新并返回受影响行数。已缓存物理语句时重放参数，DistSQL 更新返回 0，普通更新调用驱动执行器并收集已生成的键.
     *
     * @return 此次更新影响的行数，DistSQL 更新返回 0
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see java.sql.PreparedStatement#executeUpdate()
     */
    @Override
    public int executeUpdate() throws SQLException {
        try {
            // 构造时已允许复用且当前持有物理语句时重放参数，否则进入常规分派。
            if (statementsCacheable && !statements.isEmpty()) {
                resetParameters();
                return statements.iterator().next().executeUpdate();
            }
            clearPrevious();
            QueryContext queryContext = createQueryContext();
            this.queryContext = queryContext;
            handleAutoCommitBeforeExecution(queryContext.getSqlStatementContext().getSqlStatement(), connection);
            if (sqlStatementContext.getSqlStatement() instanceof DistSQLStatement) {
                distSQLStatementExecutor.executeUpdate(queryContext);
                setLocalUpdateCount(0);
                return 0;
            }
            int result = driverExecutorFacade.executeUpdate(usedDatabase, metaData, queryContext,
                    (sql, statement) -> ((PreparedStatement) statement).executeUpdate(), (StatementAddCallback<PreparedStatement>) this::addStatements, createReplayCallback());
            findGeneratedKey().ifPresent(optional -> generatedValues.addAll(optional.getGeneratedValues()));
            return result;
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw SQLExceptionTransformEngine.toSQLException(ex, usedDatabase.getProtocolType());
        } finally {
            clearBatch();
        }
    }
    
    /**
     * 执行当前预编译语句并报告首个结果的种类。缓存路径委托物理语句，DistSQL 区分查询与更新，普通 SQL 交给驱动执行器.
     *
     * @return 首个结果为 ResultSet 时返回 true，为更新计数或没有结果时返回 false
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see java.sql.PreparedStatement#execute()
     */
    @Override
    public boolean execute() throws SQLException {
        try {
            // 构造时已允许复用且当前持有物理语句时重放参数，否则进入常规分派。
            if (statementsCacheable && !statements.isEmpty()) {
                resetParameters();
                return statements.iterator().next().execute();
            }
            clearPrevious();
            this.queryContext = createQueryContext();
            handleAutoCommitBeforeExecution(queryContext.getSqlStatementContext().getSqlStatement(), connection);
            if (sqlStatementContext.getSqlStatement() instanceof DistSQLStatement) {
                if (distSQLStatementExecutor.isQuery(queryContext)) {
                    currentResultSet = distSQLStatementExecutor.executeQuery(queryContext);
                    return true;
                }
                distSQLStatementExecutor.executeUpdate(queryContext);
                setLocalUpdateCount(0);
                return false;
            }
            boolean result = driverExecutorFacade.execute(usedDatabase, metaData, queryContext, (sql, statement) -> ((PreparedStatement) statement).execute(),
                    (StatementAddCallback<PreparedStatement>) this::addStatements, createReplayCallback());
            findGeneratedKey().ifPresent(optional -> generatedValues.addAll(optional.getGeneratedValues()));
            return result;
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SQLException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw SQLExceptionTransformEngine.toSQLException(ex, usedDatabase.getProtocolType());
        } finally {
            clearBatch();
        }
    }
    
    /**
     * 满足 {@code sqlStatementContext.getSqlStatement() instanceof DistSQLStatement}时返回 {@code currentResultSet}.
     *
     * @return JDBC 结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public ResultSet getResultSet() throws SQLException {
        if (sqlStatementContext.getSqlStatement() instanceof DistSQLStatement) {
            return currentResultSet;
        }
        if (null != currentResultSet) {
            return currentResultSet;
        }
        driverExecutorFacade.getResultSet(usedDatabase, queryContext, this, statements).ifPresent(optional -> currentResultSet = optional);
        if (null == columnLabelAndIndexMap && currentResultSet instanceof ShardingSphereResultSet) {
            columnLabelAndIndexMap = ((ShardingSphereResultSet) currentResultSet).getColumnLabelAndIndexMap();
        }
        return currentResultSet;
    }
    
    /**
     * 复制当前参数，并在支持参数绑定的语句上下文上重新绑定.相同 SQL 模板的两次执行可以命中不同分片.
     *
     * @return 本次查询的语句、实参及连接上下文
     */
    private QueryContext createQueryContext() {
        // 固定本次执行使用的参数列表，再交给绑定与分片条件提取。
        List<Object> params = new ArrayList<>(getParameters());
        if (sqlStatementContext instanceof ParameterAware) {
            ((ParameterAware) sqlStatementContext).bindParameters(params);
        }
        return new QueryContext(sqlStatementContext, sql, params, hintValueContext, connection.getDatabaseConnectionManager().getConnectionContext(), metaData, true);
    }
    
    /**
     * 创建重放语句设置及参数的回调.
     *
     * @return {@code StatementReplayCallback} 类型的结果
     */
    private StatementReplayCallback createReplayCallback() {
        return this::replay;
    }
    
    /**
     * 将各实际语句对应的改写参数和逻辑语句上记录的设置重放到物理 PreparedStatement.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void replay() throws SQLException {
        replaySetParameter(statements, parameterSets);
        replayStatementMethods(statements);
    }
    
    private void replayStatementMethods(final Collection<? extends Statement> statements) throws SQLException {
        for (Statement each : statements) {
            getMethodInvocationRecorder().replay(each);
        }
    }
    
    /**
     * 重放集合参数.
     *
     * @param statements 语句集合
     * @param parameterSets parameter sets
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void replaySetParameter(final List<PreparedStatement> statements, final List<List<Object>> parameterSets) throws SQLException {
        for (int i = 0; i < statements.size(); i++) {
            replaySetParameter(statements.get(i), parameterSets.get(i));
        }
    }
    
    /**
     * 对 {@code statements} 执行清空已有条目操作.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void clearPrevious() throws SQLException {
        if (sqlStatementContext.getSqlStatement() instanceof DistSQLStatement && null != currentResultSet) {
            currentResultSet.close();
        }
        currentResultSet = null;
        setLocalUpdateCount(-1);
        statements.clear();
        parameterSets.clear();
        generatedValues.clear();
        hasBatchGeneratedValues = false;
    }
    
    /**
     * 查找生成的键.
     *
     * @return 本次调用返回的 {@code Optional<GeneratedKeyContext>}
     */
    private Optional<GeneratedKeyContext> findGeneratedKey() {
        return sqlStatementContext instanceof InsertStatementContext ? ((InsertStatementContext) sqlStatementContext).getGeneratedKeyContext() : Optional.empty();
    }
    
    /**
     * {@code currentBatchGeneratedKeysResultSet}有值时返回 {@code currentBatchGeneratedKeysResultSet}.
     *
     * @return JDBC 结果集
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public ResultSet getGeneratedKeys() throws SQLException {
        if (null != currentBatchGeneratedKeysResultSet) {
            return currentBatchGeneratedKeysResultSet;
        }
        Optional<GeneratedKeyContext> generatedKey = findGeneratedKey();
        if (generatedKey.isPresent() && statementOption.isReturnGeneratedKeys() && !generatedValues.isEmpty()) {
            return new GeneratedKeysResultSet(getGeneratedKeysColumnName(generatedKey.get().getColumnName()), generatedValues.iterator(), this);
        }
        String columnName = generatedKey.map(GeneratedKeyContext::getColumnName).orElse(null);
        String generatedKeysColumnName = getGeneratedKeysColumnName(columnName);
        for (PreparedStatement each : statements) {
            ResultSet resultSet = each.getGeneratedKeys();
            while (resultSet.next()) {
                generatedValues.add(GeneratedValueUtils.getGeneratedValue(resultSet, generatedKeysColumnName, columnName));
            }
        }
        return new GeneratedKeysResultSet(generatedKeysColumnName, generatedValues.iterator(), this);
    }
    
    /**
     * 取得生成的键集合列名.
     *
     * @param columnName 列名
     * @return 生成键的列名
     */
    private String getGeneratedKeysColumnName(final String columnName) {
        Optional<DialectGeneratedKeyOption> generatedKeyOption = new DatabaseTypeRegistry(usedDatabase.getProtocolType()).getDialectDatabaseMetaData().getGeneratedKeyOption();
        return generatedKeyOption.isPresent() ? generatedKeyOption.get().getColumnName() : columnName;
    }
    
    /**
     * 添加批量.
     */
    @Override
    public void addBatch() {
        if (!hasBatchGeneratedValues) {
            generatedValues.clear();
            hasBatchGeneratedValues = true;
        }
        currentResultSet = null;
        this.queryContext = createQueryContext();
        executeBatchExecutor.addBatch(queryContext, usedDatabase);
        findGeneratedKey().ifPresent(optional -> generatedValues.addAll(optional.getGeneratedValues()));
        clearParameters();
    }
    
    @Override
    public int[] executeBatch() throws SQLException {
        setLocalUpdateCount(-1);
        try {
            if (!hasBatchGeneratedValues) {
                generatedValues.clear();
            }
            return executeBatchExecutor.executeBatch(usedDatabase, sqlStatementContext, generatedValues, statementOption,
                    (StatementAddCallback<PreparedStatement>) (statements, parameterSets) -> this.statements.addAll(statements),
                    this::replaySetParameter,
                    () -> {
                        currentBatchGeneratedKeysResultSet = getGeneratedKeys();
                        statements.clear();
                    });
            // CHECKSTYLE:OFF
        } catch (final RuntimeException ex) {
            // CHECKSTYLE:ON
            handleExceptionInTransaction(connection, metaData);
            throw SQLExceptionTransformEngine.toSQLException(ex, usedDatabase.getProtocolType());
        } finally {
            clearBatch();
        }
    }
    
    /**
     * 对 {@code executeBatchExecutor} 执行清空已有条目操作.
     */
    @Override
    public void clearBatch() {
        if (!(sqlStatementContext.getSqlStatement() instanceof DistSQLStatement)) {
            currentResultSet = null;
        }
        closeCurrentBatchGeneratedKeysResultSet();
        executeBatchExecutor.clear();
        clearParameters();
        hasBatchGeneratedValues = false;
    }
    
    private void closeCurrentBatchGeneratedKeysResultSet() {
        if (null != currentBatchGeneratedKeysResultSet) {
            try {
                currentBatchGeneratedKeysResultSet.close();
            } catch (final SQLException ignored) {
            } finally {
                currentBatchGeneratedKeysResultSet = null;
            }
        }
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
     * 此方法实现 {@link org.apache.shardingsphere.driver.jdbc.adapter.AbstractStatementAdapter#isAccumulate} 定义的契约.
     */
    @Override
    public boolean isAccumulate() {
        for (DataNodeRuleAttribute each : usedDatabase.getRuleMetaData().getAttributes(DataNodeRuleAttribute.class)) {
            if (each.isNeedAccumulate(sqlStatementContext.getTablesContext().getTableNames())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 返回语句集合.
     *
     * @see org.apache.shardingsphere.driver.jdbc.adapter.AbstractStatementAdapter#getRoutedStatements
     */
    @Override
    public Collection<PreparedStatement> getRoutedStatements() {
        return statements;
    }
    
    /**
     * 对 {@code driverExecutorFacade} 执行关闭资源操作.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.driver.jdbc.adapter.AbstractStatementAdapter#closeExecutor
     */
    @Override
    protected void closeExecutor() throws SQLException {
        if (sqlStatementContext.getSqlStatement() instanceof DistSQLStatement && null != currentResultSet) {
            currentResultSet.close();
        }
        driverExecutorFacade.close();
    }
}

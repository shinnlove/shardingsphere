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

package org.apache.shardingsphere.sqlfederation.provider.calcite.processor;

import lombok.RequiredArgsConstructor;
import org.apache.calcite.adapter.enumerable.EnumerableConvention;
import org.apache.calcite.adapter.enumerable.EnumerableRel.Prefer;
import org.apache.calcite.linq4j.Enumerator;
import org.apache.calcite.plan.Convention;
import org.apache.calcite.runtime.Bindable;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.schema.Table;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.binder.context.segment.select.pagination.PaginationContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutor;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutorCallback;
import org.apache.shardingsphere.infra.executor.sql.execute.result.ExecuteResult;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.DriverExecutionPrepareEngine;
import org.apache.shardingsphere.infra.metadata.statistics.ShardingSphereStatistics;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sqlfederation.compiler.SQLFederationExecutionPlan;
import org.apache.shardingsphere.sqlfederation.compiler.context.CompilerContext;
import org.apache.shardingsphere.sqlfederation.compiler.exception.SQLFederationSchemaNotFoundException;
import org.apache.shardingsphere.sqlfederation.compiler.metadata.schema.SQLFederationTable;
import org.apache.shardingsphere.sqlfederation.compiler.rel.converter.SQLFederationRelConverter;
import org.apache.shardingsphere.sqlfederation.context.SQLFederationContext;
import org.apache.shardingsphere.sqlfederation.executor.context.ExecutorBindContext;
import org.apache.shardingsphere.sqlfederation.executor.context.ExecutorContext;
import org.apache.shardingsphere.sqlfederation.executor.enumerable.implementor.EnumerableScanImplementor;
import org.apache.shardingsphere.sqlfederation.provider.calcite.resultset.SQLFederationResultSet;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 联邦查询中的{@code SQLFederationProcessor}，保存{@code statistics}、{@code jdbcExecutor}、{@code executorContext}。
 * SQL federation processor.
 */
@RequiredArgsConstructor
public final class SQLFederationProcessor {
    
    private static final BigInteger MIN_PAGINATION_PARAMETER = BigInteger.valueOf(Integer.MIN_VALUE);
    
    private static final BigInteger MAX_PAGINATION_PARAMETER = BigInteger.valueOf(Integer.MAX_VALUE);
    
    private final ShardingSphereStatistics statistics;
    
    private final JDBCExecutor jdbcExecutor;
    
    private ExecutorContext executorContext;
    
    public SQLFederationProcessor(final ShardingSphereStatistics statistics) {
        this(statistics, null);
    }
    
    /**
     * {@code schemaPlus}为空时提前结束本次处理。
     * Prepare.
     *
     * @param prepareEngine 准备物理连接和语句的执行引擎 (prepare engine)
     * @param queryCallback query callback
     * @param currentDatabaseName 会话当前选用的数据库名 (current database name)
     * @param currentSchemaName 当前Schema 名称 (current schema name)
     * @param federationContext federation context
     * @param compilerContext compiler context
     * @param schemaPlus SQL federation schema
     */
    public void prepare(final DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> prepareEngine, final JDBCExecutorCallback<? extends ExecuteResult> queryCallback,
                        final String currentDatabaseName, final String currentSchemaName, final SQLFederationContext federationContext, final CompilerContext compilerContext,
                        final SchemaPlus schemaPlus) {
        if (null == schemaPlus) {
            return;
        }
        executorContext = federationContext.isPreview()
                ? new ExecutorContext(prepareEngine, queryCallback, statistics, currentDatabaseName, currentSchemaName, federationContext.getProcessId())
                : new ExecutorContext(prepareEngine, jdbcExecutor, queryCallback, statistics, currentDatabaseName, currentSchemaName, federationContext.getProcessId());
        EnumerableScanImplementor scanImplementor = new EnumerableScanImplementor(federationContext.getQueryContext(), compilerContext, executorContext);
        SQLStatementContext sqlStatementContext = federationContext.getQueryContext().getSqlStatementContext();
        Collection<SimpleTableSegment> simpleTables = sqlStatementContext.getTablesContext().getSimpleTables();
        for (SimpleTableSegment each : simpleTables) {
            Table table = getTable(currentDatabaseName, currentSchemaName, schemaPlus, each, sqlStatementContext.getSqlStatement().getDatabaseType(), federationContext.getQueryContext().getSql());
            if (table instanceof SQLFederationTable) {
                ((SQLFederationTable) table).setScanImplementor(scanImplementor);
            }
        }
    }
    
    /**
     * 取得表.
     *
     * @param currentDatabaseName 会话当前选用的数据库名
     * @param currentSchemaName 当前Schema 名称
     * @param schemaPlus schema plus
     * @param tableSegment 表片段
     * @param databaseType 数据库方言类型
     * @param sql SQL
     * @return 表
     */
    private Table getTable(final String currentDatabaseName, final String currentSchemaName, final SchemaPlus schemaPlus, final SimpleTableSegment tableSegment, final DatabaseType databaseType,
                           final String sql) {
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData();
        String originalDatabase = tableSegment.getTableName().getTableBoundInfo().map(optional -> optional.getOriginalDatabase().getValue()).orElse(currentDatabaseName);
        String originalScheme = tableSegment.getTableName().getTableBoundInfo().map(optional -> optional.getOriginalSchema().getValue()).orElse(currentSchemaName);
        SchemaPlus currentSchemaPlus = dialectDatabaseMetaData.getSchemaOption().getDefaultSchema().isPresent() ? getNestedSchemaPlus(schemaPlus, originalDatabase, originalScheme, sql)
                : getSchemaPlus(schemaPlus, originalDatabase, sql);
        return currentSchemaPlus.tables().get(tableSegment.getTableName().getIdentifier().getValue());
    }
    
    /**
     * 为 {@link #getTable} 计算所需结果，返回路径使用 {@code getSchemaPlus(databaseSchema, schemaName, sql)}.
     *
     * @param schemaPlus schema plus
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @param sql SQL
     * @return {@code SchemaPlus} 类型的结果
     */
    private SchemaPlus getNestedSchemaPlus(final SchemaPlus schemaPlus, final String databaseName, final String schemaName, final String sql) {
        SchemaPlus databaseSchema = getSchemaPlus(schemaPlus, databaseName, sql);
        return getSchemaPlus(databaseSchema, schemaName, sql);
    }
    
    /**
     * 校验失败的分支使用 {@code SQLFederationSchemaNotFoundException} 说明失败原因.
     *
     * @param schemaPlus schema plus
     * @param schemaName Schema 名称
     * @param sql SQL
     * @return 结果
     */
    private SchemaPlus getSchemaPlus(final SchemaPlus schemaPlus, final String schemaName, final String sql) {
        SchemaPlus result = schemaPlus.subSchemas().get(schemaName);
        ShardingSpherePreconditions.checkNotNull(result, () -> new SQLFederationSchemaNotFoundException(schemaName, sql));
        return result;
    }
    
    /**
     * Release.
     *
     * @param currentDatabaseName current database name
     * @param currentSchemaName current schema name
     * @param queryContext query context
     * @param schemaPlus SQL federation schema
     */
    public void release(final String currentDatabaseName, final String currentSchemaName, final QueryContext queryContext, final SchemaPlus schemaPlus) {
        Collection<SimpleTableSegment> simpleTables = queryContext.getSqlStatementContext().getTablesContext().getSimpleTables();
        for (SimpleTableSegment each : simpleTables) {
            Table table = getTable(currentDatabaseName, currentSchemaName, schemaPlus, each, queryContext.getSqlStatementContext().getSqlStatement().getDatabaseType(), queryContext.getSql());
            if (table instanceof SQLFederationTable) {
                ((SQLFederationTable) table).clearScanImplementor();
            }
        }
    }
    
    /**
     * 处理 {@code executePlan} 时使用 {@link ExecutorBindContext}、{@link SQLFederationResultSet}。
     * Execute plan.
     *
     * @param executionPlan execution plan
     * @param converter converter
     * @param federationContext federation context
     * @param schemaPlus SQL federation schema
     * @return resultset
     */
    public ResultSet executePlan(final SQLFederationExecutionPlan executionPlan,
                                 final SQLFederationRelConverter converter, final SQLFederationContext federationContext, final SchemaPlus schemaPlus) {
        Bindable<Object> executablePlan = SQLFederationExecutionPlan.toBindable(executionPlan.getPhysicalPlan(), Collections.emptyMap(), null, Prefer.ARRAY);
        SelectStatementContext selectStatementContext = (SelectStatementContext) federationContext.getQueryContext().getSqlStatementContext();
        Map<String, Object> params = createParameters(selectStatementContext, federationContext.getQueryContext().getParameters());
        Enumerator<Object> enumerator = executablePlan.bind(new ExecutorBindContext(converter, params)).enumerator();
        List<Projection> expandProjections = selectStatementContext.getProjectionsContext().getExpandProjections();
        SQLFederationResultSet result = new SQLFederationResultSet(enumerator, schemaPlus, expandProjections,
                selectStatementContext.getSqlStatement().getDatabaseType(), executionPlan.getResultColumnType(), federationContext.getProcessId());
        if (federationContext.isPreview()) {
            federationContext.getPreviewExecutionUnits().addAll(executorContext.getPreviewExecutionUnits());
        }
        return result;
    }
    
    /**
     * 创建参数列表.
     *
     * @param selectStatementContext 选择语句上下文
     * @param params 当前调用的参数列表
     * @return 结果
     */
    private Map<String, Object> createParameters(final SelectStatementContext selectStatementContext, final List<Object> params) {
        Collection<Integer> paginationParameterIndexes = getPaginationParameterIndexes(selectStatementContext);
        Map<String, Object> result = new HashMap<>(params.size(), 1F);
        int index = 0;
        for (Object each : params) {
            result.put("?" + index, paginationParameterIndexes.contains(index) ? convertPaginationParameter(each) : each);
            index++;
        }
        return result;
    }
    
    /**
     * 取得分页参数索引集合.
     *
     * @param selectStatementContext 选择语句上下文
     * @return 分页参数索引集合
     */
    private Collection<Integer> getPaginationParameterIndexes(final SelectStatementContext selectStatementContext) {
        Collection<Integer> result = new LinkedList<>();
        collectPaginationParameterIndexes(result, selectStatementContext.getPaginationContext());
        for (SelectStatementContext each : selectStatementContext.getSubqueryContexts().values()) {
            result.addAll(getPaginationParameterIndexes(each));
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #getPaginationParameterIndexes}.
     *
     * @param result 结果
     * @param paginationContext 分页上下文
     */
    private void collectPaginationParameterIndexes(final Collection<Integer> result, final PaginationContext paginationContext) {
        paginationContext.getOffsetParameterIndex().ifPresent(result::add);
        paginationContext.getRowCountParameterIndex().ifPresent(result::add);
    }
    
    /**
     * 满足 {@code !(value instanceof Number)}时返回 {@code value}.
     *
     * @param value 值
     * @return {@code Object} 类型的结果
     */
    private Object convertPaginationParameter(final Object value) {
        if (!(value instanceof Number)) {
            return value;
        }
        BigInteger integerValue = getIntegerValue((Number) value);
        ShardingSpherePreconditions.checkState(integerValue.compareTo(MIN_PAGINATION_PARAMETER) >= 0 && integerValue.compareTo(MAX_PAGINATION_PARAMETER) <= 0,
                () -> new IllegalArgumentException(String.format("SQL federation pagination parameter value `%s` is out of integer range.", value)));
        return integerValue.intValue();
    }
    
    /**
     * 取得整数值.
     *
     * @param value 值
     * @return 整数值
     * @throws IllegalArgumentException 传入值不符合方法检查的约束
     */
    private BigInteger getIntegerValue(final Number value) {
        try {
            return new BigDecimal(value.toString()).toBigIntegerExact();
        } catch (final NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException(String.format("SQL federation pagination parameter value `%s` must be an integer.", value), ex);
        }
    }
    
    /**
     * 从 {@code EnumerableConvention.INSTANCE} 取得结果。
     * Get convention.
     *
     * @return convention
     */
    public Convention getConvention() {
        return EnumerableConvention.INSTANCE;
    }
}

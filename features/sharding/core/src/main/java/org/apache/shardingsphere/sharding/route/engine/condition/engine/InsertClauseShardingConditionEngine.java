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

package org.apache.shardingsphere.sharding.route.engine.condition.engine;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.exception.core.exception.data.InsertColumnsAndValuesMismatchedException;
import org.apache.shardingsphere.database.exception.core.exception.syntax.table.NoSuchTableException;
import org.apache.shardingsphere.infra.algorithm.core.context.AlgorithmSQLContext;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.segment.insert.values.InsertValueContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.SchemaNotFoundException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.sharding.route.engine.condition.ExpressionConditionUtils;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingCondition;
import org.apache.shardingsphere.sharding.route.engine.condition.value.ListShardingConditionValue;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.TypeCastExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex.CommonExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.SimpleExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;
import org.apache.shardingsphere.timeservice.core.rule.TimestampServiceRule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 从 INSERT 的列与值列表确定每行的分片值，绑定参数按其在原 SQL 中的位置取值。多行插入可能产生多组条件。
 * Sharding condition engine for insert clause.
 */
@RequiredArgsConstructor
public final class InsertClauseShardingConditionEngine {
    
    /** 数据库.  */
    private final ShardingSphereDatabase database;
    
    /** 当前规则.  */
    private final ShardingRule rule;
    
    private final TimestampServiceRule timestampServiceRule;
    
    /**
     * 创建从 SQL 和参数提取的分片条件。
     * Create sharding conditions.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (SQL statement context)
     * @param params 当前调用的参数列表 (SQL parameters)
     * @return sharding conditions
     */
    public List<ShardingCondition> createShardingConditions(final InsertStatementContext sqlStatementContext, final List<Object> params) {
        List<ShardingCondition> result = null == sqlStatementContext.getInsertSelectContext()
                ? createShardingConditionsWithInsertValues(sqlStatementContext, params)
                : createShardingConditionsWithInsertSelect(sqlStatementContext, params);
        appendGeneratedKeyConditions(sqlStatementContext, result);
        return result;
    }
    
    /**
     * 创建分片条件集合包含插入值集合.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param params 当前调用的参数列表
     * @return 结果
     */
    private List<ShardingCondition> createShardingConditionsWithInsertValues(final InsertStatementContext sqlStatementContext, final List<Object> params) {
        String tableName = sqlStatementContext.getSqlStatement().getTable().map(optional -> optional.getTableName().getIdentifier().getValue())
                .orElseGet(() -> sqlStatementContext.getTablesContext().getTableNames().iterator().next());
        Collection<String> columnNames = getColumnNames(sqlStatementContext);
        List<InsertValueContext> insertValueContexts = sqlStatementContext.getInsertValueContexts();
        List<ShardingCondition> result = new ArrayList<>(insertValueContexts.size());
        int rowNumber = 0;
        for (InsertValueContext each : insertValueContexts) {
            result.add(createShardingCondition(tableName, columnNames.iterator(), each, params, ++rowNumber));
        }
        appendMissingShardingConditions(sqlStatementContext, columnNames, result);
        return result;
    }
    
    /**
     * 处理 {@code appendMissingShardingConditions} 时使用 {@link IdentifierValue}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param columnNames 列名集合
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     */
    private void appendMissingShardingConditions(final InsertStatementContext sqlStatementContext, final Collection<String> columnNames, final List<ShardingCondition> shardingConditions) {
        Optional<String> schemaName = sqlStatementContext.getTablesContext().getSchemaName();
        ShardingSphereSchema schema = schemaName.isPresent() ? database.getSchema(schemaName.get()) : database.findDefaultSchema().orElse(null);
        ShardingSpherePreconditions.checkNotNull(schema, () -> new SchemaNotFoundException(schemaName.orElseGet(database::getDefaultSchemaName)));
        IdentifierValue tableIdentifier = sqlStatementContext.getSqlStatement().getTable().map(optional -> optional.getTableName().getIdentifier())
                .orElseGet(() -> new IdentifierValue(sqlStatementContext.getTablesContext().getTableNames().iterator().next()));
        String tableName = tableIdentifier.getValue();
        ShardingSpherePreconditions.checkState(schema.containsTable(tableIdentifier), () -> new NoSuchTableException(tableName));
        for (String each : schema.getTable(tableIdentifier).findColumnNamesIfNotExistedFrom(columnNames)) {
            if (!rule.isGenerateKeyColumn(each, tableName) && rule.findShardingColumn(each, tableName).isPresent()) {
                appendMissingShardingConditions(tableName, each, shardingConditions);
            }
        }
    }
    
    private void appendMissingShardingConditions(final String tableName, final String columnName, final List<ShardingCondition> shardingConditions) {
        for (ShardingCondition each : shardingConditions) {
            each.getValues().add(new ListShardingConditionValue<>(columnName, tableName, Collections.singletonList(null)));
        }
    }
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @param insertStatementContext 插入语句上下文
     * @return 列名集合
     */
    private Collection<String> getColumnNames(final InsertStatementContext insertStatementContext) {
        Optional<GeneratedKeyContext> generatedKey = insertStatementContext.getGeneratedKeyContext();
        List<String> columnNames = insertStatementContext.getColumnNames();
        if (generatedKey.isPresent() && generatedKey.get().isGenerated()) {
            Collection<String> result = new LinkedHashSet<>(columnNames);
            result.remove(generatedKey.get().getColumnName());
            return result;
        }
        return new LinkedHashSet<>(columnNames);
    }
    
    /**
     * 创建一组分片条件.
     *
     * @param tableName 表名
     * @param columnNames 列名集合
     * @param insertValueContext 插入值上下文
     * @param params 当前调用的参数列表
     * @param rowNumber 当前游标行号
     * @return 结果
     * @throws InsertColumnsAndValuesMismatchedException 命中方法体中的异常分支
     */
    private ShardingCondition createShardingCondition(final String tableName, final Iterator<String> columnNames,
                                                      final InsertValueContext insertValueContext, final List<Object> params, final int rowNumber) {
        ShardingCondition result = new ShardingCondition();
        for (ExpressionSegment each : insertValueContext.getValueExpressions()) {
            if (!columnNames.hasNext()) {
                throw new InsertColumnsAndValuesMismatchedException(rowNumber);
            }
            Optional<String> shardingColumn = rule.findShardingColumn(columnNames.next(), tableName);
            if (!shardingColumn.isPresent()) {
                continue;
            }
            ExpressionSegment expression = unwrapIntegerCast(each, params);
            if (expression instanceof SimpleExpressionSegment) {
                List<Integer> parameterMarkerIndexes = expression instanceof ParameterMarkerExpressionSegment
                        ? Collections.singletonList(((ParameterMarkerExpressionSegment) expression).getParameterMarkerIndex())
                        : Collections.emptyList();
                Object shardingValue = getShardingValue((SimpleExpressionSegment) expression, params);
                result.getValues().add(new ListShardingConditionValue<>(shardingColumn.get(), tableName, Collections.singletonList(shardingValue),
                        parameterMarkerIndexes));
            } else if (expression instanceof CommonExpressionSegment) {
                generateShardingCondition((CommonExpressionSegment) expression, result, shardingColumn.get(), tableName);
            } else if (ExpressionConditionUtils.isNowExpression(expression)) {
                result.getValues().add(new ListShardingConditionValue<>(shardingColumn.get(), tableName, Collections.singletonList(timestampServiceRule.getTimestamp())));
            }
        }
        return result;
    }
    
    /**
     * 满足 {@code !(expressionSegment instanceof TypeCastExpression)}时返回 {@code expressionSegment}.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     * @return {@code ExpressionSegment} 类型的结果
     */
    @HighFrequencyInvocation
    private ExpressionSegment unwrapIntegerCast(final ExpressionSegment expressionSegment, final List<Object> params) {
        if (!(expressionSegment instanceof TypeCastExpression)) {
            return expressionSegment;
        }
        TypeCastExpression typeCastExpression = (TypeCastExpression) expressionSegment;
        String dataType = typeCastExpression.getDataType();
        if (!"int4".equalsIgnoreCase(dataType) && !"int".equalsIgnoreCase(dataType) && !"integer".equalsIgnoreCase(dataType)) {
            return expressionSegment;
        }
        ExpressionSegment result = typeCastExpression.getExpression();
        if (result instanceof LiteralExpressionSegment) {
            return ((LiteralExpressionSegment) result).getLiterals() instanceof Integer ? result : expressionSegment;
        }
        return result instanceof ParameterMarkerExpressionSegment && params.get(((ParameterMarkerExpressionSegment) result).getParameterMarkerIndex()) instanceof Integer ? result : expressionSegment;
    }
    
    /**
     * 生成一组分片条件.
     *
     * @param expressionSegment 表达式片段
     * @param condition 条件
     * @param shardingColumn 分片列
     * @param tableName 表名
     */
    private void generateShardingCondition(final CommonExpressionSegment expressionSegment, final ShardingCondition condition, final String shardingColumn, final String tableName) {
        try {
            Integer value = Integer.valueOf(expressionSegment.getText());
            condition.getValues().add(new ListShardingConditionValue<>(shardingColumn, tableName, Collections.singletonList(value)));
        } catch (final NumberFormatException ex) {
            condition.getValues().add(new ListShardingConditionValue<>(shardingColumn, tableName, Collections.singletonList(expressionSegment.getText())));
        }
    }
    
    /**
     * 取得传给策略的分片值.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     * @return 传给策略的分片值
     */
    private Object getShardingValue(final SimpleExpressionSegment expressionSegment, final List<Object> params) {
        return expressionSegment instanceof ParameterMarkerExpressionSegment
                ? params.get(((ParameterMarkerExpressionSegment) expressionSegment).getParameterMarkerIndex())
                : ((LiteralExpressionSegment) expressionSegment).getLiterals();
    }
    
    /**
     * 创建分片条件集合包含插入查询.构造过程使用 {@link WhereClauseShardingConditionEngine}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param params 当前调用的参数列表
     * @return 结果集合，元素类型为 {@code ShardingCondition}
     */
    private List<ShardingCondition> createShardingConditionsWithInsertSelect(final InsertStatementContext sqlStatementContext, final List<Object> params) {
        SelectStatementContext selectStatementContext = sqlStatementContext.getInsertSelectContext().getSelectStatementContext();
        return new LinkedList<>(new WhereClauseShardingConditionEngine(database, rule, timestampServiceRule).createShardingConditions(selectStatementContext, params));
    }
    
    /**
     * 处理 {@code appendGeneratedKeyConditions} 时使用 {@link AlgorithmSQLContext}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     */
    private void appendGeneratedKeyConditions(final InsertStatementContext sqlStatementContext, final List<ShardingCondition> shardingConditions) {
        Optional<GeneratedKeyContext> generatedKey = sqlStatementContext.getGeneratedKeyContext();
        String tableName = sqlStatementContext.getSqlStatement().getTable().map(optional -> optional.getTableName().getIdentifier().getValue()).orElse("");
        if (generatedKey.isPresent() && generatedKey.get().isGenerated() && rule.findShardingTable(tableName).isPresent()) {
            String schemaName = sqlStatementContext.getTablesContext().getSchemaName()
                    .orElseGet(database::getDefaultSchemaName);
            AlgorithmSQLContext algorithmSQLContext = new AlgorithmSQLContext(database.getName(), schemaName, tableName, generatedKey.get().getColumnName());
            generatedKey.get().getGeneratedValues().addAll(rule.generateKeys(algorithmSQLContext, sqlStatementContext.getValueListCount()));
            generatedKey.get().setSupportAutoIncrement(rule.isSupportAutoIncrement(tableName));
            if (rule.findShardingColumn(generatedKey.get().getColumnName(), tableName).isPresent()) {
                appendGeneratedKeyCondition(generatedKey.get(), tableName, shardingConditions);
            }
        }
    }
    
    /**
     * 处理 {@code appendGeneratedKeyCondition} 时使用 {@link ListShardingConditionValue}.
     *
     * @param generatedKey 生成的键
     * @param tableName 表名
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     */
    private void appendGeneratedKeyCondition(final GeneratedKeyContext generatedKey, final String tableName, final List<ShardingCondition> shardingConditions) {
        Iterator<Comparable<?>> generatedValuesIterator = generatedKey.getGeneratedValues().iterator();
        for (ShardingCondition each : shardingConditions) {
            each.getValues().add(new ListShardingConditionValue<>(generatedKey.getColumnName(), tableName, Collections.<Comparable<?>>singletonList(generatedValuesIterator.next())));
        }
    }
}

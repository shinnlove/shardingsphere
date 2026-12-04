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

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.google.common.collect.Range;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.available.WhereContextAvailable;
import org.apache.shardingsphere.infra.binder.context.extractor.SQLStatementContextExtractor;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.SchemaNotFoundException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.TableNotFoundException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.HashColumn;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.sharding.exception.data.ShardingValueDataTypeException;
import org.apache.shardingsphere.sharding.route.engine.condition.AlwaysFalseShardingCondition;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingCondition;
import org.apache.shardingsphere.sharding.route.engine.condition.generator.ConditionValueGeneratorFactory;
import org.apache.shardingsphere.sharding.route.engine.condition.value.AlwaysFalseShardingConditionValue;
import org.apache.shardingsphere.sharding.route.engine.condition.value.ListShardingConditionValue;
import org.apache.shardingsphere.sharding.route.engine.condition.value.RangeShardingConditionValue;
import org.apache.shardingsphere.sharding.route.engine.condition.value.ShardingConditionValue;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sharding.util.ShardingValueTypeConvertUtils;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.ColumnExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.ExpressionExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.AndPredicate;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.util.SafeNumberOperationUtils;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;
import org.apache.shardingsphere.timeservice.core.rule.TimestampServiceRule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;

/**
 * 从谓词中识别分片列及其值，结合同一列的列表或范围约束。路由器需要的是可筛选目标节点的条件，原谓词仍交给数据库执行。
 * Sharding condition engine for where clause.
 */
@RequiredArgsConstructor
public final class WhereClauseShardingConditionEngine {
    
    /** 数据库.  */
    private final ShardingSphereDatabase database;
    
    /** 当前规则.  */
    private final ShardingRule rule;
    
    private final TimestampServiceRule timestampServiceRule;
    
    /**
     * 满足 {@code !(sqlStatementContext instanceof WhereContextAvailable)}时返回 {@code Collections.emptyList()}。
     * Create sharding conditions.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (SQL statement context)
     * @param params 当前调用的参数列表 (SQL parameters)
     * @return sharding conditions
     */
    public List<ShardingCondition> createShardingConditions(final SQLStatementContext sqlStatementContext, final List<Object> params) {
        if (!(sqlStatementContext instanceof WhereContextAvailable)) {
            return Collections.emptyList();
        }
        List<ShardingCondition> result = new ArrayList<>();
        for (WhereSegment each : SQLStatementContextExtractor.getAllWhereSegments(sqlStatementContext)) {
            result.addAll(createShardingConditions(each.getExpr(), params));
        }
        return result;
    }
    
    /**
     * 创建从 SQL 和参数提取的分片条件.
     *
     * @param expression 表达式
     * @param params 当前调用的参数列表
     * @return 结果
     */
    private Collection<ShardingCondition> createShardingConditions(final ExpressionSegment expression, final List<Object> params) {
        Collection<AndPredicate> andPredicates = ExpressionExtractor.extractAndPredicates(expression);
        Collection<ShardingCondition> result = new LinkedList<>();
        for (AndPredicate each : andPredicates) {
            Map<HashColumn, Collection<ShardingConditionValue>> shardingConditionValues = createShardingConditionValueMap(each.getPredicates(), params);
            if (shardingConditionValues.isEmpty()) {
                return Collections.emptyList();
            }
            ShardingCondition shardingCondition = createShardingCondition(shardingConditionValues);
            // TODO remove startIndex when federation has perfect support for subquery
            shardingCondition.setStartIndex(expression.getStartIndex());
            result.add(shardingCondition);
        }
        return result;
    }
    
    /**
     * 从 WHERE 表达式取得分片条件值，按列归集。读取原始库表元数据时会校验模式和表是否存在.
     *
     * @param predicates predicates
     * @param params 当前调用的参数列表
     * @return 结果
     */
    private Map<HashColumn, Collection<ShardingConditionValue>> createShardingConditionValueMap(final Collection<ExpressionSegment> predicates, final List<Object> params) {
        Map<HashColumn, Collection<ShardingConditionValue>> result = new HashMap<>(predicates.size(), 1F);
        for (ExpressionSegment each : predicates) {
            for (ColumnSegment columnSegment : ColumnExtractor.extract(each)) {
                IdentifierValue originalTable = columnSegment.getColumnBoundInfo().getOriginalTable();
                String tableName = originalTable.getValue();
                Optional<String> shardingColumn = rule.findShardingColumn(columnSegment.getColumnBoundInfo().getOriginalColumn().getValue(), tableName);
                if (!shardingColumn.isPresent()) {
                    continue;
                }
                IdentifierValue originalSchema = columnSegment.getColumnBoundInfo().getOriginalSchema();
                ShardingSpherePreconditions.checkState(database.containsSchema(originalSchema), () -> new SchemaNotFoundException(originalSchema.getValue()));
                ShardingSphereSchema schema = database.getSchema(originalSchema);
                ShardingSpherePreconditions.checkState(schema.containsTable(originalTable), () -> new TableNotFoundException(tableName));
                HashColumn column = new HashColumn(shardingColumn.get(), tableName, schema.getTable(originalTable).getColumn(shardingColumn.get()).isCaseSensitive());
                Optional<ShardingConditionValue> shardingConditionValue = ConditionValueGeneratorFactory.generate(each, column, params, timestampServiceRule);
                if (!shardingConditionValue.isPresent()) {
                    continue;
                }
                result.computeIfAbsent(column, unused -> new LinkedList<>()).add(shardingConditionValue.get());
            }
        }
        return result;
    }
    
    /**
     * 创建一组分片条件.
     *
     * @param shardingConditionValues 一组分片条件值集合
     * @return 结果
     * @throws ShardingValueDataTypeException 命中方法体中的异常分支
     */
    private ShardingCondition createShardingCondition(final Map<HashColumn, Collection<ShardingConditionValue>> shardingConditionValues) {
        ShardingCondition result = new ShardingCondition();
        for (Entry<HashColumn, Collection<ShardingConditionValue>> entry : shardingConditionValues.entrySet()) {
            try {
                ShardingConditionValue shardingConditionValue = mergeShardingConditionValues(entry.getKey(), entry.getValue());
                if (shardingConditionValue instanceof AlwaysFalseShardingConditionValue) {
                    return new AlwaysFalseShardingCondition();
                }
                result.getValues().add(shardingConditionValue);
            } catch (final ClassCastException ignored) {
                throw new ShardingValueDataTypeException(entry.getKey());
            }
        }
        return result;
    }
    
    /**
     * 合并同一分片列上的约束，按列表与范围的组合求可用值.矛盾约束会影响上层对空结果条件的识别.
     *
     * @param column 列
     * @param shardingConditionValues 一组分片条件值集合
     * @return {@code ShardingConditionValue} 类型的结果
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private ShardingConditionValue mergeShardingConditionValues(final HashColumn column, final Collection<ShardingConditionValue> shardingConditionValues) {
        Collection<Comparable<?>> listValue = null;
        Range<Comparable<?>> rangeValue = null;
        Set<Integer> parameterMarkerIndexes = new HashSet<>();
        for (ShardingConditionValue each : shardingConditionValues) {
            parameterMarkerIndexes.addAll(each.getParameterMarkerIndexes());
            if (each instanceof ListShardingConditionValue) {
                listValue = mergeListShardingValues(column, ((ListShardingConditionValue) each).getValues(), listValue);
                if (listValue.isEmpty()) {
                    return new AlwaysFalseShardingConditionValue();
                }
            } else if (each instanceof RangeShardingConditionValue) {
                try {
                    rangeValue = mergeRangeShardingValues(((RangeShardingConditionValue) each).getValueRange(), rangeValue);
                } catch (final IllegalArgumentException ex) {
                    return new AlwaysFalseShardingConditionValue();
                }
            }
        }
        if (null == listValue) {
            return new RangeShardingConditionValue<>(column.getName(), column.getTableName(), rangeValue, new ArrayList<>(parameterMarkerIndexes));
        }
        if (null == rangeValue) {
            return new ListShardingConditionValue<>(column.getName(), column.getTableName(), listValue, new ArrayList<>(parameterMarkerIndexes));
        }
        listValue = mergeListAndRangeShardingValues(listValue, rangeValue);
        return listValue.isEmpty() ? new AlwaysFalseShardingConditionValue()
                : new ListShardingConditionValue<>(column.getName(), column.getTableName(), listValue, new ArrayList<>(parameterMarkerIndexes));
    }
    
    /**
     * {@code value2}为空时返回 {@code value1}.
     *
     * @param column 列
     * @param value1 value 1
     * @param value2 value 2
     * @return 结果集合，元素类型为 {@code Comparable<?>}
     */
    @HighFrequencyInvocation
    private Collection<Comparable<?>> mergeListShardingValues(final HashColumn column, final Collection<Comparable<?>> value1, final Collection<Comparable<?>> value2) {
        if (null == value2) {
            return value1;
        }
        if (areAllNumbers(value1) && areAllNumbers(value2)) {
            if (isSameType(value1, value2)) {
                value1.retainAll(value2);
                return value1;
            }
            Set<Comparable<?>> normalizedValue2 = new HashSet<>(value2.size(), 1F);
            for (Comparable<?> each : value2) {
                normalizedValue2.add(normalizeNumber(each));
            }
            value1.removeIf(each -> !normalizedValue2.contains(normalizeNumber(each)));
            return value1;
        }
        Collection<Comparable<?>> convertedValue2 = value2;
        if (!value1.isEmpty() && !value2.isEmpty() && isDifferentType(value1, value2)) {
            convertedValue2 = ShardingValueTypeConvertUtils.convertCollectionType(value2, value1.iterator().next().getClass());
        }
        if (column.isCaseSensitive()) {
            value1.retainAll(convertedValue2);
            return value1;
        }
        Collection<Comparable<?>> caseInSensitiveValue1 = new CaseInsensitiveSet<>(value1);
        Collection<Comparable<?>> caseInSensitiveValue2 = new CaseInsensitiveSet<>(convertedValue2);
        caseInSensitiveValue1.retainAll(caseInSensitiveValue2);
        return caseInSensitiveValue1;
    }
    
    private boolean areAllNumbers(final Collection<Comparable<?>> values) {
        for (Comparable<?> each : values) {
            if (!(each instanceof Number)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 满足 {@code value1.isEmpty() || value2.isEmpty()}时返回 {@code true}.
     *
     * @param value1 value 1
     * @param value2 value 2
     * @return 条件满足时返回 true
     */
    private boolean isSameType(final Collection<Comparable<?>> value1, final Collection<Comparable<?>> value2) {
        if (value1.isEmpty() || value2.isEmpty()) {
            return true;
        }
        Class<?> valueType = value1.iterator().next().getClass();
        for (Comparable<?> each : value1) {
            if (valueType != each.getClass()) {
                return false;
            }
        }
        for (Comparable<?> each : value2) {
            if (valueType != each.getClass()) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 为 {@link #mergeListShardingValues} 计算所需结果，返回路径使用 {@code result.stripTrailingZeros()}.
     *
     * @param value 值
     * @return {@code Comparable<?>} 类型的结果
     */
    private Comparable<?> normalizeNumber(final Comparable<?> value) {
        Number number = (Number) value;
        if (!isFiniteNumber(number)) {
            return number.doubleValue();
        }
        BigDecimal result = ShardingValueTypeConvertUtils.convertToTargetType(value, BigDecimal.class);
        return result.stripTrailingZeros();
    }
    
    private boolean isFiniteNumber(final Number value) {
        return (!(value instanceof Double) || Double.isFinite(value.doubleValue())) && (!(value instanceof Float) || Float.isFinite(value.floatValue()));
    }
    
    /**
     * 最终按 {@code value1.iterator().next().getClass() != value2.iterator().next().getClass()} 判断.
     *
     * @param value1 value 1
     * @param value2 value 2
     * @return 条件满足时返回 true
     */
    private boolean isDifferentType(final Collection<Comparable<?>> value1, final Collection<Comparable<?>> value2) {
        return value1.iterator().next().getClass() != value2.iterator().next().getClass();
    }
    
    /**
     * 合并范围分片值集合.
     *
     * @param value1 value 1
     * @param value2 value 2
     * @return {@code Range<Comparable<?>>} 类型的结果
     */
    private Range<Comparable<?>> mergeRangeShardingValues(final Range<Comparable<?>> value1, final Range<Comparable<?>> value2) {
        return null == value2 ? value1 : SafeNumberOperationUtils.safeIntersection(value1, value2);
    }
    
    /**
     * 合并列表和范围分片值集合.
     *
     * @param listValue 列表值
     * @param rangeValue 范围值
     * @return 结果
     */
    private Collection<Comparable<?>> mergeListAndRangeShardingValues(final Collection<Comparable<?>> listValue, final Range<Comparable<?>> rangeValue) {
        Collection<Comparable<?>> result = new LinkedList<>();
        for (Comparable<?> each : listValue) {
            if (SafeNumberOperationUtils.safeContains(rangeValue, each)) {
                result.add(each);
            }
        }
        return result;
    }
}

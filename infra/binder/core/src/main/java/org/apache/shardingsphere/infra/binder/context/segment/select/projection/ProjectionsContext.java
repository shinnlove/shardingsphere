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

package org.apache.shardingsphere.infra.binder.context.segment.select.projection;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.Getter;
import lombok.ToString;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.AggregationDistinctProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.AggregationProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ColumnProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.DerivedProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ShorthandProjection;
import org.apache.shardingsphere.sql.parser.statement.core.util.SQLUtils;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.infra.binder.context.segment.select.projection.engine.ProjectionsContextEngine#createProjectionsContext} 创建，用于在该次处理过程中传递上下文。
 * Projections context.
 */
@Getter
@ToString
public final class ProjectionsContext {
    
    private static final String LAST_INSERT_ID_FUNCTION_EXPRESSION = "LAST_INSERT_ID()";
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final boolean distinctRow;
    
    private final Collection<Projection> projections;
    
    private final Collection<AggregationDistinctProjection> aggregationDistinctProjections;
    
    private final List<Projection> expandProjections;
    
    private final boolean containsLastInsertIdProjection;
    
    private final Map<String, Integer> columnLabelAndIndexMap;
    
    /**
     * 由 {@code createAggregationDistinctProjections()} 初始化 {@code aggregationDistinctProjections}.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param distinctRow distinct row
     * @param projections projections
     */
    public ProjectionsContext(final int startIndex, final int stopIndex, final boolean distinctRow, final Collection<Projection> projections) {
        this.startIndex = startIndex;
        this.stopIndex = stopIndex;
        this.distinctRow = distinctRow;
        this.projections = projections;
        aggregationDistinctProjections = createAggregationDistinctProjections();
        expandProjections = createExpandProjections();
        containsLastInsertIdProjection = isContainsLastInsertIdProjection(projections);
        columnLabelAndIndexMap = createColumnLabelAndIndexMap(expandProjections);
    }
    
    private Collection<AggregationDistinctProjection> createAggregationDistinctProjections() {
        Collection<AggregationDistinctProjection> result = new LinkedList<>();
        for (Projection each : projections) {
            if (each instanceof AggregationDistinctProjection) {
                result.add((AggregationDistinctProjection) each);
            }
        }
        return result;
    }
    
    private List<Projection> createExpandProjections() {
        List<Projection> result = new ArrayList<>();
        for (Projection each : projections) {
            if (each instanceof ShorthandProjection) {
                result.addAll(((ShorthandProjection) each).getActualColumns());
            } else if (!(each instanceof DerivedProjection)) {
                result.add(each);
            }
        }
        return result;
    }
    
    /**
     * Judge whether projections contain an unexpanded shorthand projection.
     *
     * <p>A shorthand projection is unexpanded when SQL binding was skipped (e.g. data-source hint)
     * and its {@code actualColumns} remain empty.</p>
     *
     * @return contains unexpanded shorthand projection or not
     */
    public boolean containsUnexpandedShorthandProjection() {
        for (Projection each : projections) {
            if (each instanceof ShorthandProjection && ((ShorthandProjection) each).getActualColumns().isEmpty()) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 满足 {@code 1 != projections.size()}时返回 {@code false}。
     * Judge is unqualified shorthand projection or not.
     *
     * @return is unqualified shorthand projection or not
     */
    public boolean isUnqualifiedShorthandProjection() {
        if (1 != projections.size()) {
            return false;
        }
        Projection projection = projections.iterator().next();
        return projection instanceof ShorthandProjection && !((ShorthandProjection) projection).getOwner().isPresent();
    }
    
    /**
     * 查找别名。
     * Find alias.
     *
     * @param projectionName 投影名称 (projection name)
     * @return projection alias
     */
    public Optional<String> findAlias(final String projectionName) {
        for (Projection each : projections) {
            if (each instanceof ShorthandProjection) {
                Optional<Projection> projection =
                        ((ShorthandProjection) each).getActualColumns().stream().filter(optional -> projectionName.equalsIgnoreCase(getOriginalColumnName(optional))).findFirst();
                if (projection.isPresent()) {
                    return projection.map(Projection::getExpression);
                }
            }
            if (projectionName.equalsIgnoreCase(SQLUtils.getExactlyValue(each.getExpression()))) {
                return each.getAlias().map(IdentifierValue::getValue);
            }
        }
        return Optional.empty();
    }
    
    /**
     * 取得原始列名.
     *
     * @param projection 投影
     * @return 原始列名
     */
    private String getOriginalColumnName(final Projection projection) {
        return projection instanceof ColumnProjection ? ((ColumnProjection) projection).getOriginalColumn().getValue() : projection.getExpression();
    }
    
    /**
     * 查找投影索引。
     * Find projection index.
     *
     * @param projectionName 投影名称 (projection name)
     * @return projection index
     */
    public Optional<Integer> findProjectionIndex(final String projectionName) {
        int result = 1;
        for (Projection each : projections) {
            if (projectionName.equalsIgnoreCase(SQLUtils.getExactlyValue(each.getExpression()))) {
                return Optional.of(result);
            }
            result++;
        }
        return Optional.empty();
    }
    
    /**
     * Get aggregation projections.
     *
     * @return aggregation projections
     */
    public List<AggregationProjection> getAggregationProjections() {
        List<AggregationProjection> result = new LinkedList<>();
        for (Projection each : projections) {
            if (each instanceof AggregationProjection) {
                AggregationProjection aggregationProjection = (AggregationProjection) each;
                result.add(aggregationProjection);
                result.addAll(aggregationProjection.getDerivedAggregationProjections());
            }
        }
        return result;
    }
    
    private boolean isContainsLastInsertIdProjection(final Collection<Projection> projections) {
        for (Projection each : projections) {
            if (LAST_INSERT_ID_FUNCTION_EXPRESSION.equalsIgnoreCase(SQLUtils.getExactlyExpression(each.getExpression()))) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 创建结果列标签与下标的映射.
     *
     * @param expandProjections expand projections
     * @return 结果
     */
    private Map<String, Integer> createColumnLabelAndIndexMap(final List<Projection> expandProjections) {
        Map<String, Integer> result = new CaseInsensitiveMap<>(expandProjections.size(), 1F);
        for (int columnIndex = expandProjections.size(); columnIndex > 0; columnIndex--) {
            Projection projection = expandProjections.get(columnIndex - 1);
            boolean isInternalDerivedLabel = projection instanceof AggregationDistinctProjection && DerivedColumn.isDerivedColumnName(projection.getColumnLabel());
            result.put(isInternalDerivedLabel ? projection.getExpression() : projection.getColumnLabel(), columnIndex);
        }
        return result;
    }
    
    /**
     * 满足 {@code expandProjections.size() < columnIndex}时返回 {@code Optional.empty()}。
     * Find column projection.
     *
     * @param columnIndex 列下标 (column index)
     * @return found column projection
     */
    public Optional<ColumnProjection> findColumnProjection(final int columnIndex) {
        if (expandProjections.size() < columnIndex) {
            return Optional.empty();
        }
        Projection projection = expandProjections.get(columnIndex - 1);
        return projection instanceof ColumnProjection ? Optional.of((ColumnProjection) projection) : Optional.empty();
    }
}

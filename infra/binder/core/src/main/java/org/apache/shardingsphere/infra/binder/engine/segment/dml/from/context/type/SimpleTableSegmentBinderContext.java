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

package org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.type;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TableSourceType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ShorthandProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.infra.binder.engine.segment.dml.expression.type.ColumnSegmentBinder#getTableSegmentBinderContexts} 创建，用于在该次处理过程中传递上下文。
 * Simple table segment binder context.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class SimpleTableSegmentBinderContext implements TableSegmentBinderContext {
    
    @Getter(AccessLevel.NONE)
    private final Map<String, ProjectionSegment> columnLabelProjectionSegments;
    
    @Getter(AccessLevel.NONE)
    private final Collection<ProjectionSegment> orderedProjectionSegments = new ArrayList<>();
    
    private final TableSourceType tableSourceType;
    
    private IdentifierValue originalTableName;
    
    private OwnerSegment originalOwner;
    
    private boolean fromWithSegment;
    
    private boolean containsDBLink;
    
    private boolean skipColumnBind;
    
    /**
     * 初始化 {@code columnLabelProjectionSegments}，由 {@code CaseInsensitiveMap<>} 承担该对象内的相应职责.
     *
     * @param projectionSegments 投影片段集合
     * @param tableSourceType 表来源类型
     */
    public SimpleTableSegmentBinderContext(final Collection<ProjectionSegment> projectionSegments, final TableSourceType tableSourceType) {
        columnLabelProjectionSegments = new CaseInsensitiveMap<>(projectionSegments.size(), 1F);
        projectionSegments.forEach(each -> putColumnLabelProjectionSegments(each, columnLabelProjectionSegments));
        this.tableSourceType = tableSourceType;
    }
    
    public SimpleTableSegmentBinderContext(final Collection<ProjectionSegment> projectionSegments, final TableSourceType tableSourceType, final IdentifierValue originalTableName) {
        this(projectionSegments, tableSourceType);
        this.originalTableName = originalTableName;
    }
    
    private void putColumnLabelProjectionSegments(final ProjectionSegment projectionSegment, final Map<String, ProjectionSegment> columnLabelProjectionSegments) {
        if (projectionSegment instanceof ShorthandProjectionSegment) {
            orderedProjectionSegments.addAll(((ShorthandProjectionSegment) projectionSegment).getActualProjectionSegments());
            ((ShorthandProjectionSegment) projectionSegment).getActualProjectionSegments().forEach(each -> columnLabelProjectionSegments.put(each.getColumnLabel(), each));
        } else {
            orderedProjectionSegments.add(projectionSegment);
            columnLabelProjectionSegments.put(projectionSegment.getColumnLabel(), projectionSegment);
        }
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @see TableSegmentBinderContext#findProjectionSegmentByColumnLabel
     */
    @Override
    public Optional<ProjectionSegment> findProjectionSegmentByColumnLabel(final String columnLabel) {
        return Optional.ofNullable(columnLabelProjectionSegments.get(columnLabel));
    }
    
    /**
     * 取得投影片段集合.
     *
     * @see TableSegmentBinderContext#getProjectionSegments
     */
    @Override
    public Collection<ProjectionSegment> getProjectionSegments() {
        return orderedProjectionSegments.isEmpty() ? columnLabelProjectionSegments.values() : orderedProjectionSegments;
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果.
     *
     * @see TableSegmentBinderContext#getOriginalTableName
     */
    @Override
    public Optional<IdentifierValue> getOriginalTableName() {
        return Optional.ofNullable(originalTableName);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果.
     *
     * @see TableSegmentBinderContext#getOriginalOwner
     */
    @Override
    public Optional<OwnerSegment> getOriginalOwner() {
        return Optional.ofNullable(originalOwner);
    }
}

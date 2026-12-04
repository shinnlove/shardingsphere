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
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TableSourceType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.infra.binder.engine.segment.dml.from.TableSegmentBinder#bind} 创建，用于在该次处理过程中传递上下文。
 * Function table segment binder context.
 */
public final class FunctionTableSegmentBinderContext implements TableSegmentBinderContext {
    
    private final Map<String, ProjectionSegment> columnLabelProjectionSegments;
    
    private final OwnerSegment originalOwner;
    
    /**
     * 由 {@code Collections.emptyMap()} 初始化 {@code columnLabelProjectionSegments}.
     */
    public FunctionTableSegmentBinderContext() {
        columnLabelProjectionSegments = Collections.emptyMap();
        originalOwner = null;
    }
    
    /**
     * 初始化 {@code columnLabelProjectionSegments}，由 {@code CaseInsensitiveMap<>} 承担该对象内的相应职责。
     * Create a function source context with its declared alias; a null owner represents an unaliased source.
     *
     * @param projectionSegments 投影片段集合 (declared function output columns)
     * @param owner 限定该名称的对象 (declared source alias, or null when absent)
     */
    public FunctionTableSegmentBinderContext(final Collection<ProjectionSegment> projectionSegments, final OwnerSegment owner) {
        columnLabelProjectionSegments = new CaseInsensitiveMap<>(projectionSegments.size(), 1F);
        projectionSegments.forEach(each -> columnLabelProjectionSegments.put(each.getColumnLabel(), each));
        originalOwner = owner;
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
     * 取 {@code columnLabelProjectionSegments.values} 的返回值作为本次调用结果.
     *
     * @see TableSegmentBinderContext#getProjectionSegments
     */
    @Override
    public Collection<ProjectionSegment> getProjectionSegments() {
        return columnLabelProjectionSegments.values();
    }
    
    /**
     * 取得表来源类型.
     *
     * @see TableSegmentBinderContext#getTableSourceType
     */
    @Override
    public TableSourceType getTableSourceType() {
        return TableSourceType.TEMPORARY_TABLE;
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

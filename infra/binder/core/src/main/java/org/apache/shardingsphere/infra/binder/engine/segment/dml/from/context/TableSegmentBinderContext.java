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

package org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context;

import org.apache.shardingsphere.sql.parser.statement.core.enums.TableSourceType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Optional;

/**
 * 定义 SQL 绑定中的扩展契约。可从实现 {@link org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.type.SimpleTableSegmentBinderContext} 进入具体处理。
 * Table segment binder context.
 */
public interface TableSegmentBinderContext {
    
    /**
     * Find projection segment by column label.
     *
     * @param columnLabel column label
     * @return projection segment
     */
    Optional<ProjectionSegment> findProjectionSegmentByColumnLabel(String columnLabel);
    
    /**
     * 取得投影片段集合。
     * Get projection segments.
     *
     * @return projection segments
     */
    Collection<ProjectionSegment> getProjectionSegments();
    
    /**
     * 取得表来源类型。
     * Get table source type.
     *
     * @return table source type
     */
    TableSourceType getTableSourceType();
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果。
     * Get original table name.
     *
     * @return original table name
     */
    default Optional<IdentifierValue> getOriginalTableName() {
        return Optional.empty();
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果。
     * Get original owner.
     *
     * @return original owner segment
     */
    default Optional<OwnerSegment> getOriginalOwner() {
        return Optional.empty();
    }
}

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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml;

import lombok.Builder;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.ErrorLoggingSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.ReturningSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.OrderBySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.limit.LimitSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OutputSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.WithSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.WithSQLStatementAttribute;

import java.util.Optional;

/**
 * 表示 {@code DELETE} 的语句模型。解析结果中的{@code table}、{@code where}、{@code orderBy} 由这个节点保存。
 * Delete statement.
 */
@Getter
public final class DeleteStatement extends DMLStatement {
    
    private final TableSegment table;
    
    private final WhereSegment where;
    
    private final OrderBySegment orderBy;
    
    private final LimitSegment limit;
    
    private final WithSegment with;
    
    private final ReturningSegment returning;
    
    private final ErrorLoggingSegment errorLogging;
    
    private final OutputSegment output;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 初始化 {@code attributes}，由 {@code SQLStatementAttributes} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param where where
     * @param orderBy 顺序依据
     * @param limit 数量上限
     * @param with 包含
     * @param returning returning
     * @param errorLogging error logging
     * @param output 输出对象
     */
    @Builder
    private DeleteStatement(final DatabaseType databaseType, final TableSegment table, final WhereSegment where,
                            final OrderBySegment orderBy, final LimitSegment limit, final WithSegment with, final ReturningSegment returning,
                            final ErrorLoggingSegment errorLogging, final OutputSegment output) {
        super(databaseType);
        this.table = table;
        this.where = where;
        this.orderBy = orderBy;
        this.limit = limit;
        this.with = with;
        this.returning = returning;
        this.errorLogging = errorLogging;
        this.output = output;
        attributes = new SQLStatementAttributes(new WithSQLStatementAttribute(with));
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get where.
     *
     * @return where
     */
    public Optional<WhereSegment> getWhere() {
        return Optional.ofNullable(where);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get order by.
     *
     * @return order by
     */
    public Optional<OrderBySegment> getOrderBy() {
        return Optional.ofNullable(orderBy);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get limit.
     *
     * @return limit
     */
    public Optional<LimitSegment> getLimit() {
        return Optional.ofNullable(limit);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get with.
     *
     * @return with
     */
    public Optional<WithSegment> getWith() {
        return Optional.ofNullable(with);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get returning.
     *
     * @return returning
     */
    public Optional<ReturningSegment> getReturning() {
        return Optional.ofNullable(returning);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get error logging segment.
     *
     * @return error logging segment
     */
    public Optional<ErrorLoggingSegment> getErrorLogging() {
        return Optional.ofNullable(errorLogging);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get output.
     *
     * @return output
     */
    public Optional<OutputSegment> getOutput() {
        return Optional.ofNullable(output);
    }
}

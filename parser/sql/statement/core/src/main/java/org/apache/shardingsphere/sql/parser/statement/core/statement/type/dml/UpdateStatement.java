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
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.assignment.SetAssignmentSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.hint.OptionHintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.hint.WithTableHintSegment;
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
 * 表示 {@code UPDATE} 的语句模型。解析结果中的{@code table}、{@code setAssignment}、{@code where} 由这个节点保存。
 * Update statement.
 */
@Getter
public final class UpdateStatement extends DMLStatement {
    
    private final TableSegment table;
    
    private final SetAssignmentSegment setAssignment;
    
    private final WhereSegment where;
    
    private final OrderBySegment orderBy;
    
    private final LimitSegment limit;
    
    private final TableSegment from;
    
    private final WhereSegment deleteWhere;
    
    private final WithSegment with;
    
    private final ReturningSegment returning;
    
    private final ErrorLoggingSegment errorLogging;
    
    private final WithTableHintSegment withTableHint;
    
    private final OptionHintSegment optionHint;
    
    private final OutputSegment output;
    
    private final boolean targetTableIsFromAlias;
    
    private final boolean ignore;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 初始化 {@code attributes}，由 {@code SQLStatementAttributes} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param setAssignment set assignment
     * @param where where
     * @param orderBy 顺序依据
     * @param limit 数量上限
     * @param from 来源于
     * @param deleteWhere delete where
     * @param with 包含
     * @param returning returning
     * @param errorLogging error logging
     * @param withTableHint 包含表Hint
     * @param optionHint 选项Hint
     * @param output 输出对象
     * @param targetTableIsFromAlias target table is from alias
     * @param ignore ignore
     */
    @Builder
    private UpdateStatement(final DatabaseType databaseType, final TableSegment table, final SetAssignmentSegment setAssignment, final WhereSegment where,
                            final OrderBySegment orderBy, final LimitSegment limit, final TableSegment from, final WhereSegment deleteWhere, final WithSegment with,
                            final ReturningSegment returning, final ErrorLoggingSegment errorLogging, final WithTableHintSegment withTableHint, final OptionHintSegment optionHint,
                            final OutputSegment output, final boolean targetTableIsFromAlias, final boolean ignore) {
        super(databaseType);
        this.table = table;
        this.setAssignment = setAssignment;
        this.where = where;
        this.orderBy = orderBy;
        this.limit = limit;
        this.from = from;
        this.deleteWhere = deleteWhere;
        this.with = with;
        this.returning = returning;
        this.errorLogging = errorLogging;
        this.withTableHint = withTableHint;
        this.optionHint = optionHint;
        this.output = output;
        this.targetTableIsFromAlias = targetTableIsFromAlias;
        this.ignore = ignore;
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
     * Get assignment.
     *
     * @return assignment
     */
    public Optional<SetAssignmentSegment> getAssignment() {
        return Optional.ofNullable(setAssignment);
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
     * Get option hint.
     *
     * @return option hint
     */
    public Optional<OptionHintSegment> getOptionHint() {
        return Optional.ofNullable(optionHint);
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
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get from.
     *
     * @return from
     */
    public Optional<TableSegment> getFrom() {
        return Optional.ofNullable(from);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get delete where.
     *
     * @return delete where
     */
    public Optional<WhereSegment> getDeleteWhere() {
        return Optional.ofNullable(deleteWhere);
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
     * @return returning segment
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
     * Get with table hint.
     *
     * @return with table hint.
     */
    public Optional<WithTableHintSegment> getWithTableHint() {
        return Optional.ofNullable(withTableHint);
    }
}

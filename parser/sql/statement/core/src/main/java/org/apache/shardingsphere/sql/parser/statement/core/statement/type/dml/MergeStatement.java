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
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.ErrorLoggingSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.ReturningSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionWithParamsSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.hint.OptionHintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.hint.WithTableHintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.merge.MergeWhenAndThenSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OutputSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.WithSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.WithSQLStatementAttribute;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 解析器通过 {@code MergeStatement} 表示该类语句。解析结果中的{@code target}、{@code source}、{@code expression} 由这个节点保存。
 * Merge statement.
 */
@Getter
public final class MergeStatement extends DMLStatement {
    
    private final TableSegment target;
    
    private final TableSegment source;
    
    private final ExpressionWithParamsSegment expression;
    
    private final UpdateStatement update;
    
    private final InsertStatement insert;
    
    private final ErrorLoggingSegment errorLogging;
    
    private final WithSegment with;
    
    private final WithTableHintSegment withTableHint;
    
    private final Collection<IndexSegment> indexes;
    
    private final OutputSegment output;
    
    private final OptionHintSegment optionHint;
    
    private final ReturningSegment returning;
    
    private final Collection<MergeWhenAndThenSegment> whenAndThens;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 初始化 {@code attributes}，由 {@code SQLStatementAttributes} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param target 目标
     * @param source 来源
     * @param expression 表达式
     * @param update 更新
     * @param insert 插入
     * @param errorLogging error logging
     * @param with 包含
     * @param withTableHint 包含表Hint
     * @param indexes 索引集合
     * @param output 输出对象
     * @param optionHint 选项Hint
     * @param returning returning
     * @param whenAndThens when and thens
     */
    @Builder
    private MergeStatement(final DatabaseType databaseType, final TableSegment target, final TableSegment source, final ExpressionWithParamsSegment expression,
                           final UpdateStatement update, final InsertStatement insert, final ErrorLoggingSegment errorLogging, final WithSegment with, final WithTableHintSegment withTableHint,
                           final Collection<IndexSegment> indexes, final OutputSegment output, final OptionHintSegment optionHint, final ReturningSegment returning,
                           final Collection<MergeWhenAndThenSegment> whenAndThens) {
        super(databaseType);
        this.target = target;
        this.source = source;
        this.expression = expression;
        this.update = update;
        this.insert = insert;
        this.errorLogging = errorLogging;
        this.with = with;
        this.withTableHint = withTableHint;
        this.indexes = null == indexes ? new LinkedList<>() : indexes;
        this.output = output;
        this.optionHint = optionHint;
        this.returning = returning;
        this.whenAndThens = null == whenAndThens ? new LinkedList<>() : whenAndThens;
        attributes = new SQLStatementAttributes(new WithSQLStatementAttribute(with));
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get update statement.
     *
     * @return update statement
     */
    public Optional<UpdateStatement> getUpdate() {
        return Optional.ofNullable(update);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get insert statement.
     *
     * @return insert statement
     */
    public Optional<InsertStatement> getInsert() {
        return Optional.ofNullable(insert);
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
     * Get with.
     *
     * @return with
     */
    public Optional<WithSegment> getWith() {
        return Optional.ofNullable(with);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get with table hint.
     *
     * @return with table hint
     */
    public Optional<WithTableHintSegment> getWithTableHint() {
        return Optional.ofNullable(withTableHint);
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
     * Get option hint.
     *
     * @return option hint.
     */
    public Optional<OptionHintSegment> getOptionHint() {
        return Optional.ofNullable(optionHint);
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
}

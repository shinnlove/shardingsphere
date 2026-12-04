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
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.assignment.InsertValuesSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.assignment.SetAssignmentSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.assignment.ValueReferenceSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.InsertColumnsSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.OnDuplicateKeyColumnsSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.exec.ExecSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.FunctionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery.SubquerySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.hint.WithTableHintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.table.MultiTableConditionalIntoSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.table.MultiTableInsertIntoSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.table.MultiTableInsertType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OutputSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.WithSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.WithSQLStatementAttribute;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 表示 {@code INSERT} 的语句节点。解析结果中的{@code table}、{@code insertColumns}、{@code insertSelect} 由这个节点保存。
 * Insert statement.
 */
@Getter
public final class InsertStatement extends DMLStatement {
    
    private final SimpleTableSegment table;
    
    private final InsertColumnsSegment insertColumns;
    
    private final SubquerySegment insertSelect;
    
    private final SetAssignmentSegment setAssignment;
    
    private final OnDuplicateKeyColumnsSegment onDuplicateKeyColumns;
    
    private final ValueReferenceSegment valueReference;
    
    private final ReturningSegment returning;
    
    private final ErrorLoggingSegment errorLogging;
    
    private final OutputSegment output;
    
    private final WithSegment with;
    
    private final MultiTableInsertType multiTableInsertType;
    
    private final MultiTableInsertIntoSegment multiTableInsertInto;
    
    private final MultiTableConditionalIntoSegment multiTableConditionalInto;
    
    private final WhereSegment where;
    
    private final ExecSegment exec;
    
    private final WithTableHintSegment withTableHint;
    
    private final FunctionSegment rowSetFunction;
    
    private final boolean ignore;
    
    private final boolean replace;
    
    private final boolean overwrite;
    
    private final Collection<InsertValuesSegment> values;
    
    private final Collection<ColumnSegment> derivedInsertColumns;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 初始化 {@code attributes}，由 {@code SQLStatementAttributes} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param insertColumns 插入各列
     * @param insertSelect 插入查询
     * @param setAssignment set assignment
     * @param onDuplicateKeyColumns on duplicate key columns
     * @param valueReference 值引用
     * @param returning returning
     * @param errorLogging error logging
     * @param output 输出对象
     * @param with 包含
     * @param multiTableInsertType multi table insert type
     * @param multiTableInsertInto multi table insert into
     * @param multiTableConditionalInto multi table conditional into
     * @param where where
     * @param exec exec
     * @param withTableHint 包含表Hint
     * @param rowSetFunction 行集合函数
     * @param ignore ignore
     * @param replace 替换
     * @param overwrite overwrite
     * @param values 值集合
     * @param derivedInsertColumns derived insert columns
     */
    @Builder
    private InsertStatement(final DatabaseType databaseType, final SimpleTableSegment table, final InsertColumnsSegment insertColumns,
                            final SubquerySegment insertSelect, final SetAssignmentSegment setAssignment, final OnDuplicateKeyColumnsSegment onDuplicateKeyColumns,
                            final ValueReferenceSegment valueReference, final ReturningSegment returning, final ErrorLoggingSegment errorLogging, final OutputSegment output, final WithSegment with,
                            final MultiTableInsertType multiTableInsertType, final MultiTableInsertIntoSegment multiTableInsertInto,
                            final MultiTableConditionalIntoSegment multiTableConditionalInto, final WhereSegment where, final ExecSegment exec,
                            final WithTableHintSegment withTableHint, final FunctionSegment rowSetFunction, final boolean ignore, final boolean replace,
                            final boolean overwrite, final Collection<InsertValuesSegment> values, final Collection<ColumnSegment> derivedInsertColumns) {
        super(databaseType);
        this.table = table;
        this.insertColumns = insertColumns;
        this.insertSelect = insertSelect;
        this.setAssignment = setAssignment;
        this.onDuplicateKeyColumns = onDuplicateKeyColumns;
        this.valueReference = valueReference;
        this.returning = returning;
        this.errorLogging = errorLogging;
        this.output = output;
        this.with = with;
        this.multiTableInsertType = multiTableInsertType;
        this.multiTableInsertInto = multiTableInsertInto;
        this.multiTableConditionalInto = multiTableConditionalInto;
        this.where = where;
        this.exec = exec;
        this.withTableHint = withTableHint;
        this.rowSetFunction = rowSetFunction;
        this.ignore = ignore;
        this.replace = replace;
        this.overwrite = overwrite;
        this.values = null == values ? new LinkedList<>() : values;
        this.derivedInsertColumns = null == derivedInsertColumns ? new LinkedList<>() : derivedInsertColumns;
        attributes = new SQLStatementAttributes(new WithSQLStatementAttribute(with));
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get table.
     *
     * @return table
     */
    public Optional<SimpleTableSegment> getTable() {
        return Optional.ofNullable(table);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get insert columns.
     *
     * @return insert columns
     */
    public Optional<InsertColumnsSegment> getInsertColumns() {
        return Optional.ofNullable(insertColumns);
    }
    
    /**
     * 取得各列。
     * Get columns.
     *
     * @return columns
     */
    public Collection<ColumnSegment> getColumns() {
        return null == insertColumns ? Collections.emptyList() : insertColumns.getColumns();
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get insert select.
     *
     * @return insert select
     */
    public Optional<SubquerySegment> getInsertSelect() {
        return Optional.ofNullable(insertSelect);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get On duplicate key columns.
     *
     * @return on duplicate key columns
     */
    public Optional<OnDuplicateKeyColumnsSegment> getOnDuplicateKeyColumns() {
        return Optional.ofNullable(onDuplicateKeyColumns);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get value reference.
     *
     * @return value reference
     */
    public Optional<ValueReferenceSegment> getValueReference() {
        return Optional.ofNullable(valueReference);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get set assignment.
     *
     * @return set assignment
     */
    public Optional<SetAssignmentSegment> getSetAssignment() {
        return Optional.ofNullable(setAssignment);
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
     * Get output.
     *
     * @return output
     */
    public Optional<OutputSegment> getOutput() {
        return Optional.ofNullable(output);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get multi table insert type.
     *
     * @return multi table insert type
     */
    public Optional<MultiTableInsertType> getMultiTableInsertType() {
        return Optional.ofNullable(multiTableInsertType);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get multi table insert into.
     *
     * @return multi table insert into
     */
    public Optional<MultiTableInsertIntoSegment> getMultiTableInsertInto() {
        return Optional.ofNullable(multiTableInsertInto);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get multi table conditional into.
     *
     * @return multi table conditional into
     */
    public Optional<MultiTableConditionalIntoSegment> getMultiTableConditionalInto() {
        return Optional.ofNullable(multiTableConditionalInto);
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
     * Get where segment.
     *
     * @return where segment
     */
    public Optional<WhereSegment> getWhere() {
        return Optional.ofNullable(where);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get execute.
     *
     * @return execute
     */
    public Optional<ExecSegment> getExec() {
        return Optional.ofNullable(exec);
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
     * Get row set function.
     *
     * @return row set function
     */
    public Optional<FunctionSegment> getRowSetFunction() {
        return Optional.ofNullable(rowSetFunction);
    }
}

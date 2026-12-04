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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table;

import lombok.Builder;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.ConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.ConstraintSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.rollup.RollupSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.table.CreateTableOptionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.ConstraintSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.IndexSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.ExecuteStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 表示 {@code CREATE TABLE} 的语句模型。解析结果中的{@code table}、{@code selectStatement}、{@code executeStatement} 由这个节点保存。
 * Create table statement.
 */
@Getter
public final class CreateTableStatement extends DDLStatement {
    
    private final SimpleTableSegment table;
    
    private final SelectStatement selectStatement;
    
    private final ExecuteStatement executeStatement;
    
    private final boolean ifNotExists;
    
    private final boolean temporary;
    
    private final SimpleTableSegment likeTable;
    
    private final CreateTableOptionSegment createTableOption;
    
    private final Collection<ColumnDefinitionSegment> columnDefinitions;
    
    private final Collection<ConstraintDefinitionSegment> constraintDefinitions;
    
    private final List<ColumnSegment> columns;
    
    private final Collection<ColumnSegment> columnReferences = new LinkedList<>();
    
    private final Collection<RollupSegment> rollups;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param selectStatement 选择语句
     * @param executeStatement 执行语句
     * @param ifNotExists if not exists
     * @param temporary temporary
     * @param likeTable like table
     * @param createTableOption 创建表选项
     * @param columnDefinitions 列定义集合
     * @param constraintDefinitions 约束定义集合
     * @param columns 列集合
     * @param rollups rollups
     */
    @Builder
    private CreateTableStatement(final DatabaseType databaseType, final SimpleTableSegment table, final SelectStatement selectStatement, final ExecuteStatement executeStatement,
                                 final boolean ifNotExists, final boolean temporary, final SimpleTableSegment likeTable, final CreateTableOptionSegment createTableOption,
                                 final Collection<ColumnDefinitionSegment> columnDefinitions, final Collection<ConstraintDefinitionSegment> constraintDefinitions,
                                 final List<ColumnSegment> columns, final Collection<RollupSegment> rollups) {
        super(databaseType);
        this.table = table;
        this.selectStatement = selectStatement;
        this.executeStatement = executeStatement;
        this.ifNotExists = ifNotExists;
        this.temporary = temporary;
        this.likeTable = likeTable;
        this.createTableOption = createTableOption;
        this.columnDefinitions = null == columnDefinitions ? Collections.emptyList() : columnDefinitions;
        this.constraintDefinitions = null == constraintDefinitions ? Collections.emptyList() : constraintDefinitions;
        this.columns = null == columns ? Collections.emptyList() : columns;
        this.rollups = null == rollups ? Collections.emptyList() : rollups;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(getTables()), new CreateTableConstraintSQLStatementAttribute(), new CreateTableIndexSQLStatementAttribute());
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get select statement.
     *
     * @return select statement
     */
    public Optional<SelectStatement> getSelectStatement() {
        return Optional.ofNullable(selectStatement);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get execute statement.
     *
     * @return execute statement
     */
    public Optional<ExecuteStatement> getExecuteStatement() {
        return Optional.ofNullable(executeStatement);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get like table.
     *
     * @return like table
     */
    public Optional<SimpleTableSegment> getLikeTable() {
        return Optional.ofNullable(likeTable);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get create table option.
     *
     * @return create table option
     */
    public Optional<CreateTableOptionSegment> getCreateTableOption() {
        return Optional.ofNullable(createTableOption);
    }
    
    /**
     * 取得表集合.
     *
     * @return 表集合
     */
    private Collection<SimpleTableSegment> getTables() {
        Collection<SimpleTableSegment> result = new LinkedList<>();
        if (null != table) {
            result.add(table);
        }
        for (ColumnDefinitionSegment each : columnDefinitions) {
            result.addAll(each.getReferencedTables());
        }
        for (ConstraintDefinitionSegment each : constraintDefinitions) {
            if (each.getReferencedTable().isPresent()) {
                result.add(each.getReferencedTable().get());
            }
        }
        return result;
    }
    
    /**
     * 扩展 {@link ConstraintSQLStatementAttribute}，提供 {@code CreateTableConstraintSQLStatementAttribute} 的专用实现.
     */
    private class CreateTableConstraintSQLStatementAttribute implements ConstraintSQLStatementAttribute {
        
        /**
         * 此方法实现 {@link ConstraintSQLStatementAttribute#getConstraints} 定义的契约.
         */
        @Override
        public Collection<ConstraintSegment> getConstraints() {
            Collection<ConstraintSegment> result = new LinkedList<>();
            for (ConstraintDefinitionSegment each : constraintDefinitions) {
                each.getConstraintName().ifPresent(result::add);
            }
            return result;
        }
    }
    
    /**
     * 扩展 {@link IndexSQLStatementAttribute}，提供 {@code CreateTableIndexSQLStatementAttribute} 的专用实现.
     */
    private class CreateTableIndexSQLStatementAttribute implements IndexSQLStatementAttribute {
        
        /**
         * 取得索引集合.
         *
         * @see IndexSQLStatementAttribute#getIndexes
         */
        @Override
        public Collection<IndexSegment> getIndexes() {
            Collection<IndexSegment> result = new LinkedList<>();
            for (ConstraintDefinitionSegment each : constraintDefinitions) {
                each.getIndexName().ifPresent(result::add);
            }
            return result;
        }
        
        /**
         * 取得索引各列.
         *
         * @see IndexSQLStatementAttribute#getIndexColumns
         */
        @Override
        public Collection<ColumnSegment> getIndexColumns() {
            return constraintDefinitions.stream().flatMap(each -> each.getIndexColumns().stream()).collect(Collectors.toList());
        }
    }
}

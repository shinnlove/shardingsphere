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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.IndexSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 解析器通过 {@code AlterIndexStatement} 表示该类语句。解析结果中的{@code index}、{@code renameIndex}、{@code simpleTable} 由这个节点保存。
 * Alter index statement.
 */
public final class AlterIndexStatement extends DDLStatement {
    
    private final IndexSegment index;
    
    private final IndexSegment renameIndex;
    
    private final SimpleTableSegment simpleTable;
    
    @Getter
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param index 下标
     * @param renameIndex rename index
     * @param simpleTable simple table
     */
    public AlterIndexStatement(final DatabaseType databaseType, final IndexSegment index, final IndexSegment renameIndex, final SimpleTableSegment simpleTable) {
        super(databaseType);
        this.index = index;
        this.renameIndex = renameIndex;
        this.simpleTable = simpleTable;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(simpleTable), new AlterIndexIndexSQLStatementAttribute());
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get index segment.
     *
     * @return index segment
     */
    public Optional<IndexSegment> getIndex() {
        return Optional.ofNullable(index);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get rename index segment.
     *
     * @return rename index segment
     */
    public Optional<IndexSegment> getRenameIndex() {
        return Optional.ofNullable(renameIndex);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get simple table segment.
     *
     * @return simple table segment
     */
    public Optional<SimpleTableSegment> getSimpleTable() {
        return Optional.ofNullable(simpleTable);
    }
    
    /**
     * 扩展 {@link IndexSQLStatementAttribute}，提供 {@code AlterIndexIndexSQLStatementAttribute} 的专用实现.
     */
    private class AlterIndexIndexSQLStatementAttribute implements IndexSQLStatementAttribute {
        
        /**
         * 取得索引集合.
         *
         * @see IndexSQLStatementAttribute#getIndexes
         */
        @Override
        public Collection<IndexSegment> getIndexes() {
            Collection<IndexSegment> result = new LinkedList<>();
            getIndex().ifPresent(result::add);
            getRenameIndex().ifPresent(result::add);
            return result;
        }
        
        /**
         * 取 {@code Collections.emptyList} 的返回值作为本次调用结果.
         *
         * @see IndexSQLStatementAttribute#getIndexColumns
         */
        @Override
        public Collection<ColumnSegment> getIndexColumns() {
            return Collections.emptyList();
        }
    }
}

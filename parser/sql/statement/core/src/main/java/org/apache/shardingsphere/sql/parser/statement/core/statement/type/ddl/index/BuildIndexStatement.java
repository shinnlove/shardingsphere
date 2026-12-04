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
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.PartitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.IndexSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.Collection;
import java.util.Collections;

/**
 * 解析器通过 {@code BuildIndexStatement} 表示该类语句。解析结果中的{@code index}、{@code table}、{@code partitions} 由这个节点保存。
 * Build index statement.
 */
@Getter
public final class BuildIndexStatement extends DDLStatement {
    
    private final IndexSegment index;
    
    private final SimpleTableSegment table;
    
    private final Collection<PartitionSegment> partitions;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param index 下标
     * @param table 表
     * @param partitions 分区集合
     */
    public BuildIndexStatement(final DatabaseType databaseType, final IndexSegment index, final SimpleTableSegment table, final Collection<PartitionSegment> partitions) {
        super(databaseType);
        this.index = index;
        this.table = table;
        this.partitions = partitions;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(table), new BuildIndexIndexSQLStatementAttribute());
    }
    
    /**
     * 扩展 {@link IndexSQLStatementAttribute}，提供 {@code BuildIndexIndexSQLStatementAttribute} 的专用实现.
     */
    private class BuildIndexIndexSQLStatementAttribute implements IndexSQLStatementAttribute {
        
        /**
         * 取得索引集合.
         *
         * @see IndexSQLStatementAttribute#getIndexes
         */
        @Override
        public Collection<IndexSegment> getIndexes() {
            return null == index ? Collections.emptyList() : Collections.singleton(index);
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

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

import lombok.Builder;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.property.PropertiesSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.table.AlgorithmTypeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.table.LockTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.IndexSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 表示 {@code CREATE INDEX} 的语句模型。解析结果中的{@code index}、{@code table}、{@code ifNotExists} 由这个节点保存。
 * Create index statement.
 */
@Getter
public final class CreateIndexStatement extends DDLStatement {
    
    private final IndexSegment index;
    
    private final SimpleTableSegment table;
    
    private final boolean ifNotExists;
    
    private final Integer anonymousIndexStartIndex;
    
    private final AlgorithmTypeSegment algorithmType;
    
    private final LockTableSegment lockTable;
    
    private final Collection<ColumnSegment> columns;
    
    private final Collection<ColumnSegment> columnReferences = new LinkedList<>();
    
    private final String indexType;
    
    private final PropertiesSegment properties;
    
    private final String comment;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param index 下标
     * @param table 表
     * @param ifNotExists if not exists
     * @param anonymousIndexStartIndex anonymous index start index
     * @param algorithmType 算法类型
     * @param lockTable 锁表
     * @param columns 列集合
     * @param indexType 索引类型
     * @param properties 属性集合
     * @param comment comment
     */
    @Builder
    private CreateIndexStatement(final DatabaseType databaseType, final IndexSegment index, final SimpleTableSegment table, final boolean ifNotExists,
                                 final Integer anonymousIndexStartIndex, final AlgorithmTypeSegment algorithmType, final LockTableSegment lockTable,
                                 final Collection<ColumnSegment> columns, final String indexType, final PropertiesSegment properties, final String comment) {
        super(databaseType);
        this.index = index;
        this.table = table;
        this.ifNotExists = ifNotExists;
        this.anonymousIndexStartIndex = anonymousIndexStartIndex;
        this.algorithmType = algorithmType;
        this.lockTable = lockTable;
        this.columns = null == columns ? Collections.emptyList() : columns;
        this.indexType = indexType;
        this.properties = properties;
        this.comment = comment;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(table), new CreateIndexIndexSQLStatementAttribute());
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get anonymous index start index.
     *
     * @return anonymous index start index
     */
    public Optional<Integer> getAnonymousIndexStartIndex() {
        return Optional.ofNullable(anonymousIndexStartIndex);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get algorithm type.
     *
     * @return algorithm type
     */
    public Optional<AlgorithmTypeSegment> getAlgorithmType() {
        return Optional.ofNullable(algorithmType);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get lock table.
     *
     * @return lock table
     */
    public Optional<LockTableSegment> getLockTable() {
        return Optional.ofNullable(lockTable);
    }
    
    /**
     * 扩展 {@link IndexSQLStatementAttribute}，提供 {@code CreateIndexIndexSQLStatementAttribute} 的专用实现.
     */
    private class CreateIndexIndexSQLStatementAttribute implements IndexSQLStatementAttribute {
        
        private static final String UNDERLINE = "_";
        
        private static final String GENERATED_LOGIC_INDEX_NAME_SUFFIX = "idx";
        
        /**
         * 满足 {@code !getAnonymousIndexStartIndex().isPresent()}时返回 {@code Collections.emptyList()}.
         *
         * @see IndexSQLStatementAttribute#getIndexes
         */
        @Override
        public Collection<IndexSegment> getIndexes() {
            if (null != index) {
                return Collections.singleton(index);
            }
            if (!getAnonymousIndexStartIndex().isPresent()) {
                return Collections.emptyList();
            }
            int anonymousIndexStartIndex = getAnonymousIndexStartIndex().get();
            IndexNameSegment anonymousIndexNameSegment = new IndexNameSegment(anonymousIndexStartIndex, anonymousIndexStartIndex, new IdentifierValue(getGeneratedLogicIndexName(columns)));
            return Collections.singleton(new IndexSegment(anonymousIndexStartIndex, anonymousIndexStartIndex, anonymousIndexNameSegment));
        }
        
        /**
         * 取得生成的逻辑索引名称.
         *
         * @param columns 列集合
         * @return 生成的逻辑索引名称
         */
        private String getGeneratedLogicIndexName(final Collection<ColumnSegment> columns) {
            return columns.stream().map(each -> each.getIdentifier().getValue() + UNDERLINE).collect(Collectors.joining("", "", GENERATED_LOGIC_INDEX_NAME_SUFFIX));
        }
        
        /**
         * 取得索引各列.
         *
         * @see IndexSQLStatementAttribute#getIndexColumns
         */
        @Override
        public Collection<ColumnSegment> getIndexColumns() {
            return columns;
        }
    }
}

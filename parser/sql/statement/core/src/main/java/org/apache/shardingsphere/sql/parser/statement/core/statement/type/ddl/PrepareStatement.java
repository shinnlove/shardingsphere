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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl;

import lombok.Builder;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.TableExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DeleteStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.InsertStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.MergeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.UpdateStatement;

import java.util.Optional;

/**
 * 解析器通过 {@code PrepareStatement} 表示该类语句。解析结果中的{@code select}、{@code insert}、{@code update} 由这个节点保存。
 * Prepare statement.
 */
@Getter
public final class PrepareStatement extends DDLStatement {
    
    private final SelectStatement select;
    
    private final InsertStatement insert;
    
    private final UpdateStatement update;
    
    private final DeleteStatement delete;
    
    private final MergeStatement merge;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param select 选择
     * @param insert 插入
     * @param update 更新
     * @param delete 删除
     * @param merge 合并
     */
    @Builder
    private PrepareStatement(final DatabaseType databaseType, final SelectStatement select, final InsertStatement insert, final UpdateStatement update, final DeleteStatement delete,
                             final MergeStatement merge) {
        super(databaseType);
        this.select = select;
        this.insert = insert;
        this.update = update;
        this.delete = delete;
        this.merge = merge;
        attributes = createAttributes(select, insert, update, delete, merge);
    }
    
    /**
     * 创建属性集合.构造过程使用 {@link TableExtractor}.
     *
     * @param select 选择
     * @param insert 插入
     * @param update 更新
     * @param delete 删除
     * @param merge 合并
     * @return {@code SQLStatementAttributes} 类型的结果
     */
    private SQLStatementAttributes createAttributes(final SelectStatement select, final InsertStatement insert, final UpdateStatement update, final DeleteStatement delete,
                                                    final MergeStatement merge) {
        TableExtractor tableExtractor = new TableExtractor();
        Optional.ofNullable(select).ifPresent(tableExtractor::extractTablesFromSelect);
        Optional.ofNullable(insert).ifPresent(tableExtractor::extractTablesFromInsert);
        Optional.ofNullable(update).ifPresent(tableExtractor::extractTablesFromUpdate);
        Optional.ofNullable(delete).ifPresent(tableExtractor::extractTablesFromDelete);
        Optional.ofNullable(merge).ifPresent(tableExtractor::extractTablesFromMerge);
        return new SQLStatementAttributes(new TableSQLStatementAttribute(tableExtractor.getRewriteTables()));
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get select statement.
     *
     * @return select statement
     */
    public Optional<SelectStatement> getSelect() {
        return Optional.ofNullable(select);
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
     * Get update statement.
     *
     * @return update statement
     */
    public Optional<UpdateStatement> getUpdate() {
        return Optional.ofNullable(update);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get delete statement.
     *
     * @return delete statement
     */
    public Optional<DeleteStatement> getDelete() {
        return Optional.ofNullable(delete);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get merge statement.
     *
     * @return merge statement
     */
    public Optional<MergeStatement> getMerge() {
        return Optional.ofNullable(merge);
    }
}

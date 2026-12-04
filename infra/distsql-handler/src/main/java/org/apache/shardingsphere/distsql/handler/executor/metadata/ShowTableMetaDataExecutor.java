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

package org.apache.shardingsphere.distsql.handler.executor.metadata;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorDatabaseAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.distsql.statement.type.ral.queryable.show.ShowTableMetaDataStatement;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereColumn;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereIndex;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.stream.Collectors;

/**
 * 执行与 {@link ShowTableMetaDataStatement} 对应的 DistSQL 管理操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show table meta data executor.
 */
@Setter
public final class ShowTableMetaDataExecutor implements DistSQLQueryExecutor<ShowTableMetaDataStatement>, DistSQLExecutorDatabaseAware {
    
    private ShardingSphereDatabase database;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowTableMetaDataStatement sqlStatement) {
        return Arrays.asList("database_name", "table_name", "type", "name", "value");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowTableMetaDataStatement sqlStatement, final ContextManager contextManager) {
        return database.findDefaultSchema().map(schema -> sqlStatement.getTableNames().stream()
                .filter(schema::containsTable).map(each -> buildTableRows(database.getName(), schema, each)).flatMap(Collection::stream).collect(Collectors.toList()))
                .orElseGet(Collections::emptyList);
    }
    
    /**
     * 构建表数据行.
     *
     * @param databaseName 逻辑数据库名称
     * @param schema Schema
     * @param tableName 表名
     * @return 结果
     */
    private Collection<LocalDataQueryResultRow> buildTableRows(final String databaseName, final ShardingSphereSchema schema, final IdentifierValue tableName) {
        Collection<LocalDataQueryResultRow> result = new LinkedList<>();
        ShardingSphereTable table = schema.getTable(tableName);
        result.addAll(table.getAllColumns().stream().map(each -> buildColumnRow(databaseName, table.getName(), each)).collect(Collectors.toList()));
        result.addAll(table.getAllIndexes().stream().map(each -> buildIndexRow(databaseName, table.getName(), each)).collect(Collectors.toList()));
        return result;
    }
    
    /**
     * 创建 {@link LocalDataQueryResultRow} 作为返回值.
     *
     * @param databaseName 逻辑数据库名称
     * @param tableName 表名
     * @param column 列
     * @return {@code LocalDataQueryResultRow} 类型的结果
     */
    private LocalDataQueryResultRow buildColumnRow(final String databaseName, final String tableName, final ShardingSphereColumn column) {
        return new LocalDataQueryResultRow(databaseName, tableName, "COLUMN", column.getName(), column);
    }
    
    /**
     * 创建 {@link LocalDataQueryResultRow} 作为返回值.
     *
     * @param databaseName 逻辑数据库名称
     * @param tableName 表名
     * @param index 下标
     * @return {@code LocalDataQueryResultRow} 类型的结果
     */
    private LocalDataQueryResultRow buildIndexRow(final String databaseName, final String tableName, final ShardingSphereIndex index) {
        return new LocalDataQueryResultRow(databaseName, tableName, "INDEX", index.getName(), index);
    }
    
    /**
     * 此实现的类型标识为 {@code ShowTableMetaDataStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowTableMetaDataStatement> getType() {
        return ShowTableMetaDataStatement.class;
    }
}

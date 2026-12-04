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

package org.apache.shardingsphere.data.pipeline.cdc.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.data.pipeline.cdc.protocol.request.StreamDataRequestBody.SchemaTable;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.system.DialectSystemDatabase;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.SchemaNotFoundException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.TableNotFoundException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 从 {@link #parseTableExpressions} 可进入数据管道的处理逻辑。
 * CDC schema table utility class.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CDCSchemaTableUtils {
    
    /**
     * 解析表表达式集合。构造过程使用 {@link DatabaseTypeRegistry}。
     * Parse table expressions.
     *
     * @param database 数据库 (database)
     * @param schemaTables Schema表集合 (schema tables)
     * @return map of resolved schema names to table names; the schema name is empty only for database protocols without schema
     */
    public static Map<String, Set<String>> parseTableExpressions(final ShardingSphereDatabase database, final Collection<SchemaTable> schemaTables) {
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(database.getProtocolType()).getDialectDatabaseMetaData();
        return dialectDatabaseMetaData.getSchemaOption().isSchemaAvailable()
                ? parseTableExpressionsWithSchema(database, schemaTables, dialectDatabaseMetaData)
                : parseTableExpressionsWithoutSchema(database, schemaTables);
    }
    
    /**
     * 解析表表达式集合包含Schema.构造过程使用 {@link IdentifierValue}.
     *
     * @param database 数据库
     * @param schemaTables Schema表集合
     * @param dialectDatabaseMetaData 数据库方言元数据
     * @return 结果
     */
    private static Map<String, Set<String>> parseTableExpressionsWithSchema(final ShardingSphereDatabase database, final Collection<SchemaTable> schemaTables,
                                                                            final DialectDatabaseMetaData dialectDatabaseMetaData) {
        Collection<String> systemSchemas = DatabaseTypedSPILoader.getService(DialectSystemDatabase.class, database.getProtocolType()).getSystemSchemas();
        if (schemaTables.stream().anyMatch(each -> "*".equals(each.getTable()) && ("*".equals(each.getSchema()) || each.getSchema().isEmpty()))) {
            return parseTableExpressionWithAllTables(database, systemSchemas);
        }
        Map<String, Set<String>> result = new HashMap<>();
        for (SchemaTable each : schemaTables) {
            if ("*".equals(each.getSchema())) {
                mergeSchemaTables(result, parseTableExpressionWithAllSchema(database, systemSchemas, each));
            } else if ("*".equals(each.getTable())) {
                result.putAll(parseTableExpressionWithAllTable(database, each));
            } else {
                String schemaName = each.getSchema().isEmpty() ? dialectDatabaseMetaData.getSchemaOption().getDefaultSchema().orElse("") : each.getSchema();
                ShardingSphereSchema schema = database.getSchema(new IdentifierValue(schemaName));
                ShardingSpherePreconditions.checkNotNull(schema, () -> new SchemaNotFoundException(schemaName));
                IdentifierValue tableName = new IdentifierValue(each.getTable());
                ShardingSphereTable matchedTable = schema.getTable(tableName);
                ShardingSpherePreconditions.checkNotNull(matchedTable, () -> new TableNotFoundException(each.getTable()));
                result.computeIfAbsent(schema.getName(), ignored -> new HashSet<>())
                        .add(QuoteCharacter.NONE == tableName.getQuoteCharacter() ? each.getTable() : matchedTable.getName());
            }
        }
        return result;
    }
    
    /**
     * 将调用交给 {@code source.forEach}.
     *
     * @param target 目标
     * @param source 来源
     */
    private static void mergeSchemaTables(final Map<String, Set<String>> target, final Map<String, Set<String>> source) {
        source.forEach((schemaName, tableNames) -> target.computeIfAbsent(schemaName, ignored -> new HashSet<>()).addAll(tableNames));
    }
    
    /**
     * 上层入口见 {@link #parseTableExpressionsWithSchema}.
     *
     * @param database 数据库
     * @param systemSchemas 系统Schema集合
     * @return 结果
     */
    private static Map<String, Set<String>> parseTableExpressionWithAllTables(final ShardingSphereDatabase database, final Collection<String> systemSchemas) {
        Map<String, Set<String>> result = new HashMap<>(database.getAllSchemas().size(), 1F);
        for (ShardingSphereSchema schema : database.getAllSchemas()) {
            if (!systemSchemas.contains(schema.getName())) {
                schema.getAllTables().forEach(each -> result.computeIfAbsent(schema.getName(), ignored -> new HashSet<>()).add(each.getName()));
            }
        }
        return result;
    }
    
    /**
     * 处理 {@code parseTableExpressionWithAllSchema} 时使用 {@link IdentifierValue}.
     *
     * @param database 数据库
     * @param systemSchemas 系统Schema集合
     * @param table 表
     * @return 结果
     */
    private static Map<String, Set<String>> parseTableExpressionWithAllSchema(final ShardingSphereDatabase database, final Collection<String> systemSchemas, final SchemaTable table) {
        Map<String, Set<String>> result = new HashMap<>(database.getAllSchemas().size(), 1F);
        IdentifierValue tableName = new IdentifierValue(table.getTable());
        for (ShardingSphereSchema schema : database.getAllSchemas()) {
            if (!systemSchemas.contains(schema.getName())) {
                ShardingSphereTable matchedTable = QuoteCharacter.NONE == tableName.getQuoteCharacter()
                        ? schema.getAllTables().stream().filter(each -> each.getName().equals(table.getTable())).findFirst().orElse(null)
                        : schema.getTable(tableName);
                if (null != matchedTable) {
                    result.computeIfAbsent(schema.getName(), ignored -> new HashSet<>()).add(matchedTable.getName());
                }
            }
        }
        return result;
    }
    
    /**
     * 校验失败的分支使用 {@code SchemaNotFoundException} 说明失败原因.
     *
     * @param database 数据库
     * @param schemaTable Schema表
     * @return 结果
     */
    private static Map<String, Set<String>> parseTableExpressionWithAllTable(final ShardingSphereDatabase database, final SchemaTable schemaTable) {
        String schemaName = schemaTable.getSchema();
        ShardingSphereSchema schema = database.getSchema(new IdentifierValue(schemaName));
        ShardingSpherePreconditions.checkNotNull(schema, () -> new SchemaNotFoundException(schemaTable.getSchema()));
        Collection<ShardingSphereTable> tables = schema.getAllTables();
        Map<String, Set<String>> result = new HashMap<>(tables.size(), 1F);
        tables.forEach(each -> result.computeIfAbsent(schema.getName(), ignored -> new HashSet<>()).add(each.getName()));
        return result;
    }
    
    /**
     * 参与语句的表名集合为空时返回 {@code Collections.emptyMap()}.
     *
     * @param database 数据库
     * @param schemaTables Schema表集合
     * @return 按键组织的结果映射
     */
    private static Map<String, Set<String>> parseTableExpressionsWithoutSchema(final ShardingSphereDatabase database, final Collection<SchemaTable> schemaTables) {
        Set<String> tableNames = schemaTables.stream().map(SchemaTable::getTable).collect(Collectors.toSet());
        if (tableNames.isEmpty()) {
            return Collections.emptyMap();
        }
        if (!tableNames.contains("*")) {
            return Collections.singletonMap("", tableNames);
        }
        ShardingSphereSchema schema = database.getSchema(database.getName());
        if (null == schema) {
            return Collections.emptyMap();
        }
        Set<String> allTableNames = schema.getAllTables().stream().map(ShardingSphereTable::getName).collect(Collectors.toSet());
        return allTableNames.isEmpty() ? Collections.emptyMap() : Collections.singletonMap("", allTableNames);
    }
}

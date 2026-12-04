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

package org.apache.shardingsphere.database.connector.firebird.metadata.data;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 从 {@link #refreshTable} 可进入数据库方言适配的处理逻辑。
 * Registry for Firebird blob columns.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FirebirdBlobInfoRegistry {
    
    private static final Map<String, Map<String, Integer>> BLOB_COLUMNS = new ConcurrentHashMap<>();
    
    /**
     * 表名为空时提前结束本次处理。
     * Refresh blob column metadata for a table.
     *
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (actual table name)
     * @param blobColumns blob column name to subtype mapping
     */
    public static void refreshTable(final String schemaName, final String tableName, final Map<String, Integer> blobColumns) {
        if (null == tableName) {
            return;
        }
        String tableKey = buildTableKey(schemaName, tableName);
        if (null == blobColumns || blobColumns.isEmpty()) {
            BLOB_COLUMNS.remove(tableKey);
            return;
        }
        Map<String, Integer> normalizedColumns = new HashMap<>(blobColumns.size(), 1F);
        for (Entry<String, Integer> entry : blobColumns.entrySet()) {
            if (null != entry.getKey()) {
                normalizedColumns.put(toKey(entry.getKey()), entry.getValue());
            }
        }
        if (normalizedColumns.isEmpty()) {
            BLOB_COLUMNS.remove(tableKey);
            return;
        }
        BLOB_COLUMNS.put(tableKey, Collections.unmodifiableMap(normalizedColumns));
    }
    
    /**
     * 满足 {@code null == tableName || null == columnName}时返回 {@code false}。
     * Determine whether column is a Firebird blob column.
     *
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (actual table name)
     * @param columnName 列名 (column name)
     * @return whether column is a blob column
     */
    public static boolean isBlobColumn(final String schemaName, final String tableName, final String columnName) {
        if (null == tableName || null == columnName) {
            return false;
        }
        return BLOB_COLUMNS.getOrDefault(buildTableKey(schemaName, tableName), Collections.emptyMap()).containsKey(toKey(columnName));
    }
    
    /**
     * Find blob subtype for a column.
     *
     * @param schemaName schema name
     * @param tableName actual table name
     * @param columnName column name
     * @return blob subtype if present
     */
    public static OptionalInt findBlobSubtype(final String schemaName, final String tableName, final String columnName) {
        if (null == tableName || null == columnName) {
            return OptionalInt.empty();
        }
        Integer subtype = BLOB_COLUMNS.getOrDefault(buildTableKey(schemaName, tableName), Collections.emptyMap()).get(toKey(columnName));
        return null == subtype ? OptionalInt.empty() : OptionalInt.of(subtype);
    }
    
    /**
     * 构建表键.
     *
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private static String buildTableKey(final String schemaName, final String tableName) {
        String schemaKey = null == schemaName ? "" : toKey(schemaName);
        return schemaKey + "." + toKey(tableName);
    }
    
    /**
     * 取 {@code value.toUpperCase} 的返回值作为本次调用结果.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private static String toKey(final String value) {
        return value.toUpperCase(Locale.ENGLISH);
    }
}

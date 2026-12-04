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
import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.OptionalInt;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 从 {@link #loadSystemColumnSizes} 可进入数据库方言适配的处理逻辑。
 * Registry for Firebird sizes.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FirebirdNonFixedLengthColumnSizeRegistry {
    
    private static final Map<String, Map<String, Integer>> COLUMN_SIZES = new ConcurrentHashMap<>();
    
    private static final Map<String, Integer> SYSTEM_COLUMN_SIZES = loadSystemColumnSizes();
    
    @SneakyThrows(IOException.class)
    private static Map<String, Integer> loadSystemColumnSizes() {
        Properties props = new Properties();
        try (InputStream inputStream = FirebirdNonFixedLengthColumnSizeRegistry.class.getResourceAsStream("/metadata/firebird/system-table-column-sizes.properties")) {
            props.load(inputStream);
        }
        Map<String, Integer> result = new HashMap<>(props.size(), 1F);
        for (String each : props.stringPropertyNames()) {
            result.put(each, Integer.parseInt(props.getProperty(each)));
        }
        return result;
    }
    
    /**
     * 表名为空时提前结束本次处理。
     * Refresh column sizes for a table.
     *
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @param columnSizes column sizes map
     */
    public static void refreshTable(final String schemaName, final String tableName, final Map<String, Integer> columnSizes) {
        if (null == tableName) {
            return;
        }
        Map<String, Integer> normalizedColumnSizes = new HashMap<>(columnSizes.size(), 1F);
        for (Entry<String, Integer> entry : columnSizes.entrySet()) {
            if (null == entry.getKey()) {
                continue;
            }
            normalizedColumnSizes.put(toKey(entry.getKey()), entry.getValue());
        }
        String tableKey = buildTableKey(schemaName, tableName);
        if (normalizedColumnSizes.isEmpty()) {
            COLUMN_SIZES.remove(tableKey);
            return;
        }
        COLUMN_SIZES.put(tableKey, Collections.unmodifiableMap(normalizedColumnSizes));
    }
    
    /**
     * 查找列大小。
     * Find registered column size.
     *
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @param columnName 列名 (column name)
     * @return column size
     */
    @HighFrequencyInvocation
    public static OptionalInt findColumnSize(final String schemaName, final String tableName, final String columnName) {
        if (null == tableName || null == columnName) {
            return OptionalInt.empty();
        }
        Integer columnSize = COLUMN_SIZES.getOrDefault(buildTableKey(schemaName, tableName), Collections.emptyMap()).get(toKey(columnName));
        if (null == columnSize) {
            columnSize = SYSTEM_COLUMN_SIZES.get(new StringBuilder(toKey(tableName)).append('.').append(toKey(columnName)).toString());
        }
        return null == columnSize ? OptionalInt.empty() : OptionalInt.of(columnSize);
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
        return new StringBuilder(schemaKey).append('.').append(toKey(trimToLogicTableName(tableName))).toString();
    }
    
    private static String trimToLogicTableName(final String tableName) {
        int end = tableName.length() - 1;
        while (end >= 0 && !Character.isLetter(tableName.charAt(end))) {
            end--;
        }
        return end < 0 ? tableName : tableName.substring(0, end + 1);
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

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

package org.apache.shardingsphere.single.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.google.common.base.Splitter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.table.TableMapperRuleAttribute;
import org.apache.shardingsphere.single.constant.SingleTableConstants;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 从 {@link #getExcludedTables} 可进入单表规则的处理逻辑。
 * Single table load utility class.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SingleTableLoadUtils {
    
    private static final String DELIMITER = ",";
    
    /**
     * Get excluded tables.
     *
     * @param builtRules built rules
     * @return excluded tables
     */
    public static Collection<String> getExcludedTables(final Collection<ShardingSphereRule> builtRules) {
        Collection<String> result = new CaseInsensitiveSet<>();
        for (ShardingSphereRule each : builtRules) {
            Optional<TableMapperRuleAttribute> ruleAttribute = each.getAttributes().findAttribute(TableMapperRuleAttribute.class);
            if (ruleAttribute.isPresent()) {
                result.addAll(ruleAttribute.get().getDistributedTableNames());
                result.addAll(ruleAttribute.get().getActualTableNames());
            }
        }
        return result;
    }
    
    /**
     * Get feature required single tables.
     *
     * @param builtRules built rules
     * @return feature required single tables
     */
    public static Collection<String> getFeatureRequiredSingleTables(final Collection<ShardingSphereRule> builtRules) {
        Collection<String> result = new CaseInsensitiveSet<>();
        for (ShardingSphereRule each : builtRules) {
            Optional<TableMapperRuleAttribute> ruleAttribute = each.getAttributes().findAttribute(TableMapperRuleAttribute.class);
            if (!ruleAttribute.isPresent()) {
                continue;
            }
            if (!ruleAttribute.get().getEnhancedTableNames().isEmpty() && ruleAttribute.get().getDistributedTableNames().isEmpty()) {
                result.addAll(ruleAttribute.get().getEnhancedTableNames());
            }
        }
        return result;
    }
    
    /**
     * Split table lines.
     *
     * @param tables tables in configuration
     * @return split tables
     */
    public static Collection<String> splitTableLines(final Collection<String> tables) {
        Collection<String> result = new LinkedHashSet<>();
        for (String each : tables) {
            if (each.contains(DELIMITER)) {
                result.addAll(Splitter.on(DELIMITER).omitEmptyStrings().splitToList(each));
            } else {
                result.add(each);
            }
        }
        return result;
    }
    
    /**
     * 转换到实际数据节点集合。
     * Convert tables to data nodes.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param databaseType 数据库方言类型 (database type)
     * @param dataNodes 实际数据节点集合 (data nodes)
     * @return data nodes
     */
    public static Collection<DataNode> convertToDataNodes(final String databaseName, final DatabaseType databaseType, final Collection<String> dataNodes) {
        return dataNodes.stream().map(each -> new DataNode(databaseName, databaseType, each)).collect(Collectors.toCollection(LinkedList::new));
    }
    
    /**
     * 转换到实际数据节点集合包含默认Schema 名称。
     * Convert tables to data nodes with resolved default schema name.
     *
     * @param defaultSchemaName 默认Schema 名称 (resolved default schema name)
     * @param databaseType 数据库方言类型 (database type)
     * @param dataNodes 实际数据节点集合 (data nodes)
     * @return data nodes
     */
    public static Collection<DataNode> convertToDataNodesWithDefaultSchemaName(final String defaultSchemaName, final DatabaseType databaseType, final Collection<String> dataNodes) {
        return dataNodes.stream().map(each -> DataNode.createWithDefaultSchemaName(defaultSchemaName, databaseType, each)).collect(Collectors.toCollection(LinkedList::new));
    }
    
    /**
     * 处理 {@code getAllTablesNodeStr} 时使用 {@link DatabaseTypeRegistry}。
     * Get all tables node string.
     *
     * @param databaseType 数据库方言类型 (database type)
     * @return node string for all tables
     */
    public static String getAllTablesNodeStr(final DatabaseType databaseType) {
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData();
        return dialectDatabaseMetaData.getSchemaOption().getDefaultSchema().isPresent() ? SingleTableConstants.ALL_SCHEMA_TABLES : SingleTableConstants.ALL_TABLES;
    }
    
    /**
     * 处理 {@code getAllTablesNodeStrFromDataSource} 时使用 {@link DatabaseTypeRegistry}。
     * Get all tables node string for data source.
     *
     * @param databaseType 数据库方言类型 (database type)
     * @param dataSourceName 数据源名称 (data source name)
     * @param schemaName Schema 名称 (schema name)
     * @return node string for all tables
     */
    public static String getAllTablesNodeStrFromDataSource(final DatabaseType databaseType, final String dataSourceName, final String schemaName) {
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData();
        return dialectDatabaseMetaData.getSchemaOption().isSchemaAvailable()
                ? formatDataNode(dataSourceName, schemaName, SingleTableConstants.ASTERISK)
                : formatDataNode(dataSourceName, SingleTableConstants.ASTERISK);
    }
    
    /**
     * 取得实际数据节点字符串。
     * Get data node String.
     *
     * @param databaseType 数据库方言类型 (database type)
     * @param dataSourceName 数据源名称 (data source name)
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @return data node string
     */
    public static String getDataNodeString(final DatabaseType databaseType, final String dataSourceName, final String schemaName, final String tableName) {
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData();
        return dialectDatabaseMetaData.getSchemaOption().isSchemaAvailable() ? formatDataNode(dataSourceName, schemaName, tableName) : formatDataNode(dataSourceName, tableName);
    }
    
    /**
     * 取 {@code String.format} 的返回值作为本次调用结果.
     *
     * @param dataSourceName 数据源名称
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private static String formatDataNode(final String dataSourceName, final String tableName) {
        return String.format("%s.%s", dataSourceName, tableName);
    }
    
    /**
     * 取 {@code String.format} 的返回值作为本次调用结果.
     *
     * @param dataSourceName 数据源名称
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private static String formatDataNode(final String dataSourceName, final String schemaName, final String tableName) {
        return String.format("%s.%s.%s", dataSourceName, schemaName, tableName);
    }
}

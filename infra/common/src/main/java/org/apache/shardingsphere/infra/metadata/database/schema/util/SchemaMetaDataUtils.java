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

package org.apache.shardingsphere.infra.metadata.database.schema.util;

import com.google.common.collect.Lists;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.GlobalDataSourceRegistry;
import org.apache.shardingsphere.database.connector.core.metadata.data.loader.MetaDataLoaderMaterial;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaSemantics;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.DefaultSchemaNameResolver;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.datanode.DataNodes;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.datanode.UnsupportedActualDataNodeStructureException;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.metadata.database.schema.builder.GenericSchemaBuilderMaterial;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 从 {@link #getMetaDataLoaderMaterials} 可进入该类型的处理逻辑。
 * Schema meta data utility class.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SchemaMetaDataUtils {
    
    /**
     * 处理 {@code getMetaDataLoaderMaterials} 时使用 {@link DataNodes}。
     * Get meta data loader materials.
     *
     * @param tableNames 表名集合 (table name collection)
     * @param protocolType 当前操作使用的数据库协议类型 (protocol type)
     * @param material material
     * @return meta data loader materials
     */
    public static Collection<MetaDataLoaderMaterial> getMetaDataLoaderMaterials(final Collection<String> tableNames, final DatabaseType protocolType,
                                                                                final GenericSchemaBuilderMaterial material) {
        Map<String, Collection<String>> dataSourceTableGroups = new LinkedHashMap<>();
        Collection<DatabaseType> unsupportedThreeTierStorageStructureDatabaseTypes = getUnsupportedThreeTierStorageStructureDatabaseTypes(material.getStorageUnits().values());
        DataNodes dataNodes = new DataNodes(material.getRules());
        boolean checkMetaDataEnable = material.getProps().getValue(ConfigurationPropertyKey.CHECK_TABLE_METADATA_ENABLED);
        for (String each : tableNames) {
            checkDataSourceTypeIncludeInstanceAndSetDatabaseTableMap(unsupportedThreeTierStorageStructureDatabaseTypes, dataNodes, each);
            boolean tableNameLoadedFromStorage = dataNodes.isDataNodeTableNameLoadedFromStorage(each);
            if (checkMetaDataEnable) {
                addAllActualTableDataNode(material, dataSourceTableGroups, dataNodes, each, protocolType, tableNameLoadedFromStorage);
            } else {
                addOneActualTableDataNode(material, dataSourceTableGroups, dataNodes, each, protocolType, tableNameLoadedFromStorage);
            }
        }
        Collection<MetaDataLoaderMaterial> result = new LinkedList<>();
        int loadTableMetadataBatchSize = material.getProps().getValue(ConfigurationPropertyKey.LOAD_TABLE_METADATA_BATCH_SIZE);
        for (Entry<String, Collection<String>> entry : dataSourceTableGroups.entrySet()) {
            DatabaseType storageType = material.getStorageUnits().get(entry.getKey()).getStorageType();
            String defaultSchemaName = getDefaultSchemaName(material, entry.getKey(), storageType);
            result.addAll(buildMaterials(material, entry.getKey(), entry.getValue(), storageType, defaultSchemaName, loadTableMetadataBatchSize));
        }
        return result;
    }
    
    /**
     * 取得默认Schema 名称.
     *
     * @param material material
     * @param dataSourceName 数据源名称
     * @param storageType 存储类型
     * @return 默认Schema 名称
     */
    private static String getDefaultSchemaName(final GenericSchemaBuilderMaterial material, final String dataSourceName, final DatabaseType storageType) {
        DialectSchemaOption schemaOption = new DatabaseTypeRegistry(storageType).getDialectDatabaseMetaData().getSchemaOption();
        return schemaOption.isSchemaAvailable() || DialectSchemaSemantics.DATABASE_AS_SCHEMA == schemaOption.getSchemaSemantics()
                ? DefaultSchemaNameResolver.resolveStorage(storageType, getDataSource(material, dataSourceName), material.getDefaultSchemaName())
                : material.getDefaultSchemaName();
    }
    
    /**
     * 处理 {@code buildMaterials} 时使用 {@link MetaDataLoaderMaterial}.
     *
     * @param material material
     * @param dataSourceName 数据源名称
     * @param actualTableNames 物理表名集合
     * @param storageType 存储类型
     * @param defaultSchemaName 默认Schema 名称
     * @param loadTableMetadataBatchSize 加载表元数据批量大小
     * @return 结果
     */
    private static Collection<MetaDataLoaderMaterial> buildMaterials(final GenericSchemaBuilderMaterial material, final String dataSourceName, final Collection<String> actualTableNames,
                                                                     final DatabaseType storageType, final String defaultSchemaName,
                                                                     final int loadTableMetadataBatchSize) {
        Collection<MetaDataLoaderMaterial> result = new LinkedList<>();
        DataSource dataSource = getDataSource(material, dataSourceName);
        for (List<String> each : Lists.partition(new ArrayList<>(actualTableNames), loadTableMetadataBatchSize)) {
            result.add(new MetaDataLoaderMaterial(each, dataSourceName, dataSource, storageType, defaultSchemaName));
        }
        return result;
    }
    
    /**
     * 取得数据源.
     *
     * @param material material
     * @param dataSourceName 数据源名称
     * @return 数据源
     */
    private static DataSource getDataSource(final GenericSchemaBuilderMaterial material, final String dataSourceName) {
        return material.getStorageUnits().get(dataSourceName.contains(".") ? dataSourceName.split("\\.")[0] : dataSourceName).getDataSource();
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedActualDataNodeStructureException} 说明失败原因.
     *
     * @param notSupportThreeTierStructureStorageTypes not support three tier structure storage types
     * @param dataNodes 实际数据节点集合
     * @param tableName 表名
     */
    private static void checkDataSourceTypeIncludeInstanceAndSetDatabaseTableMap(final Collection<DatabaseType> notSupportThreeTierStructureStorageTypes,
                                                                                 final DataNodes dataNodes, final String tableName) {
        for (DataNode dataNode : dataNodes.getDataNodes(tableName)) {
            ShardingSpherePreconditions.checkState(notSupportThreeTierStructureStorageTypes.isEmpty() || !dataNode.getDataSourceName().contains("."),
                    () -> new UnsupportedActualDataNodeStructureException(
                            dataNode.getDataSourceName(), dataNode.getTableName(), notSupportThreeTierStructureStorageTypes.iterator().next().getJdbcUrlPrefixes()));
            if (dataNode.getDataSourceName().contains(".")) {
                String database = dataNode.getDataSourceName().split("\\.")[1];
                GlobalDataSourceRegistry.getInstance().getCachedDatabaseTables().put(dataNode.getTableName(), database);
            }
        }
    }
    
    private static Collection<DatabaseType> getUnsupportedThreeTierStorageStructureDatabaseTypes(final Collection<StorageUnit> storageUnits) {
        return storageUnits.stream().map(StorageUnit::getStorageType)
                .filter(each -> !new DatabaseTypeRegistry(each).getDialectDatabaseMetaData().getConnectionOption().isSupportThreeTierStorageStructure()).collect(Collectors.toList());
    }
    
    /**
     * 上层入口见 {@link #getMetaDataLoaderMaterials}.
     *
     * @param material material
     * @param dataSourceTableGroups 数据源表分组集合
     * @param dataNodes 实际数据节点集合
     * @param table 表
     * @param protocolType 当前操作使用的数据库协议类型
     * @param tableNameLoadedFromStorage table name loaded from storage
     */
    private static void addOneActualTableDataNode(final GenericSchemaBuilderMaterial material,
                                                  final Map<String, Collection<String>> dataSourceTableGroups, final DataNodes dataNodes, final String table,
                                                  final DatabaseType protocolType, final boolean tableNameLoadedFromStorage) {
        Optional<DataNode> dataNode = dataNodes.getDataNodes(table).stream().filter(each -> isSameDataSourceNameSchemaName(material, each)).findFirst();
        if (!dataNode.isPresent() && !material.getStorageUnits().keySet().iterator().hasNext()) {
            return;
        }
        String dataSourceName = dataNode.map(DataNode::getDataSourceName).orElseGet(() -> material.getStorageUnits().keySet().iterator().next());
        String tableName = dataNode.map(optional -> getTableName(material, protocolType, optional, tableNameLoadedFromStorage))
                .orElseGet(() -> normalizeTableName(material, protocolType, dataSourceName, table));
        addDataSourceTableGroups(dataSourceName, tableName, dataSourceTableGroups);
    }
    
    /**
     * 上层入口见 {@link #addOneActualTableDataNode}.
     *
     * @param material material
     * @param dataNode 实际数据节点
     * @return 条件满足时返回 true
     */
    private static boolean isSameDataSourceNameSchemaName(final GenericSchemaBuilderMaterial material, final DataNode dataNode) {
        String dataSourceName = dataNode.getDataSourceName().contains(".") ? dataNode.getDataSourceName().split("\\.")[0] : dataNode.getDataSourceName();
        return material.getStorageUnits().containsKey(dataSourceName) && (null == dataNode.getSchemaName() || dataNode.getSchemaName().equalsIgnoreCase(material.getDefaultSchemaName()));
    }
    
    /**
     * 上层入口见 {@link #getMetaDataLoaderMaterials}.
     *
     * @param material material
     * @param dataSourceTableGroups 数据源表分组集合
     * @param dataNodes 实际数据节点集合
     * @param table 表
     * @param protocolType 当前操作使用的数据库协议类型
     * @param tableNameLoadedFromStorage table name loaded from storage
     */
    private static void addAllActualTableDataNode(final GenericSchemaBuilderMaterial material,
                                                  final Map<String, Collection<String>> dataSourceTableGroups, final DataNodes dataNodes, final String table,
                                                  final DatabaseType protocolType, final boolean tableNameLoadedFromStorage) {
        Collection<DataNode> tableDataNodes = dataNodes.getDataNodes(table);
        if (tableDataNodes.isEmpty() && !material.getStorageUnits().isEmpty()) {
            String dataSourceName = material.getStorageUnits().keySet().iterator().next();
            addDataSourceTableGroups(dataSourceName, normalizeTableName(material, protocolType, dataSourceName, table), dataSourceTableGroups);
        } else {
            tableDataNodes.forEach(each -> addDataSourceTableGroups(each.getDataSourceName(), getTableName(material, protocolType, each, tableNameLoadedFromStorage), dataSourceTableGroups));
        }
    }
    
    /**
     * 取得表名.
     *
     * @param material material
     * @param protocolType 当前操作使用的数据库协议类型
     * @param dataNode 实际数据节点
     * @param tableNameLoadedFromStorage table name loaded from storage
     * @return 表名
     */
    private static String getTableName(final GenericSchemaBuilderMaterial material, final DatabaseType protocolType, final DataNode dataNode,
                                       final boolean tableNameLoadedFromStorage) {
        return tableNameLoadedFromStorage ? dataNode.getTableName() : normalizeTableName(material, protocolType, dataNode.getDataSourceName(), dataNode.getTableName());
    }
    
    /**
     * 处理 {@code normalizeTableName} 时使用 {@link IdentifierValue}.
     *
     * @param material material
     * @param protocolType 当前操作使用的数据库协议类型
     * @param dataSourceName 数据源名称
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private static String normalizeTableName(final GenericSchemaBuilderMaterial material, final DatabaseType protocolType, final String dataSourceName, final String tableName) {
        DatabaseType storageType = material.getStorageUnits().get(dataSourceName).getStorageType();
        return protocolType.equals(storageType) ? tableName : material.getIdentifierContext().normalizeStorage(IdentifierScope.TABLE, new IdentifierValue(tableName));
    }
    
    /**
     * 添加数据源表分组集合.
     *
     * @param dataSourceName 数据源名称
     * @param tableName 表名
     * @param dataSourceTableGroups 数据源表分组集合
     */
    private static void addDataSourceTableGroups(final String dataSourceName, final String tableName, final Map<String, Collection<String>> dataSourceTableGroups) {
        Collection<String> tables = dataSourceTableGroups.getOrDefault(dataSourceName, new LinkedList<>());
        tables.add(tableName);
        dataSourceTableGroups.putIfAbsent(dataSourceName, tables);
    }
}

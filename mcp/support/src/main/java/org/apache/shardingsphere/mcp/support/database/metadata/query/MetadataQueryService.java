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

package org.apache.shardingsphere.mcp.support.database.metadata.query;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.TableType;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereIndex;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.mcp.api.exception.MCPUnsupportedException;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapability;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapabilityProvider;
import org.apache.shardingsphere.mcp.support.database.capability.SupportedMCPMetadataObjectType;
import org.apache.shardingsphere.mcp.support.database.metadata.context.RequestScopedMetadataContext;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseProfile;
import org.apache.shardingsphere.mcp.support.database.metadata.model.MCPColumnMetadata;
import org.apache.shardingsphere.mcp.support.database.metadata.model.MCPSequenceMetadata;
import org.apache.shardingsphere.mcp.support.database.spi.MCPMetadataQueryFacade;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * MCP 服务中的{@code MetadataQueryService}，保存{@code databaseCapabilityProvider}、{@code metadataContext}。
 * Metadata query service.
 */
@RequiredArgsConstructor
public final class MetadataQueryService implements MCPMetadataQueryFacade {
    
    private final MCPDatabaseCapabilityProvider databaseCapabilityProvider;
    
    private final RequestScopedMetadataContext metadataContext;
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryDatabases} 定义的契约.
     */
    @Override
    public List<RuntimeDatabaseProfile> queryDatabases() {
        return databaseCapabilityProvider.getDatabaseProfiles().stream().sorted(Comparator.comparing(RuntimeDatabaseProfile::getDatabase)).toList();
    }
    
    /**
     * 取 {@code databaseCapabilityProvider.findDatabaseProfile} 的返回值作为本次调用结果.
     *
     * @see MCPMetadataQueryFacade#queryDatabase
     */
    @Override
    public Optional<RuntimeDatabaseProfile> queryDatabase(final String databaseName) {
        return databaseCapabilityProvider.findDatabaseProfile(databaseName);
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#querySchemas} 定义的契约.
     */
    @Override
    public List<ShardingSphereSchema> querySchemas(final String databaseName) {
        if (!isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.SCHEMA)) {
            return Collections.emptyList();
        }
        return metadataContext.loadSchemas(databaseName)
                .map(optional -> optional.stream().sorted(Comparator.comparing(ShardingSphereSchema::getName)).toList()).orElse(Collections.emptyList());
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#querySchema} 定义的契约.
     */
    @Override
    public Optional<ShardingSphereSchema> querySchema(final String databaseName, final String schemaName) {
        return isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.SCHEMA) ? findSchema(databaseName, schemaName) : Optional.empty();
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryTables} 定义的契约.
     */
    @Override
    public List<ShardingSphereTable> queryTables(final String databaseName, final String schemaName) {
        return queryTables(databaseName, schemaName, TableType.TABLE, SupportedMCPMetadataObjectType.TABLE);
    }
    
    /**
     * 满足 {@code !isSupportedMetadataObjectType(databaseName, objectType)}时返回 {@code Collections.emptyList()}.
     *
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @param type 类型
     * @param objectType 对象类型
     * @return 结果集合，元素类型为 {@code ShardingSphereTable}
     */
    private List<ShardingSphereTable> queryTables(final String databaseName, final String schemaName, final TableType type, final SupportedMCPMetadataObjectType objectType) {
        if (!isSupportedMetadataObjectType(databaseName, objectType)) {
            return Collections.emptyList();
        }
        return findSchema(databaseName, schemaName)
                .map(optional -> optional.getAllTables().stream().filter(each -> type == each.getType()).sorted(Comparator.comparing(ShardingSphereTable::getName)).toList())
                .orElse(Collections.emptyList());
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryTable} 定义的契约.
     */
    @Override
    public Optional<ShardingSphereTable> queryTable(final String databaseName, final String schemaName, final String tableName) {
        return findTable(queryTables(databaseName, schemaName), tableName);
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryViews} 定义的契约.
     */
    @Override
    public List<ShardingSphereTable> queryViews(final String databaseName, final String schemaName) {
        return queryTables(databaseName, schemaName, TableType.VIEW, SupportedMCPMetadataObjectType.VIEW);
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryView} 定义的契约.
     */
    @Override
    public Optional<ShardingSphereTable> queryView(final String databaseName, final String schemaName, final String viewName) {
        return findTable(queryViews(databaseName, schemaName), viewName);
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryTableColumns} 定义的契约.
     */
    @Override
    public List<MCPColumnMetadata> queryTableColumns(final String databaseName, final String schemaName, final String tableName) {
        if (!isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.COLUMN)) {
            return Collections.emptyList();
        }
        return queryTable(databaseName, schemaName, tableName).isEmpty()
                ? Collections.emptyList()
                : metadataContext.loadColumns(databaseName, schemaName, tableName).map(this::sortColumns).orElse(Collections.emptyList());
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryTableColumn} 定义的契约.
     */
    @Override
    public Optional<MCPColumnMetadata> queryTableColumn(final String databaseName, final String schemaName, final String tableName, final String columnName) {
        if (!isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.COLUMN)) {
            return Optional.empty();
        }
        return findColumn(queryTableColumns(databaseName, schemaName, tableName), columnName);
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryViewColumns} 定义的契约.
     */
    @Override
    public List<MCPColumnMetadata> queryViewColumns(final String databaseName, final String schemaName, final String viewName) {
        if (!isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.COLUMN)) {
            return Collections.emptyList();
        }
        return queryView(databaseName, schemaName, viewName).isEmpty()
                ? Collections.emptyList()
                : metadataContext.loadColumns(databaseName, schemaName, viewName).map(this::sortColumns).orElse(Collections.emptyList());
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#queryViewColumn} 定义的契约.
     */
    @Override
    public Optional<MCPColumnMetadata> queryViewColumn(final String databaseName, final String schemaName, final String viewName, final String columnName) {
        if (!isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.COLUMN)) {
            return Optional.empty();
        }
        return findColumn(queryViewColumns(databaseName, schemaName, viewName), columnName);
    }
    
    /**
     * 此方法实现 {@link MCPMetadataQueryFacade#querySchemaColumns} 定义的契约.
     */
    @Override
    public List<MCPColumnMetadata> querySchemaColumns(final String databaseName, final String schemaName) {
        if (!isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.COLUMN) || querySchema(databaseName, schemaName).isEmpty()) {
            return Collections.emptyList();
        }
        return metadataContext.loadSchemaColumns(databaseName, schemaName).map(this::sortColumns).orElse(Collections.emptyList());
    }
    
    private List<MCPColumnMetadata> sortColumns(final Collection<MCPColumnMetadata> columns) {
        return columns.stream().sorted(Comparator.comparing(MCPColumnMetadata::getRelationName)
                .thenComparing(MCPColumnMetadata::getName)).toList();
    }
    
    /**
     * 校验失败的分支使用 {@code MCPUnsupportedException} 说明失败原因.
     *
     * @see MCPMetadataQueryFacade#queryIndexes
     */
    @Override
    public List<ShardingSphereIndex> queryIndexes(final String databaseName, final String schemaName, final String tableName) {
        ShardingSpherePreconditions.checkState(isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.INDEX),
                () -> new MCPUnsupportedException("Index resources are not supported for the current database."));
        return queryTable(databaseName, schemaName, tableName).isEmpty()
                ? Collections.emptyList()
                : metadataContext.loadIndexes(databaseName, schemaName, tableName).map(this::sortIndexes).orElse(Collections.emptyList());
    }
    
    /**
     * 校验失败的分支使用 {@code MCPUnsupportedException} 说明失败原因.
     *
     * @see MCPMetadataQueryFacade#queryIndex
     */
    @Override
    public Optional<ShardingSphereIndex> queryIndex(final String databaseName, final String schemaName, final String tableName, final String indexName) {
        ShardingSpherePreconditions.checkState(isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.INDEX),
                () -> new MCPUnsupportedException("Index resources are not supported for the current database."));
        return findIndex(queryIndexes(databaseName, schemaName, tableName), indexName);
    }
    
    private List<ShardingSphereIndex> sortIndexes(final Collection<ShardingSphereIndex> indexes) {
        return indexes.stream().sorted(Comparator.comparing(ShardingSphereIndex::getName)).toList();
    }
    
    /**
     * 校验失败的分支使用 {@code MCPUnsupportedException} 说明失败原因.
     *
     * @see MCPMetadataQueryFacade#querySequences
     */
    @Override
    public List<MCPSequenceMetadata> querySequences(final String databaseName, final String schemaName) {
        ShardingSpherePreconditions.checkState(isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.SEQUENCE),
                () -> new MCPUnsupportedException("Sequence resources are not supported for the current database."));
        return metadataContext.loadSequences(databaseName, schemaName).map(this::sortSequences).orElse(Collections.emptyList());
    }
    
    /**
     * 校验失败的分支使用 {@code MCPUnsupportedException} 说明失败原因.
     *
     * @see MCPMetadataQueryFacade#querySequence
     */
    @Override
    public Optional<MCPSequenceMetadata> querySequence(final String databaseName, final String schemaName, final String sequenceName) {
        ShardingSpherePreconditions.checkState(isSupportedMetadataObjectType(databaseName, SupportedMCPMetadataObjectType.SEQUENCE),
                () -> new MCPUnsupportedException("Sequence resources are not supported for the current database."));
        return findSequence(querySequences(databaseName, schemaName), sequenceName);
    }
    
    private List<MCPSequenceMetadata> sortSequences(final Collection<MCPSequenceMetadata> sequences) {
        return sequences.stream().sorted(Comparator.comparing(MCPSequenceMetadata::getSequence)).toList();
    }
    
    /**
     * 查找Schema.
     *
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @return 本次调用返回的 {@code Optional<ShardingSphereSchema>}
     */
    private Optional<ShardingSphereSchema> findSchema(final String databaseName, final String schemaName) {
        return metadataContext.loadSchemas(databaseName).flatMap(optional -> optional.stream().filter(each -> schemaName.equals(each.getName())).findFirst());
    }
    
    /**
     * 查找表.
     *
     * @param tables 表集合
     * @param tableName 表名
     * @return 本次调用返回的 {@code Optional<ShardingSphereTable>}
     */
    private Optional<ShardingSphereTable> findTable(final Collection<ShardingSphereTable> tables, final String tableName) {
        return tables.stream().filter(each -> tableName.equals(each.getName())).findFirst();
    }
    
    /**
     * 查找列.
     *
     * @param columns 列集合
     * @param columnName 列名
     * @return 本次调用返回的 {@code Optional<MCPColumnMetadata>}
     */
    private Optional<MCPColumnMetadata> findColumn(final Collection<MCPColumnMetadata> columns, final String columnName) {
        return columns.stream().filter(each -> columnName.equals(each.getName())).findFirst();
    }
    
    /**
     * 查找索引.
     *
     * @param indexes 索引集合
     * @param indexName 索引名称
     * @return 本次调用返回的 {@code Optional<ShardingSphereIndex>}
     */
    private Optional<ShardingSphereIndex> findIndex(final Collection<ShardingSphereIndex> indexes, final String indexName) {
        return indexes.stream().filter(each -> indexName.equals(each.getName())).findFirst();
    }
    
    /**
     * 查找序列.
     *
     * @param sequences sequences
     * @param sequenceName 序列名称
     * @return 本次调用返回的 {@code Optional<MCPSequenceMetadata>}
     */
    private Optional<MCPSequenceMetadata> findSequence(final Collection<MCPSequenceMetadata> sequences, final String sequenceName) {
        return sequences.stream().filter(each -> sequenceName.equals(each.getSequence())).findFirst();
    }
    
    /**
     * 由 {@link #querySchemas} 和 {@link #querySchema} 复用该处理步骤.
     *
     * @see MCPMetadataQueryFacade#isSupportedMetadataObjectType
     */
    @Override
    public boolean isSupportedMetadataObjectType(final String databaseName, final SupportedMCPMetadataObjectType objectType) {
        Optional<MCPDatabaseCapability> databaseCapability = databaseCapabilityProvider.provide(databaseName);
        return databaseCapability.isPresent() && databaseCapability.get().getSupportedMetadataObjectTypes().contains(objectType);
    }
}

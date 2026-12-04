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

package org.apache.shardingsphere.mcp.core.tool.handler.metadata;

import org.apache.shardingsphere.mcp.support.database.capability.SupportedMCPMetadataObjectType;
import org.apache.shardingsphere.mcp.support.protocol.MCPPayloadFieldNames;
import org.apache.shardingsphere.mcp.support.protocol.MCPResourceHintUtils;
import org.apache.shardingsphere.mcp.support.resource.MCPUriPathSegmentUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 从 {@link #create} 可进入MCP 服务的处理逻辑.
 */
final class MetadataSearchResourceUriFactory {
    
    private static final String DATABASES_RESOURCE_URI = "shardingsphere://databases";
    
    MetadataResourceUris create(final String database, final String schema, final SupportedMCPMetadataObjectType objectType,
                                final String table, final String view, final String name) {
        return switch (objectType) {
            case DATABASE -> createDatabaseResourceUris(database);
            case SCHEMA -> createSchemaResourceUris(database, schema);
            case TABLE -> createTableResourceUris(database, schema, table);
            case VIEW -> createViewResourceUris(database, schema, view);
            case COLUMN -> createColumnResourceUris(database, schema, table, view, name);
            case INDEX -> createIndexResourceUris(database, schema, table, name);
            case STORAGE_UNIT -> createStorageUnitResourceUris(database, name);
            case SEQUENCE -> createSequenceResourceUris(database, schema, name);
            default -> notSafe("Metadata hit object type is not backed by a descriptor resource pattern.");
        };
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createDatabaseResourceUris(final String database) {
        if (!canUseInUri(database)) {
            return notSafe("Metadata hit does not include a database name safe for resource URI derivation.");
        }
        String databaseUri = createResourceUri(database);
        return derived(databaseUri, DATABASES_RESOURCE_URI, List.of(createResourceUri(database, "capabilities"), createResourceUri(database, "schemas")));
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param schema Schema
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createSchemaResourceUris(final String database, final String schema) {
        if (!canUseInUri(database, schema)) {
            return notSafe("Metadata hit does not include database and schema names safe for resource URI derivation.");
        }
        String schemaUri = createResourceUri(database, "schemas", schema);
        return derived(schemaUri, createResourceUri(database, "schemas"),
                List.of(createResourceUri(database, "schemas", schema, "tables"), createResourceUri(database, "schemas", schema, "views"),
                        createResourceUri(database, "schemas", schema, "sequences")));
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param schema Schema
     * @param table 表
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createTableResourceUris(final String database, final String schema, final String table) {
        if (!canUseInUri(database, schema, table)) {
            return notSafe("Metadata hit does not include database, schema, and table names safe for resource URI derivation.");
        }
        String tableUri = createResourceUri(database, "schemas", schema, "tables", table);
        return derived(tableUri, createResourceUri(database, "schemas", schema, "tables"),
                List.of(createResourceUri(database, "schemas", schema, "tables", table, "columns"), createResourceUri(database, "schemas", schema, "tables", table, "indexes")));
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param schema Schema
     * @param view view
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createViewResourceUris(final String database, final String schema, final String view) {
        if (!canUseInUri(database, schema, view)) {
            return notSafe("Metadata hit does not include database, schema, and view names safe for resource URI derivation.");
        }
        String viewUri = createResourceUri(database, "schemas", schema, "views", view);
        return derived(viewUri, createResourceUri(database, "schemas", schema, "views"), List.of(createResourceUri(database, "schemas", schema, "views", view, "columns")));
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param schema Schema
     * @param table 表
     * @param view view
     * @param column 列
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createColumnResourceUris(final String database, final String schema, final String table, final String view, final String column) {
        if (canUseInUri(database, schema, table, column)) {
            return derived(createResourceUri(database, "schemas", schema, "tables", table, "columns", column),
                    createResourceUri(database, "schemas", schema, "tables", table, "columns"), List.of());
        }
        if (canUseInUri(database, schema, view, column)) {
            return derived(createResourceUri(database, "schemas", schema, "views", view, "columns", column),
                    createResourceUri(database, "schemas", schema, "views", view, "columns"), List.of());
        }
        return notSafe("Metadata hit does not include database, schema, parent table or view, and column names safe for resource URI derivation.");
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param schema Schema
     * @param table 表
     * @param index 下标
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createIndexResourceUris(final String database, final String schema, final String table, final String index) {
        if (!canUseInUri(database, schema, table, index)) {
            return notSafe("Metadata hit does not include database, schema, table, and index names safe for resource URI derivation.");
        }
        return derived(createResourceUri(database, "schemas", schema, "tables", table, "indexes", index),
                createResourceUri(database, "schemas", schema, "tables", table, "indexes"), List.of());
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param schema Schema
     * @param sequence 序列
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createSequenceResourceUris(final String database, final String schema, final String sequence) {
        if (!canUseInUri(database, schema, sequence)) {
            return notSafe("Metadata hit does not include database, schema, and sequence names safe for resource URI derivation.");
        }
        return derived(createResourceUri(database, "schemas", schema, "sequences", sequence), createResourceUri(database, "schemas", schema, "sequences"), List.of());
    }
    
    /**
     * 上层入口见 {@link #create}.
     *
     * @param database 数据库
     * @param storageUnit 存储单元
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris createStorageUnitResourceUris(final String database, final String storageUnit) {
        if (!canUseInUri(database, storageUnit)) {
            return notSafe("Metadata hit does not include database and storage unit names safe for resource URI derivation.");
        }
        String storageUnitUri = createResourceUri(database, "storage-units", storageUnit);
        return derived(storageUnitUri, createResourceUri(database, "storage-units"), List.of(createResourceUri(database, "storage-units", storageUnit, "used-by-rules")));
    }
    
    private MetadataResourceUris derived(final String resourceUri, final String parentResourceUri, final List<String> nextResourceUris) {
        return new MetadataResourceUris(MCPResourceHintUtils.create(resourceUri, resolveResourceKind(resourceUri), "inspect_detail", "Read the matched metadata detail resource.",
                MCPPayloadFieldNames.RESOURCE),
                MCPResourceHintUtils.create(parentResourceUri, resolveResourceKind(parentResourceUri), "inspect_parent", "Read the parent metadata resource.",
                        MCPPayloadFieldNames.PARENT_RESOURCE),
                nextResourceUris.stream().map(each -> MCPResourceHintUtils.create(each, resolveResourceKind(each), "inspect_detail", "Read a child metadata resource.",
                        MCPPayloadFieldNames.NEXT_RESOURCES)).toList(),
                "derived", "");
    }
    
    /**
     * 创建 {@code MetadataResourceUris} 作为返回值.
     *
     * @param reason reason
     * @return {@code MetadataResourceUris} 类型的结果
     */
    private MetadataResourceUris notSafe(final String reason) {
        return new MetadataResourceUris(Map.of(), Map.of(), List.of(), "not_safe_to_derive", reason);
    }
    
    /**
     * 上层入口见 {@link #derived}.
     *
     * @param uri uri
     * @return {@code String} 类型的结果
     */
    private String resolveResourceKind(final String uri) {
        if (uri.contains("/columns")) {
            return "column";
        }
        if (uri.contains("/indexes")) {
            return "index";
        }
        if (uri.contains("/storage-units")) {
            return "storage-unit";
        }
        if (uri.contains("/tables")) {
            return "table";
        }
        if (uri.contains("/views")) {
            return "view";
        }
        if (uri.contains("/sequences")) {
            return "sequence";
        }
        return uri.contains("/schemas") ? "schema" : "database";
    }
    
    /**
     * 可从本类的 {@link #createDatabaseResourceUris} 跟入此方法.
     *
     * @param values 值集合
     * @return 条件满足时返回 true
     */
    private boolean canUseInUri(final String... values) {
        for (String each : values) {
            if (!canUsePathSegmentInUri(each)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 最终按 {@code null != value && !value.isBlank()} 判断.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean canUsePathSegmentInUri(final String value) {
        return null != value && !value.isBlank();
    }
    
    /**
     * 可从本类的 {@link #createDatabaseResourceUris} 跟入此方法.
     *
     * @param pathSegments 路径片段集合
     * @return {@code String} 类型的结果
     */
    private String createResourceUri(final String... pathSegments) {
        List<String> encodedSegments = new LinkedList<>();
        for (String each : pathSegments) {
            encodedSegments.add(MCPUriPathSegmentUtils.encodePathSegment(each));
        }
        return DATABASES_RESOURCE_URI + "/" + String.join("/", encodedSegments);
    }
    
    record MetadataResourceUris(Map<String, Object> resource, Map<String, Object> parentResource, List<Map<String, Object>> nextResources, String derivationStatus,
                                String derivationReason) {
    }
}

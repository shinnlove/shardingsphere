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

package org.apache.shardingsphere.infra.datanode;

import com.google.common.base.Objects;
import com.google.common.base.Splitter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.DefaultSchemaNameResolver;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.datanode.InvalidDataNodeFormatException;

import java.util.List;

/**
 * 由 {@link DataNodeUtils#buildDataNode} 构造。
 * Data node.
 */
@RequiredArgsConstructor
@Getter
@ToString
public final class DataNode {
    
    private static final String DELIMITER = ".";
    
    private static final String ASTERISK = "*";
    
    /** 数据源名称.  */
    private final String dataSourceName;
    
    private final String schemaName;
    
    private final String tableName;
    
    /**
     * 由 {@code segments.get(0)} 初始化 {@code dataSourceName}。
     * Constructs a data node with well-formatted string.
     *
     * @param dataNode 实际数据节点 string of data node. use {@code .} to split data source name and table name.
     */
    public DataNode(final String dataNode) {
        List<String> segments = parseDataNode(dataNode);
        boolean isIncludeSchema = 3 == segments.size();
        dataSourceName = segments.get(0);
        schemaName = isIncludeSchema ? segments.get(1) : null;
        tableName = segments.get(isIncludeSchema ? 2 : 1);
    }
    
    /**
     * Constructs a data node with well-formatted string.
     *
     * @param databaseName database name
     * @param databaseType database type
     * @param dataNode data node use {@code .} to split schema name and table name
     */
    public DataNode(final String databaseName, final DatabaseType databaseType, final String dataNode) {
        this(DefaultSchemaNameResolver.resolveProtocol(databaseType, databaseName),
                new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getSchemaOption(), dataNode);
    }
    
    /**
     * 由 {@code segments.get(0)} 初始化 {@code dataSourceName}.
     *
     * @param defaultSchemaName 默认Schema 名称
     * @param schemaOption Schema选项
     * @param dataNode 实际数据节点
     */
    private DataNode(final String defaultSchemaName, final DialectSchemaOption schemaOption, final String dataNode) {
        ShardingSpherePreconditions.checkState(dataNode.contains(DELIMITER), () -> new InvalidDataNodeFormatException(dataNode));
        boolean canContainSchema = schemaOption.isSchemaAvailable() && !hasInvalidDelimiterStructure(dataNode);
        List<String> segments = canContainSchema ? Splitter.on(DELIMITER).splitToList(dataNode) : Splitter.on(DELIMITER).limit(2).splitToList(dataNode);
        boolean containsSchema = canContainSchema && 3 == segments.size() && areSegmentsValid(segments);
        dataSourceName = segments.get(0);
        schemaName = getSchemaName(schemaOption, containsSchema, segments, defaultSchemaName);
        tableName = getTableName(dataNode, containsSchema, segments);
    }
    
    /**
     * 创建包含默认Schema 名称。构造过程使用 {@link DataNode}。
     * Create a data node with resolved default schema name.
     *
     * @param defaultSchemaName 默认Schema 名称 (resolved default schema name)
     * @param databaseType 数据库方言类型 (database type)
     * @param dataNode 实际数据节点 data node use {@code .} to split schema name and table name
     * @return created data node
     */
    public static DataNode createWithDefaultSchemaName(final String defaultSchemaName, final DatabaseType databaseType, final String dataNode) {
        return new DataNode(defaultSchemaName, new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getSchemaOption(), dataNode);
    }
    
    /**
     * 取得Schema名.
     *
     * @param schemaOption Schema选项
     * @param containsSchema contains schema
     * @param segments 片段集合
     * @param defaultSchemaName 默认Schema 名称
     * @return Schema名
     */
    private String getSchemaName(final DialectSchemaOption schemaOption, final boolean containsSchema, final List<String> segments, final String defaultSchemaName) {
        return schemaOption.getDefaultSchema().map(optional -> containsSchema ? segments.get(1) : ASTERISK).orElse(defaultSchemaName);
    }
    
    /**
     * 取得表名.
     *
     * @param dataNode 实际数据节点
     * @param containsSchema contains schema
     * @param segments 片段集合
     * @return 表名
     */
    private String getTableName(final String dataNode, final boolean containsSchema, final List<String> segments) {
        if (2 == segments.size()) {
            return segments.get(1);
        }
        return containsSchema ? segments.get(2) : dataNode.substring(dataNode.indexOf(DELIMITER) + 1);
    }
    
    private boolean hasInvalidDelimiterStructure(final String dataNodeStr) {
        return !dataNodeStr.contains(DELIMITER) || hasLeadingOrTrailingDelimiter(dataNodeStr) || hasConsecutiveDelimiters(dataNodeStr) || hasWhitespaceAroundDelimiters(dataNodeStr);
    }
    
    /**
     * 最终按 {@code dataNodeStr.startsWith(DELIMITER) || dataNodeStr.endsWith(DELIMITER)} 判断.
     *
     * @param dataNodeStr data node str
     * @return 条件满足时返回 true
     */
    private boolean hasLeadingOrTrailingDelimiter(final String dataNodeStr) {
        return dataNodeStr.startsWith(DELIMITER) || dataNodeStr.endsWith(DELIMITER);
    }
    
    /**
     * 取 {@code dataNodeStr.contains} 的返回值作为本次调用结果.
     *
     * @param dataNodeStr data node str
     * @return 条件满足时返回 true
     */
    private boolean hasConsecutiveDelimiters(final String dataNodeStr) {
        return dataNodeStr.contains(DELIMITER + DELIMITER);
    }
    
    private boolean hasWhitespaceAroundDelimiters(final String dataNodeStr) {
        return dataNodeStr.contains(" " + DELIMITER) || dataNodeStr.contains(DELIMITER + " ");
    }
    
    /**
     * 最终按 {@code segments.stream().noneMatch(each -> each.trim().isEmpty())} 判断.
     *
     * @param segments 片段集合
     * @return 条件满足时返回 true
     */
    private boolean areSegmentsValid(final List<String> segments) {
        return segments.stream().noneMatch(each -> each.trim().isEmpty());
    }
    
    /**
     * 拆分并校验数据节点文本，保留两个或三个有效片段。分隔符结构或片段不合法时抛出格式异常.
     *
     * @param dataNode 实际数据节点
     * @return 结果
     */
    private List<String> parseDataNode(final String dataNode) {
        ShardingSpherePreconditions.checkState(!hasInvalidDelimiterStructure(dataNode), () -> new InvalidDataNodeFormatException(dataNode));
        List<String> result = Splitter.on(DELIMITER).splitToList(dataNode);
        ShardingSpherePreconditions.checkState((2 == result.size() || 3 == result.size()) && areSegmentsValid(result), () -> new InvalidDataNodeFormatException(dataNode));
        return result;
    }
    
    /**
     * Format data node as string with schema.
     *
     * @return formatted data node
     */
    public String format() {
        return null == schemaName ? formatWithoutSchema() : formatWithSchema();
    }
    
    /**
     * Format data node as string.
     *
     * @param databaseType database type
     * @return formatted data node
     */
    public String format(final DatabaseType databaseType) {
        return shouldIncludeSchema(databaseType) ? formatWithSchema() : formatWithoutSchema();
    }
    
    private boolean shouldIncludeSchema(final DatabaseType databaseType) {
        return null != schemaName && new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getSchemaOption().getDefaultSchema().isPresent();
    }
    
    /**
     * 取 {@code String.join} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    private String formatWithSchema() {
        return String.join(DELIMITER, dataSourceName, schemaName, tableName);
    }
    
    /**
     * 取 {@code String.join} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    private String formatWithoutSchema() {
        return String.join(DELIMITER, dataSourceName, tableName);
    }
    
    /**
     * 满足 {@code this == object}时返回 {@code true}.
     */
    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (null == object || getClass() != object.getClass()) {
            return false;
        }
        DataNode dataNode = (DataNode) object;
        return Objects.equal(dataSourceName, dataNode.dataSourceName) && Objects.equal(tableName, dataNode.tableName) && Objects.equal(schemaName, dataNode.schemaName);
    }
    
    /**
     * 取 {@code Objects.hashCode} 的返回值作为本次调用结果.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(dataSourceName, tableName, schemaName);
    }
}

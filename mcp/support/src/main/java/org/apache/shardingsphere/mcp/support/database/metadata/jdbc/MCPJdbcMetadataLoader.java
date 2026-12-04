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

package org.apache.shardingsphere.mcp.support.database.metadata.jdbc;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.TableType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaSemantics;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereIndex;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseDialect;
import org.apache.shardingsphere.mcp.support.database.metadata.model.MCPColumnMetadata;
import org.apache.shardingsphere.mcp.support.database.metadata.model.MCPColumnMetadata.Nullability;
import org.apache.shardingsphere.mcp.support.database.metadata.model.MCPMetadataSnapshot;
import org.apache.shardingsphere.mcp.support.database.metadata.model.MCPSequenceMetadata;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;

/**
 * 从 {@link #load} 可进入MCP 服务的处理逻辑。
 * MCP JDBC metadata loader.
 */
public final class MCPJdbcMetadataLoader {
    
    /**
     * Load database metadata.
     *
     * @param databaseName database name
     * @param runtimeDatabaseConfig runtime database configuration
     * @param databaseProfile runtime database profile
     * @return database metadata snapshot
     * @throws RuntimeDatabaseConnectionException when metadata loading fails
     */
    public MCPMetadataSnapshot load(final String databaseName, final RuntimeDatabaseConfiguration runtimeDatabaseConfig, final RuntimeDatabaseProfile databaseProfile) {
        try (Connection connection = runtimeDatabaseConfig.openConnection(databaseName)) {
            return loadMetadata(databaseName, databaseProfile, connection, connection.getMetaData());
        } catch (final SQLException ex) {
            throw RuntimeDatabaseConnectionException.connectionFailed(databaseName, databaseProfile.getDatabaseType(), ex);
        }
    }
    
    /**
     * 加载各列。
     * Load columns for one relation.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param runtimeDatabaseConfig runtime database configuration
     * @param databaseProfile runtime database profile
     * @param schemaName Schema 名称 (schema name)
     * @param relationName table or view name
     * @return column metadata
     * @throws RuntimeDatabaseConnectionException when metadata loading fails
     */
    public List<MCPColumnMetadata> loadColumns(final String databaseName, final RuntimeDatabaseConfiguration runtimeDatabaseConfig,
                                               final RuntimeDatabaseProfile databaseProfile, final String schemaName, final String relationName) {
        try (Connection connection = runtimeDatabaseConfig.openConnection(databaseName)) {
            DatabaseMetaData databaseMetaData = connection.getMetaData();
            return loadColumnMetadata(connection, databaseMetaData, databaseProfile, schemaName, escapePattern(databaseMetaData, relationName));
        } catch (final SQLException ex) {
            throw RuntimeDatabaseConnectionException.connectionFailed(databaseName, databaseProfile.getDatabaseType(), ex);
        }
    }
    
    /**
     * 加载Schema各列。
     * Load all columns in one schema.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param runtimeDatabaseConfig runtime database configuration
     * @param databaseProfile runtime database profile
     * @param schemaName Schema 名称 (schema name)
     * @return column metadata
     * @throws RuntimeDatabaseConnectionException when metadata loading fails
     */
    public List<MCPColumnMetadata> loadSchemaColumns(final String databaseName, final RuntimeDatabaseConfiguration runtimeDatabaseConfig,
                                                     final RuntimeDatabaseProfile databaseProfile, final String schemaName) {
        try (Connection connection = runtimeDatabaseConfig.openConnection(databaseName)) {
            return loadColumnMetadata(connection, connection.getMetaData(), databaseProfile, schemaName, "%");
        } catch (final SQLException ex) {
            throw RuntimeDatabaseConnectionException.connectionFailed(databaseName, databaseProfile.getDatabaseType(), ex);
        }
    }
    
    /**
     * 加载索引集合。
     * Load indexes for one table.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param runtimeDatabaseConfig runtime database configuration
     * @param databaseProfile runtime database profile
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @return index metadata
     * @throws RuntimeDatabaseConnectionException when metadata loading fails
     */
    public List<ShardingSphereIndex> loadIndexes(final String databaseName, final RuntimeDatabaseConfiguration runtimeDatabaseConfig,
                                                 final RuntimeDatabaseProfile databaseProfile, final String schemaName, final String tableName) {
        try (Connection connection = runtimeDatabaseConfig.openConnection(databaseName)) {
            return loadIndexMetadata(connection, connection.getMetaData(), databaseProfile, schemaName, tableName);
        } catch (final SQLException ex) {
            throw RuntimeDatabaseConnectionException.connectionFailed(databaseName, databaseProfile.getDatabaseType(), ex);
        }
    }
    
    /**
     * 加载元数据.
     *
     * @param databaseName 逻辑数据库名称
     * @param databaseProfile database profile
     * @param connection 数据库连接
     * @param databaseMetaData 数据库元数据
     * @return {@code MCPMetadataSnapshot} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private MCPMetadataSnapshot loadMetadata(final String databaseName, final RuntimeDatabaseProfile databaseProfile,
                                             final Connection connection, final DatabaseMetaData databaseMetaData) throws SQLException {
        DatabaseType protocolType = TypedSPILoader.getService(DatabaseType.class, databaseProfile.getDatabaseType());
        MCPDatabaseDialect databaseDialect = MCPDatabaseDialect.of(databaseProfile.getDatabaseType());
        DialectSchemaSemantics defaultSchemaSemantics = databaseDialect.getDefaultSchemaSemantics();
        DatabaseMetadataAccumulator accumulator = new DatabaseMetadataAccumulator(databaseName, protocolType);
        loadTables(databaseName, defaultSchemaSemantics, databaseDialect, accumulator, databaseMetaData);
        loadViews(databaseName, defaultSchemaSemantics, databaseDialect, accumulator, databaseMetaData);
        loadSequences(databaseName, defaultSchemaSemantics, databaseDialect, accumulator, connection);
        return accumulator.build();
    }
    
    /**
     * 加载表集合.
     *
     * @param databaseName 逻辑数据库名称
     * @param defaultSchemaSemantics default schema semantics
     * @param databaseDialect database dialect
     * @param accumulator accumulator
     * @param databaseMetaData 数据库元数据
     * @throws SQLException 处理过程中抛出此异常
     */
    private void loadTables(final String databaseName, final DialectSchemaSemantics defaultSchemaSemantics, final MCPDatabaseDialect databaseDialect,
                            final DatabaseMetadataAccumulator accumulator, final DatabaseMetaData databaseMetaData) throws SQLException {
        try (ResultSet tables = databaseMetaData.getTables(null, null, "%", new String[]{"TABLE"})) {
            while (tables.next()) {
                String schemaName = Objects.toString(tables.getString("TABLE_SCHEM"), "").trim();
                String catalogName = Objects.toString(tables.getString("TABLE_CAT"), "").trim();
                if (databaseDialect.isSystemSchema(schemaName, catalogName, defaultSchemaSemantics)) {
                    continue;
                }
                String tableName = Objects.toString(tables.getString("TABLE_NAME"), "").trim();
                if (tableName.isEmpty()) {
                    continue;
                }
                accumulator.getSchemaAccumulator(normalizeSchemaName(databaseName, defaultSchemaSemantics, schemaName)).addRelation(tableName, TableType.TABLE);
            }
        }
    }
    
    private void loadViews(final String databaseName, final DialectSchemaSemantics defaultSchemaSemantics, final MCPDatabaseDialect databaseDialect,
                           final DatabaseMetadataAccumulator accumulator, final DatabaseMetaData databaseMetaData) throws SQLException {
        try (ResultSet views = databaseMetaData.getTables(null, null, "%", new String[]{"VIEW"})) {
            while (views.next()) {
                String schemaName = Objects.toString(views.getString("TABLE_SCHEM"), "").trim();
                String catalogName = Objects.toString(views.getString("TABLE_CAT"), "").trim();
                if (databaseDialect.isSystemSchema(schemaName, catalogName, defaultSchemaSemantics)) {
                    continue;
                }
                String viewName = Objects.toString(views.getString("TABLE_NAME"), "").trim();
                if (viewName.isEmpty()) {
                    continue;
                }
                accumulator.getSchemaAccumulator(normalizeSchemaName(databaseName, defaultSchemaSemantics, schemaName)).addRelation(viewName, TableType.VIEW);
            }
        }
    }
    
    /**
     * {@code sequenceQuery}为空时提前结束本次处理.
     *
     * @param databaseName 逻辑数据库名称
     * @param defaultSchemaSemantics default schema semantics
     * @param databaseDialect database dialect
     * @param accumulator accumulator
     * @param connection 数据库连接
     * @throws SQLException 处理过程中抛出此异常
     */
    private void loadSequences(final String databaseName, final DialectSchemaSemantics defaultSchemaSemantics, final MCPDatabaseDialect databaseDialect,
                               final DatabaseMetadataAccumulator accumulator, final Connection connection) throws SQLException {
        Optional<String> sequenceQuery = databaseDialect.getSequenceQuery();
        if (sequenceQuery.isEmpty()) {
            return;
        }
        try (Statement statement = connection.createStatement(); ResultSet sequences = statement.executeQuery(sequenceQuery.get())) {
            while (sequences.next()) {
                String schemaName = Objects.toString(sequences.getString("SEQUENCE_SCHEMA"), "").trim();
                if (databaseDialect.isSystemSchema(schemaName)) {
                    continue;
                }
                String sequenceName = Objects.toString(sequences.getString("SEQUENCE_NAME"), "");
                if (!sequenceName.isEmpty()) {
                    accumulator.getSchemaAccumulator(normalizeSchemaName(databaseName, defaultSchemaSemantics, schemaName)).addSequence(sequenceName);
                }
            }
        }
    }
    
    /**
     * 加载列元数据.
     *
     * @param connection 数据库连接
     * @param databaseMetaData 数据库元数据
     * @param databaseProfile database profile
     * @param schemaName Schema 名称
     * @param relationNamePattern relation name pattern
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<MCPColumnMetadata> loadColumnMetadata(final Connection connection, final DatabaseMetaData databaseMetaData, final RuntimeDatabaseProfile databaseProfile,
                                                       final String schemaName, final String relationNamePattern) throws SQLException {
        DialectSchemaSemantics schemaSemantics = MCPDatabaseDialect.of(databaseProfile.getDatabaseType()).getDefaultSchemaSemantics();
        String catalogName = DialectSchemaSemantics.DATABASE_AS_SCHEMA == schemaSemantics ? resolveCatalogName(connection, schemaName) : null;
        String schemaNamePattern = DialectSchemaSemantics.NATIVE_SCHEMA == schemaSemantics ? escapePattern(databaseMetaData, schemaName) : null;
        List<MCPColumnMetadata> result = queryColumnMetadata(databaseMetaData, catalogName, schemaNamePattern, relationNamePattern);
        if (result.isEmpty() && null != catalogName) {
            result = queryColumnMetadata(databaseMetaData, null, schemaNamePattern, relationNamePattern);
        }
        result.sort(Comparator.comparing(MCPColumnMetadata::getRelationName)
                .thenComparingInt(MCPColumnMetadata::getOrdinalPosition).thenComparing(MCPColumnMetadata::getName));
        return result;
    }
    
    /**
     * 处理 {@code queryColumnMetadata} 时使用 {@link MCPColumnMetadata}.
     *
     * @param databaseMetaData 数据库元数据
     * @param catalogName catalog name
     * @param schemaNamePattern Schema 名称匹配模式
     * @param relationNamePattern relation name pattern
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<MCPColumnMetadata> queryColumnMetadata(final DatabaseMetaData databaseMetaData, final String catalogName,
                                                        final String schemaNamePattern, final String relationNamePattern) throws SQLException {
        List<MCPColumnMetadata> result = new LinkedList<>();
        try (ResultSet columns = databaseMetaData.getColumns(catalogName, schemaNamePattern, relationNamePattern, "%")) {
            while (columns.next()) {
                String columnName = Objects.toString(columns.getString("COLUMN_NAME"), "").trim();
                if (!columnName.isEmpty()) {
                    result.add(new MCPColumnMetadata(
                            Objects.toString(columns.getString("TABLE_NAME"), "").trim(), columnName, columns.getInt("ORDINAL_POSITION"),
                            columns.getInt("DATA_TYPE"), Objects.toString(columns.getString("TYPE_NAME"), "").trim(),
                            Nullability.fromJdbcValue(columns.getInt("NULLABLE"))));
                }
            }
        }
        return result;
    }
    
    /**
     * 加载索引元数据.
     *
     * @param connection 数据库连接
     * @param databaseMetaData 数据库元数据
     * @param databaseProfile database profile
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @return 结果集合，元素类型为 {@code ShardingSphereIndex}
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<ShardingSphereIndex> loadIndexMetadata(final Connection connection, final DatabaseMetaData databaseMetaData, final RuntimeDatabaseProfile databaseProfile,
                                                        final String schemaName, final String tableName) throws SQLException {
        Map<String, IndexMetadataAccumulator> result = new LinkedHashMap<>(16, 1F);
        DialectSchemaSemantics schemaSemantics = MCPDatabaseDialect.of(databaseProfile.getDatabaseType()).getDefaultSchemaSemantics();
        String catalogName = DialectSchemaSemantics.DATABASE_AS_SCHEMA == schemaSemantics ? resolveCatalogName(connection, schemaName) : null;
        String jdbcSchemaName = DialectSchemaSemantics.NATIVE_SCHEMA == schemaSemantics ? trimToNull(schemaName) : null;
        try (ResultSet indexes = databaseMetaData.getIndexInfo(catalogName, jdbcSchemaName, tableName, false, false)) {
            while (indexes.next()) {
                String indexName = Objects.toString(indexes.getString("INDEX_NAME"), "").trim();
                if (indexName.isEmpty() || DatabaseMetaData.tableIndexStatistic == indexes.getShort("TYPE")) {
                    continue;
                }
                boolean unique = !indexes.getBoolean("NON_UNIQUE");
                IndexMetadataAccumulator accumulator = result.computeIfAbsent(indexName, ignored -> new IndexMetadataAccumulator(unique));
                accumulator.addColumn(indexes.getInt("ORDINAL_POSITION"), Objects.toString(indexes.getString("COLUMN_NAME"), "").trim());
            }
        } catch (final SQLFeatureNotSupportedException ignored) {
            return Collections.emptyList();
        }
        return result.entrySet().stream().map(each -> each.getValue().build(each.getKey())).toList();
    }
    
    /**
     * 由 {@link #loadColumnMetadata} 和 {@link #loadIndexMetadata} 复用该处理步骤.
     *
     * @param connection 数据库连接
     * @param schemaName Schema 名称
     * @return {@code String} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private String resolveCatalogName(final Connection connection, final String schemaName) throws SQLException {
        String result = trimToNull(connection.getCatalog());
        return null == result ? trimToNull(schemaName) : result;
    }
    
    /**
     * 结果为空时返回 {@code null}.
     *
     * @param databaseMetaData 数据库元数据
     * @param value 值
     * @return {@code String} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private String escapePattern(final DatabaseMetaData databaseMetaData, final String value) throws SQLException {
        String result = Objects.toString(value, "").trim();
        if (result.isEmpty()) {
            return null;
        }
        String escape = Objects.toString(databaseMetaData.getSearchStringEscape(), "");
        if (escape.isEmpty()) {
            return result;
        }
        return result.replace(escape, escape + escape).replace("%", escape + "%").replace("_", escape + "_");
    }
    
    private String trimToNull(final String value) {
        String result = Objects.toString(value, "").trim();
        return result.isEmpty() ? null : result;
    }
    
    /**
     * 结果非空时返回 {@code result}.
     *
     * @param databaseName 逻辑数据库名称
     * @param defaultSchemaSemantics default schema semantics
     * @param schemaName Schema 名称
     * @return {@code String} 类型的结果
     */
    private String normalizeSchemaName(final String databaseName, final DialectSchemaSemantics defaultSchemaSemantics, final String schemaName) {
        String result = Objects.toString(schemaName, "").trim();
        if (!result.isEmpty()) {
            return result;
        }
        return DialectSchemaSemantics.DATABASE_AS_SCHEMA == defaultSchemaSemantics ? databaseName : result;
    }
    
    /**
     * MCP 服务中的{@code DatabaseMetadataAccumulator}，保存数据库、对外使用的数据库协议类型、{@code schemaAccumulators}.
     */
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private static final class DatabaseMetadataAccumulator {
        
        private final String database;
        
        private final DatabaseType protocolType;
        
        private final Map<String, SchemaMetadataAccumulator> schemaAccumulators = new LinkedHashMap<>(16, 1F);
        
        private SchemaMetadataAccumulator getSchemaAccumulator(final String schema) {
            SchemaMetadataAccumulator result = schemaAccumulators.get(schema);
            if (null == result) {
                result = new SchemaMetadataAccumulator(database, schema, protocolType);
                schemaAccumulators.put(schema, result);
            }
            return result;
        }
        
        /**
         * 可在本方法内定位到 {@link MCPMetadataSnapshot} 的构造表达式.
         *
         * @return {@code MCPMetadataSnapshot} 类型的结果
         */
        private MCPMetadataSnapshot build() {
            List<ShardingSphereSchema> schemas = new LinkedList<>();
            Map<String, Collection<MCPSequenceMetadata>> sequences = new LinkedHashMap<>(schemaAccumulators.size(), 1F);
            for (SchemaMetadataAccumulator each : schemaAccumulators.values()) {
                schemas.add(each.buildSchema());
                sequences.put(each.schema, new LinkedList<>(each.sequences.values()));
            }
            return new MCPMetadataSnapshot(schemas, sequences);
        }
    }
    
    /**
     * MCP 服务中的{@code SchemaMetadataAccumulator}，保存数据库、Schema、对外使用的数据库协议类型.
     */
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private static final class SchemaMetadataAccumulator {
        
        private final String database;
        
        private final String schema;
        
        private final DatabaseType protocolType;
        
        private final Map<String, ShardingSphereTable> relations = new LinkedHashMap<>(16, 1F);
        
        private final Map<String, MCPSequenceMetadata> sequences = new LinkedHashMap<>(16, 1F);
        
        /**
         * 将调用交给 {@code relations.putIfAbsent}.
         *
         * @param name 名称
         * @param type 类型
         */
        private void addRelation(final String name, final TableType type) {
            relations.putIfAbsent(name, new ShardingSphereTable(name, Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), type));
        }
        
        /**
         * 将调用交给 {@code sequences.putIfAbsent}.
         *
         * @param sequence 序列
         */
        private void addSequence(final String sequence) {
            sequences.putIfAbsent(sequence, new MCPSequenceMetadata(database, schema, sequence));
        }
        
        /**
         * 创建 {@link ShardingSphereSchema} 作为返回值.
         *
         * @return {@code ShardingSphereSchema} 类型的结果
         */
        private ShardingSphereSchema buildSchema() {
            return new ShardingSphereSchema(schema, protocolType, relations.values(), Collections.emptyList());
        }
    }
    
    /**
     * MCP 服务中的{@code IndexMetadataAccumulator}，保存{@code unique}、列集合.
     */
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private static final class IndexMetadataAccumulator {
        
        private final boolean unique;
        
        private final Map<Integer, String> columns = new LinkedHashMap<>(4, 1F);
        
        /**
         * 添加列.
         *
         * @param ordinalPosition ordinal position
         * @param columnName 列名
         */
        private void addColumn(final int ordinalPosition, final String columnName) {
            if (!columnName.isEmpty()) {
                columns.putIfAbsent(ordinalPosition, columnName);
            }
        }
        
        /**
         * 创建 {@link ShardingSphereIndex} 作为返回值.
         *
         * @param name 名称
         * @return {@code ShardingSphereIndex} 类型的结果
         */
        private ShardingSphereIndex build(final String name) {
            return new ShardingSphereIndex(name, columns.entrySet().stream().sorted(Entry.comparingByKey()).map(Entry::getValue).toList(), unique);
        }
    }
}

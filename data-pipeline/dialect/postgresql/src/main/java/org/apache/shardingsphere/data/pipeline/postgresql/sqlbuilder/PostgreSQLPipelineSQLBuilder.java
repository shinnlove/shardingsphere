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

package org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.Interval;
import org.apache.shardingsphere.data.pipeline.core.ingest.record.Column;
import org.apache.shardingsphere.data.pipeline.core.ingest.record.DataRecord;
import org.apache.shardingsphere.data.pipeline.core.sqlbuilder.dialect.DialectPipelineSQLBuilder;
import org.apache.shardingsphere.data.pipeline.core.sqlbuilder.segment.PipelineSQLSegmentBuilder;
import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.ddl.column.PostgreSQLColumnPropertiesAppender;
import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.ddl.constraints.PostgreSQLConstraintsPropertiesAppender;
import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.ddl.index.PostgreSQLIndexSQLGenerator;
import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.ddl.table.PostgreSQLTablePropertiesLoader;
import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.template.PostgreSQLPipelineFreemarkerManager;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementLexer;
import org.apache.shardingsphere.sql.parser.engine.postgresql.parser.PostgreSQLLexer;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 通过 {@link DialectPipelineSQLBuilder} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "PostgreSQL"}。
 * PostgreSQL pipeline SQL builder.
 */
public final class PostgreSQLPipelineSQLBuilder implements DialectPipelineSQLBuilder {
    
    /**
     * 构建创建SchemaSQL.
     *
     * @see DialectPipelineSQLBuilder#buildCreateSchemaSQL
     */
    @Override
    public Optional<String> buildCreateSchemaSQL(final String schemaName) {
        return Optional.of(String.format("CREATE SCHEMA IF NOT EXISTS %s", schemaName));
    }
    
    /**
     * 满足 {@code dataRecord.getUniqueKeyValue().isEmpty()}时返回 {@code Optional.empty()}.
     *
     * @see DialectPipelineSQLBuilder#buildInsertOnDuplicateClause
     */
    @Override
    public Optional<String> buildInsertOnDuplicateClause(final DataRecord dataRecord, final PipelineSQLSegmentBuilder sqlSegmentBuilder) {
        // TODO without unique key, job has been interrupted, which may lead to data duplication
        if (dataRecord.getUniqueKeyValue().isEmpty()) {
            return Optional.empty();
        }
        StringBuilder result = new StringBuilder("ON CONFLICT (");
        result.append(dataRecord.getColumns().stream().filter(Column::isUniqueKey).map(each -> sqlSegmentBuilder.getEscapedIdentifier(IdentifierScope.COLUMN, each.getName()))
                .collect(Collectors.joining(",")));
        result.append(") DO UPDATE SET ");
        result.append(dataRecord.getColumns().stream()
                .filter(each -> !each.isUniqueKey())
                .map(each -> sqlSegmentBuilder.getEscapedIdentifier(IdentifierScope.COLUMN, each.getName()) + "=EXCLUDED."
                        + sqlSegmentBuilder.getEscapedIdentifier(IdentifierScope.COLUMN, each.getName()))
                .collect(Collectors.joining(",")));
        return Optional.of(result.toString());
    }
    
    /**
     * 取 {@code String.format} 的返回值作为本次调用结果.
     *
     * @see DialectPipelineSQLBuilder#buildCheckEmptyTableSQL
     */
    @Override
    public String buildCheckEmptyTableSQL(final String qualifiedTableName) {
        return String.format("SELECT * FROM %s LIMIT 1", qualifiedTableName);
    }
    
    /**
     * 此方法实现 {@link DialectPipelineSQLBuilder#buildEstimatedCountSQL} 定义的契约.
     */
    @Override
    public Optional<String> buildEstimatedCountSQL(final String catalogName, final String qualifiedTableName) {
        return Optional.of(String.format("SELECT reltuples::integer FROM pg_class WHERE oid='%s'::regclass::oid;", qualifiedTableName));
    }
    
    // TODO support partitions etc. If user use partition table, after sharding, the partition definition will not be needed. So we need to remove it after supported.
    /**
     * 此方法实现 {@link DialectPipelineSQLBuilder#buildCRC32SQL} 定义的契约.
     */
    @Override
    public Optional<String> buildCRC32SQL(final String qualifiedTableName, final String columnName) {
        return Optional.of(String.format("SELECT pg_catalog.pg_checksum_table('%s', true)", qualifiedTableName));
    }
    
    /**
     * 此方法实现 {@link DialectPipelineSQLBuilder#buildSplitByUniqueKeyRangedSubqueryClause} 定义的契约.
     */
    @Override
    public String buildSplitByUniqueKeyRangedSubqueryClause(final String qualifiedTableName, final String uniqueKey, final boolean hasLowerBound) {
        return hasLowerBound
                ? String.format("SELECT %s FROM %s WHERE %s>? ORDER BY %s LIMIT ?", uniqueKey, qualifiedTableName, uniqueKey, uniqueKey)
                : String.format("SELECT %s FROM %s ORDER BY %s LIMIT ?", uniqueKey, qualifiedTableName, uniqueKey);
    }
    
    /**
     * 此方法实现 {@link DialectPipelineSQLBuilder#buildCreateTableSQLs} 定义的契约.
     */
    @Override
    public Collection<String> buildCreateTableSQLs(final DataSource dataSource, final String schemaName, final String tableName) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            int majorVersion = connection.getMetaData().getDatabaseMajorVersion();
            int minorVersion = connection.getMetaData().getDatabaseMinorVersion();
            Map<String, Object> materials = loadMaterials(tableName, schemaName, connection, majorVersion, minorVersion);
            String tableSQL = generateCreateTableSQL(majorVersion, minorVersion, materials);
            String indexSQL = generateCreateIndexSQL(connection, majorVersion, minorVersion, materials);
            return splitStatements(tableSQL + System.lineSeparator() + indexSQL);
        }
    }
    
    /**
     * 处理 {@code loadMaterials} 时使用 {@link PostgreSQLTablePropertiesLoader}、{@link PostgreSQLColumnPropertiesAppender}.
     *
     * @param tableName 表名
     * @param schemaName Schema 名称
     * @param connection 数据库连接
     * @param majorVersion major version
     * @param minorVersion minor version
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private Map<String, Object> loadMaterials(final String tableName, final String schemaName, final Connection connection, final int majorVersion, final int minorVersion) throws SQLException {
        Map<String, Object> result = new PostgreSQLTablePropertiesLoader(connection, tableName, schemaName, majorVersion, minorVersion).load();
        new PostgreSQLColumnPropertiesAppender(connection, majorVersion, minorVersion).append(result);
        new PostgreSQLConstraintsPropertiesAppender(connection, majorVersion, minorVersion).append(result);
        formatColumns(result);
        return result;
    }
    
    /**
     * 生成创建表SQL.
     *
     * @param majorVersion major version
     * @param minorVersion minor version
     * @param materials materials
     * @return {@code String} 类型的结果
     */
    private String generateCreateTableSQL(final int majorVersion, final int minorVersion, final Map<String, Object> materials) {
        return PostgreSQLPipelineFreemarkerManager.getSQLByVersion(materials, "component/table/%s/create.ftl", majorVersion, minorVersion).trim();
    }
    
    /**
     * 从新建的 {@link PostgreSQLIndexSQLGenerator} 开始计算，返回表达式最终取 {@code generate} 的结果，类型为 {@code String}.
     *
     * @param connection 数据库连接
     * @param majorVersion major version
     * @param minorVersion minor version
     * @param materials materials
     * @return {@code String} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private String generateCreateIndexSQL(final Connection connection, final int majorVersion, final int minorVersion, final Map<String, Object> materials) throws SQLException {
        return new PostgreSQLIndexSQLGenerator(connection, majorVersion, minorVersion).generate(materials);
    }
    
    /**
     * 处理 {@code splitStatements} 时使用 {@link PostgreSQLLexer}.
     *
     * @param sql SQL
     * @return 结果
     */
    private Collection<String> splitStatements(final String sql) {
        Collection<String> result = new ArrayList<>();
        PostgreSQLLexer lexer = new PostgreSQLLexer(CharStreams.fromString(sql));
        int start = 0;
        Token token;
        do {
            token = lexer.nextToken();
            if (PostgreSQLStatementLexer.SEMI_ == token.getType() || Token.EOF == token.getType()) {
                String statement = lexer.getInputStream().getText(Interval.of(start, token.getStartIndex() - 1)).trim();
                if (!statement.isEmpty()) {
                    result.add(statement);
                }
                start = token.getStopIndex() + 1;
            }
        } while (Token.EOF != token.getType());
        return result;
    }
    
    /**
     * 上层入口见 {@link #loadMaterials}.
     *
     * @param context 上下文
     */
    @SuppressWarnings("unchecked")
    private void formatColumns(final Map<String, Object> context) {
        Collection<Map<String, Object>> columns = (Collection<Map<String, Object>>) context.get("columns");
        for (Map<String, Object> each : columns) {
            if (each.containsKey("cltype")) {
                typeFormatter(each, (String) each.get("cltype"));
            }
        }
    }
    
    private void typeFormatter(final Map<String, Object> column, final String columnType) {
        if (columnType.contains("[]")) {
            column.put("cltype", columnType.substring(0, columnType.length() - 2));
            column.put("hasSqrBracket", true);
        } else {
            column.put("hasSqrBracket", false);
        }
    }
    
    /**
     * 构建查询当前位置SQL.
     *
     * @see DialectPipelineSQLBuilder#buildQueryCurrentPositionSQL
     */
    @Override
    public Optional<String> buildQueryCurrentPositionSQL() {
        return Optional.of("SELECT * FROM pg_current_wal_lsn()");
    }
    
    /**
     * 此方法实现 {@link DialectPipelineSQLBuilder#wrapWithPageQuery} 定义的契约.
     */
    @Override
    public String wrapWithPageQuery(final String sql) {
        return sql + " LIMIT ?";
    }
    
    /**
     * 适用的数据库方言为 {@code "PostgreSQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "PostgreSQL";
    }
}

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

package org.apache.shardingsphere.mcp.support.database.capability;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaSemantics;
import org.apache.shardingsphere.database.connector.core.metadata.database.system.SystemDatabase;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.spi.exception.ServiceProviderNotFoundException;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import java.util.Collection;
import java.util.Optional;

/**
 * MCP 服务中的{@code MCPDatabaseDialect}，保存数据库方言元数据、{@code systemDatabase}、{@code capabilityOption}。
 * MCP database dialect capabilities.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class MCPDatabaseDialect {
    
    private final DialectDatabaseMetaData dialectDatabaseMetaData;
    
    private final SystemDatabase systemDatabase;
    
    private final Optional<MCPDatabaseCapabilityOption> capabilityOption;
    
    /**
     * 处理 {@code of} 时使用 {@link SystemDatabase}。
     * Create MCP database dialect capabilities.
     *
     * @param databaseType 数据库方言类型 (database type)
     * @return MCP database dialect capabilities
     */
    public static MCPDatabaseDialect of(final String databaseType) {
        String actualDatabaseType = trimToEmpty(databaseType);
        DatabaseType databaseTypeFromSPI = TypedSPILoader.findService(DatabaseType.class, actualDatabaseType)
                .orElseThrow(() -> new ServiceProviderNotFoundException(DatabaseType.class, actualDatabaseType));
        DialectDatabaseMetaData dialectDatabaseMetaData = DatabaseTypedSPILoader.findService(DialectDatabaseMetaData.class, databaseTypeFromSPI)
                .orElseThrow(() -> new ServiceProviderNotFoundException(DialectDatabaseMetaData.class, actualDatabaseType));
        return new MCPDatabaseDialect(dialectDatabaseMetaData, new SystemDatabase(databaseTypeFromSPI),
                TypedSPILoader.findService(MCPDatabaseCapabilityOption.class, actualDatabaseType));
    }
    
    /**
     * 从 {@code dialectDatabaseMetaData.getSchemaOption().getSchemaSemantics()} 取得结果。
     * Get default schema semantics.
     *
     * @return default schema semantics
     */
    public DialectSchemaSemantics getDefaultSchemaSemantics() {
        return dialectDatabaseMetaData.getSchemaOption().getSchemaSemantics();
    }
    
    /**
     * 取 {@code capabilityOption.flatMap} 的返回值作为本次调用结果。
     * Get sequence metadata query.
     *
     * @return sequence metadata query
     */
    public Optional<String> getSequenceQuery() {
        return capabilityOption.flatMap(MCPDatabaseCapabilityOption::getSequenceQuery);
    }
    
    /**
     * {@code actualSchemaName}为空时返回 {@code false}。
     * Judge whether schema is a system schema.
     *
     * @param schemaName Schema 名称 (schema name)
     * @return whether schema is a system schema
     */
    public boolean isSystemSchema(final String schemaName) {
        String actualSchemaName = trimToEmpty(schemaName);
        if (actualSchemaName.isEmpty()) {
            return false;
        }
        return containsSystemSchema(systemDatabase.getSystemSchemas(), actualSchemaName);
    }
    
    /**
     * Judge whether schema or catalog is a system schema.
     *
     * @param schemaName schema name
     * @param catalogName catalog name
     * @param defaultSchemaSemantics default schema semantics
     * @return whether schema or catalog is a system schema
     */
    public boolean isSystemSchema(final String schemaName, final String catalogName, final DialectSchemaSemantics defaultSchemaSemantics) {
        return isSystemSchema(schemaName) || DialectSchemaSemantics.DATABASE_AS_SCHEMA == defaultSchemaSemantics && isSystemSchema(catalogName);
    }
    
    /**
     * 检查是否包含系统Schema.
     *
     * @param systemSchemas 系统Schema集合
     * @param schemaName Schema 名称
     * @return 条件满足时返回 true
     */
    private static boolean containsSystemSchema(final Collection<String> systemSchemas, final String schemaName) {
        for (String each : systemSchemas) {
            if (schemaName.equalsIgnoreCase(each)) {
                return true;
            }
        }
        return false;
    }
    
    private static String trimToEmpty(final String value) {
        return null == value ? "" : value.trim();
    }
}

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

package org.apache.shardingsphere.infra.metadata.statistics.collector.postgresql;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveSet;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.statistics.collector.DialectDatabaseStatisticsCollector;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * 通过 {@link DialectDatabaseStatisticsCollector} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "PostgreSQL"}。
 * Statistics collector for PostgreSQL.
 */
public final class PostgreSQLStatisticsCollector implements DialectDatabaseStatisticsCollector {
    
    private static final Map<String, Collection<String>> STATISTICS_SCHEMA_TABLES = new CaseInsensitiveMap<>();
    
    static {
        for (PostgreSQLTableStatisticsCollector each : ShardingSphereServiceLoader.getServiceInstances(PostgreSQLTableStatisticsCollector.class)) {
            if (!STATISTICS_SCHEMA_TABLES.containsKey(each.getSchemaName())) {
                STATISTICS_SCHEMA_TABLES.put(each.getSchemaName(), new CaseInsensitiveSet<>());
            }
            STATISTICS_SCHEMA_TABLES.get(each.getSchemaName()).add(each.getTableName());
        }
    }
    
    /**
     * 此方法实现 {@link DialectDatabaseStatisticsCollector#collectRowColumnValues} 定义的契约.
     */
    @Override
    public Optional<Collection<Map<String, Object>>> collectRowColumnValues(final String databaseName, final String schemaName, final String tableName, final ShardingSphereMetaData metaData) {
        return TypedSPILoader.findService(PostgreSQLTableStatisticsCollector.class, String.format("%s.%s", schemaName, tableName))
                .map(optional -> optional.collect(databaseName, schemaName, tableName, metaData));
    }
    
    /**
     * {@code schemaTables}为空时返回 {@code false}.
     *
     * @see DialectDatabaseStatisticsCollector#isStatisticsTables
     */
    @Override
    public boolean isStatisticsTables(final Map<String, Collection<String>> schemaTables) {
        if (schemaTables.isEmpty()) {
            return false;
        }
        return schemaTables.entrySet().stream().allMatch(entry -> isStatisticsTables(entry.getKey(), entry.getValue()));
    }
    
    private boolean isStatisticsTables(final String schemaName, final Collection<String> tableNames) {
        return STATISTICS_SCHEMA_TABLES.containsKey(schemaName) && STATISTICS_SCHEMA_TABLES.get(schemaName).containsAll(tableNames);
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

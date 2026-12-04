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

package org.apache.shardingsphere.infra.metadata.statistics.collector.postgresql.table;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.infra.metadata.statistics.collector.postgresql.PostgreSQLTableStatisticsCollector;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Map;

/**
 * 通过 {@link PostgreSQLTableStatisticsCollector} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "pg_catalog.pg_class"}。
 * Table statistics collector for pg_catalog.pg_class of PostgreSQL.
 */
public final class PostgreSQLPgClassTableStatisticsCollector implements PostgreSQLTableStatisticsCollector {
    
    private static final String PUBLIC_SCHEMA = "public";
    
    /**
     * 校验失败的分支使用 {@code IllegalStateException} 说明失败原因.
     *
     * @see org.apache.shardingsphere.infra.metadata.statistics.collector.DialectTableStatisticsCollector#collect
     */
    @Override
    public Collection<Map<String, Object>> collect(final String databaseName, final String schemaName, final String tableName, final ShardingSphereMetaData metaData) {
        ShardingSphereDatabase database = metaData.getDatabase(databaseName);
        ShardingSpherePreconditions.checkNotNull(database, () -> new IllegalStateException(String.format("Database '%s' does not exist.", databaseName)));
        Collection<Map<String, Object>> result = new LinkedList<>();
        ShardingSphereSchema publicSchema = database.getSchema(PUBLIC_SCHEMA);
        if (null != publicSchema) {
            for (ShardingSphereTable each : publicSchema.getAllTables()) {
                Map<String, Object> columnValues = new CaseInsensitiveMap<>(4, 1F);
                columnValues.put("oid", 0L);
                columnValues.put("relnamespace", 0L);
                columnValues.put("relname", each.getName());
                columnValues.put("relkind", "r");
                result.add(columnValues);
            }
        }
        return result;
    }
    
    /**
     * 返回固定值 {@code "pg_catalog"}.
     *
     * @see org.apache.shardingsphere.infra.metadata.statistics.collector.DialectTableStatisticsCollector#getSchemaName
     */
    @Override
    public String getSchemaName() {
        return "pg_catalog";
    }
    
    /**
     * 返回固定值 {@code "pg_class"}.
     *
     * @see org.apache.shardingsphere.infra.metadata.statistics.collector.DialectTableStatisticsCollector#getTableName
     */
    @Override
    public String getTableName() {
        return "pg_class";
    }
    
    /**
     * 此实现的类型标识为 {@code "pg_catalog.pg_class"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "pg_catalog.pg_class";
    }
}

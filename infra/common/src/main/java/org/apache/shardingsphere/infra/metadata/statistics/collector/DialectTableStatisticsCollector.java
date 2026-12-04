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

package org.apache.shardingsphere.infra.metadata.statistics.collector;

import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPI;

import java.util.Collection;
import java.util.Map;

/**
 * 定义 扩展契约。本模块的子类型见 {@link org.apache.shardingsphere.infra.metadata.statistics.collector.postgresql.PostgreSQLTableStatisticsCollector}。
 * Table statistics collector.
 */
public interface DialectTableStatisticsCollector extends TypedSPI {
    
    /**
     * 取得Schema名。
     * Get schema name.
     *
     * @return schema name
     */
    String getSchemaName();
    
    /**
     * 取得表名。
     * Get table name.
     *
     * @return table name
     */
    String getTableName();
    
    /**
     * Collect.
     *
     * @param databaseName database name
     * @param schemaName schema name
     * @param tableName table name
     * @param metaData shardingsphere meta data
     * @return row columns data
     */
    Collection<Map<String, Object>> collect(String databaseName, String schemaName, String tableName, ShardingSphereMetaData metaData);
}

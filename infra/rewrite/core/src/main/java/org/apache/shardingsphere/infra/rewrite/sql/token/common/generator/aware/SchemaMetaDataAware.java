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

package org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.aware;

import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;

import java.util.Map;

/**
 * 定义 SQL 改写中的{@code SchemaMetaDataAware} 契约。
 * Schema meta data aware.
 */
public interface SchemaMetaDataAware {
    
    /**
     * 设置Schema集合。
     * Set schema meta data.
     *
     * @param schemas Schema集合 (schema meta data map)
     */
    void setSchemas(Map<String, ShardingSphereSchema> schemas);
    
    /**
     * 设置默认Schema。
     * Set default schema.
     *
     * @param defaultSchema 默认Schema (default schema)
     */
    void setDefaultSchema(ShardingSphereSchema defaultSchema);
}

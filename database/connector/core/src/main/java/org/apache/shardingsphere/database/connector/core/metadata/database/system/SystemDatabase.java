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

package org.apache.shardingsphere.database.connector.core.metadata.database.system;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;

import java.util.Collection;
import java.util.Collections;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.core.metadata.data.loader.type.SchemaMetaDataLoader#loadSchemaNames} 构造。
 * System database.
 */
@RequiredArgsConstructor
public final class SystemDatabase {
    
    private final DatabaseType databaseType;
    
    /**
     * 取得系统数据库集合。
     * Get system databases.
     *
     * @return system databases
     */
    public Collection<String> getSystemDatabases() {
        return DatabaseTypedSPILoader.findService(DialectSystemDatabase.class, databaseType).map(DialectSystemDatabase::getSystemDatabases).orElse(Collections.emptyList());
    }
    
    /**
     * 取得系统Schema集合。
     * Get system schemas.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return system schemas
     */
    public Collection<String> getSystemSchemas(final String databaseName) {
        return DatabaseTypedSPILoader.findService(DialectSystemDatabase.class, databaseType).map(optional -> optional.getSystemSchemas(databaseName)).orElse(Collections.emptyList());
    }
    
    /**
     * 取得系统Schema集合。
     * Get system schemas.
     *
     * @return system schemas
     */
    public Collection<String> getSystemSchemas() {
        return DatabaseTypedSPILoader.findService(DialectSystemDatabase.class, databaseType).map(DialectSystemDatabase::getSystemSchemas).orElse(Collections.emptyList());
    }
}

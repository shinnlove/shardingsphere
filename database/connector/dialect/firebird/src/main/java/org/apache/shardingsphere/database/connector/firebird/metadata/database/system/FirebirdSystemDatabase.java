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

package org.apache.shardingsphere.database.connector.firebird.metadata.database.system;

import org.apache.shardingsphere.database.connector.core.metadata.database.system.DialectSystemDatabase;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * 通过 {@link DialectSystemDatabase} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Firebird"}。
 * System database of Firebird.
 */
public final class FirebirdSystemDatabase implements DialectSystemDatabase {
    
    private static final Collection<String> SYSTEM_SCHEMAS = Arrays.asList("system_lobs", "system_tables");
    
    /**
     * 取 {@code Collections.emptyList} 的返回值作为本次调用结果.
     *
     * @see DialectSystemDatabase#getSystemDatabases
     */
    @Override
    public Collection<String> getSystemDatabases() {
        return Collections.emptyList();
    }
    
    /**
     * 取 {@code Collections.singleton} 的返回值作为本次调用结果.
     */
    @Override
    public Collection<String> getSystemSchemas(final String databaseName) {
        return Collections.singleton("system_tables");
    }
    
    /**
     * 返回当前保存的 {@code SYSTEM_SCHEMAS}.
     */
    @Override
    public Collection<String> getSystemSchemas() {
        return SYSTEM_SCHEMAS;
    }
    
    /**
     * 适用的数据库方言为 {@code "Firebird"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Firebird";
    }
}

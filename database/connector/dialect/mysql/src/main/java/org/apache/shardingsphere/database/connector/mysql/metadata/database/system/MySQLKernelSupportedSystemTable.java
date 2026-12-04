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

package org.apache.shardingsphere.database.connector.mysql.metadata.database.system;

import org.apache.shardingsphere.database.connector.core.metadata.database.system.DialectKernelSupportedSystemTable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * 通过 {@link DialectKernelSupportedSystemTable} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * Kernel supported system table for MySQL.
 */
public final class MySQLKernelSupportedSystemTable implements DialectKernelSupportedSystemTable {
    
    /**
     * 取得Schema和表集合映射.
     *
     * @see DialectKernelSupportedSystemTable#getSchemaAndTablesMap
     */
    @Override
    public Map<String, Collection<String>> getSchemaAndTablesMap() {
        return Collections.singletonMap("sys", Collections.singleton("sys_config"));
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}

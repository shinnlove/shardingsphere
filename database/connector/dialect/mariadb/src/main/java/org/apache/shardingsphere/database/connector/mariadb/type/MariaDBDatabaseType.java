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

package org.apache.shardingsphere.database.connector.mariadb.type;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

/**
 * 通过 {@link DatabaseType} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MariaDB"}。
 * Database type of MariaDB.
 */
public final class MariaDBDatabaseType implements DatabaseType {
    
    /**
     * 取 {@code Collections.singleton} 的返回值作为本次调用结果.
     *
     * @see DatabaseType#getJdbcUrlPrefixes
     */
    @Override
    public Collection<String> getJdbcUrlPrefixes() {
        return Collections.singleton("jdbc:mariadb:");
    }
    
    /**
     * 此方法实现 {@link DatabaseType#getTrunkDatabaseType} 定义的契约.
     */
    @Override
    public Optional<DatabaseType> getTrunkDatabaseType() {
        return Optional.of(TypedSPILoader.getService(DatabaseType.class, "MySQL"));
    }
    
    /**
     * 此实现的类型标识为 {@code "MariaDB"}.
     *
     * @see DatabaseType#getType
     */
    @Override
    public String getType() {
        return "MariaDB";
    }
}

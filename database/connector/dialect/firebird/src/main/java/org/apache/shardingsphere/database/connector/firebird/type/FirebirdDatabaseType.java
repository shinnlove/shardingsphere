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

package org.apache.shardingsphere.database.connector.firebird.type;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;

import java.util.Arrays;
import java.util.Collection;

/**
 * 通过 {@link DatabaseType} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Firebird"}。
 * Database type of Firebird.
 */
public final class FirebirdDatabaseType implements DatabaseType {
    
    /**
     * 取 {@code Arrays.asList} 的返回值作为本次调用结果.
     *
     * @see DatabaseType#getJdbcUrlPrefixes
     */
    @Override
    public Collection<String> getJdbcUrlPrefixes() {
        return Arrays.asList("jdbc:firebirdsql:", "jdbc:firebird");
    }
    
    /**
     * 此实现的类型标识为 {@code "Firebird"}.
     *
     * @see DatabaseType#getType
     */
    @Override
    public String getType() {
        return "Firebird";
    }
}

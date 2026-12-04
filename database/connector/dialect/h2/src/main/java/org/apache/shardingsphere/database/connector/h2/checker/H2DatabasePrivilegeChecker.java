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

package org.apache.shardingsphere.database.connector.h2.checker;

import org.apache.shardingsphere.database.connector.core.checker.DialectDatabasePrivilegeChecker;
import org.apache.shardingsphere.database.connector.core.checker.PrivilegeCheckType;

import javax.sql.DataSource;

/**
 * 通过 {@link DialectDatabasePrivilegeChecker} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "H2"}。
 * Database environment checker for H2.
 */
public final class H2DatabasePrivilegeChecker implements DialectDatabasePrivilegeChecker {
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void check(final DataSource dataSource, final PrivilegeCheckType privilegeCheckType) {
    }
    
    /**
     * 适用的数据库方言为 {@code "H2"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "H2";
    }
}

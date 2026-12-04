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

package org.apache.shardingsphere.transaction.savepoint.dialect;

import org.apache.shardingsphere.transaction.savepoint.SavepointReleaseSQLProvider;

/**
 * 通过 {@link SavepointReleaseSQLProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * Savepoint release SQL provider for MySQL.
 */
public final class MySQLSavepointReleaseSQLProvider implements SavepointReleaseSQLProvider {
    
    /**
     * 取 {@code String.format} 的返回值作为本次调用结果.
     *
     * @see SavepointReleaseSQLProvider#getSQL
     */
    @Override
    public String getSQL(final String savepointName) {
        return String.format("RELEASE SAVEPOINT %s", savepointName);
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

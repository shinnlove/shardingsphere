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

package org.apache.shardingsphere.database.connector.hive.jdbcurl;

import org.apache.hive.jdbc.HiveConnection;
import org.apache.shardingsphere.database.connector.core.jdbcurl.DialectJdbcUrlFetcher;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 通过 {@link DialectJdbcUrlFetcher} 服务描述文件注册的提供者。
 * JDBC URL fetcher for Hive.
 */
public final class HiveJdbcUrlFetcher implements DialectJdbcUrlFetcher {
    
    /**
     * 此方法实现 {@link DialectJdbcUrlFetcher#fetch} 定义的契约.
     */
    @Override
    public String fetch(final Connection connection) throws SQLException {
        return (connection instanceof HiveConnection ? (HiveConnection) connection : connection.unwrap(HiveConnection.class)).getConnectedUrl();
    }
    
    /**
     * 返回固定值 {@code HiveConnection.class}.
     *
     * @see DialectJdbcUrlFetcher#getConnectionClass
     */
    @Override
    public Class<? extends Connection> getConnectionClass() {
        return HiveConnection.class;
    }
}

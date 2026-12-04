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

import lombok.SneakyThrows;
import org.apache.hive.jdbc.JdbcUriParseException;
import org.apache.hive.jdbc.Utils;
import org.apache.hive.jdbc.Utils.JdbcConnectionParams;
import org.apache.hive.jdbc.ZooKeeperHiveClientException;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionProperties;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionPropertiesParser;

import java.sql.SQLException;
import java.util.Properties;

/**
 * 通过 {@link ConnectionPropertiesParser} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Hive"}。
 * Connection properties parser of Hive.
 */
public final class HiveConnectionPropertiesParser implements ConnectionPropertiesParser {
    
    /**
     * 取 {@code HiveJdbcUrlParser.parse} 的返回值作为本次调用结果.
     *
     * @see ConnectionPropertiesParser#parse
     */
    @Override
    public ConnectionProperties parse(final String url, final String username, final String catalog) {
        return HiveJdbcUrlParser.parse(url);
    }
    
    /**
     * 适用的数据库方言为 {@code "Hive"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Hive";
    }
    
    /**
     * 从 {@link #parse} 可进入数据库方言适配的处理逻辑.
     */
    private static final class HiveJdbcUrlParser {
        
        /**
         * 满足 {@code null == params.getHost() && 0 == params.getPort()}时抛出 {@code RuntimeException}.
         *
         * @param url 连接地址
         * @return {@code ConnectionProperties} 类型的结果
         * @throws RuntimeException 命中方法体中的异常分支
         */
        @SneakyThrows({ZooKeeperHiveClientException.class, JdbcUriParseException.class, SQLException.class})
        private static ConnectionProperties parse(final String url) {
            JdbcConnectionParams params = Utils.parseURL(url, new Properties());
            if (null == params.getHost() && 0 == params.getPort()) {
                throw new RuntimeException("HiveServer2 in embedded mode has been deprecated by Apache Hive, See https://issues.apache.org/jira/browse/HIVE-28418 . "
                        + "Users should start local HiveServer2 through Docker Image https://hub.docker.com/r/apache/hive .");
            }
            Properties queryProps = new Properties();
            queryProps.putAll(params.getSessionVars());
            queryProps.putAll(params.getHiveConfs());
            queryProps.putAll(params.getHiveVars());
            return new ConnectionProperties(params.getHost(), params.getPort(), params.getDbName(), null, queryProps);
        }
    }
}

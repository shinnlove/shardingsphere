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

package org.apache.shardingsphere.database.connector.firebird.jdbcurl;

import lombok.SneakyThrows;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionProperties;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionPropertiesParser;
import org.firebirdsql.gds.impl.DbAttachInfo;
import org.firebirdsql.gds.impl.GDSFactory;
import org.firebirdsql.jdbc.FBDriver;

import java.util.Properties;

/**
 * 通过 {@link ConnectionPropertiesParser} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Firebird"}。
 * Connection properties parser of Firebird.
 */
public final class FirebirdConnectionPropertiesParser implements ConnectionPropertiesParser {
    
    /**
     * 可在本方法内定位到 {@link ConnectionProperties} 的构造表达式.
     *
     * @see ConnectionPropertiesParser#parse
     */
    @SneakyThrows(Exception.class)
    @Override
    public ConnectionProperties parse(final String url, final String username, final String catalog) {
        DbAttachInfo dbAttachInfo = DbAttachInfo.parseConnectString(GDSFactory.getDatabasePath(GDSFactory.getTypeForProtocol(url), url));
        String attachObjectName = dbAttachInfo.getAttachObjectName();
        String databaseName = attachObjectName.contains("?") ? attachObjectName.split("\\?")[0] : attachObjectName;
        Properties queryProps = new Properties();
        queryProps.putAll(FBDriver.normalizeProperties(url, new Properties()));
        return new ConnectionProperties(dbAttachInfo.getServerName(), dbAttachInfo.getPortNumber(), databaseName, null, queryProps);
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

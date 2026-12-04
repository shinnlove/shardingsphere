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

package org.apache.shardingsphere.proxy.backend.handler;

import com.google.common.base.Strings;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.parser.rule.SQLParserRule;
import org.apache.shardingsphere.proxy.backend.context.ProxyContext;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.EmptyStatement;
import org.apache.shardingsphere.sql.parser.statement.core.util.SQLUtils;

/**
 * 从 {@link #parse} 可进入Proxy 后端执行的处理逻辑。
 * Proxy SQL com query parser.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProxySQLComQueryParser {
    
    /**
     * 可在本方法内定位到 {@link EmptyStatement} 的构造表达式.
     * Parse SQL.
     *
     * @param sql SQL (SQL to be parsed)
     * @param databaseType 数据库方言类型 (database type)
     * @param connectionSession 客户端连接会话 (connection session)
     * @return SQL statement
     */
    public static SQLStatement parse(final String sql, final DatabaseType databaseType, final ConnectionSession connectionSession) {
        DatabaseType parserDatabaseType = getParserDatabaseType(databaseType, connectionSession);
        if (SQLUtils.trimComment(sql).isEmpty()) {
            return new EmptyStatement(parserDatabaseType);
        }
        ShardingSphereMetaData metaData = ProxyContext.getInstance().getContextManager().getMetaDataContexts().getMetaData();
        SQLParserRule rule = metaData.getGlobalRuleMetaData().getSingleRule(SQLParserRule.class);
        return rule.getSQLParserEngine(parserDatabaseType).parse(sql, false);
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(databaseName)}时返回 {@code defaultDatabaseType}.
     *
     * @param defaultDatabaseType 默认数据库方言类型
     * @param connectionSession 客户端连接会话
     * @return 数据库类型
     */
    private static DatabaseType getParserDatabaseType(final DatabaseType defaultDatabaseType, final ConnectionSession connectionSession) {
        String databaseName = connectionSession.getUsedDatabaseName();
        if (Strings.isNullOrEmpty(databaseName)) {
            return defaultDatabaseType;
        }
        ShardingSphereDatabase database = ProxyContext.getInstance().getContextManager().getMetaDataContexts().getMetaData().getDatabase(databaseName);
        return null == database ? defaultDatabaseType : database.getProtocolType();
    }
}

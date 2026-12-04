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

package org.apache.shardingsphere.proxy.backend.handler.database.type;

import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.authority.checker.AuthorityChecker;
import org.apache.shardingsphere.authority.rule.AuthorityRule;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.DatabaseDropNotExistsException;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.UnknownDatabaseException;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.user.Grantee;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler;
import org.apache.shardingsphere.proxy.backend.response.header.ResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.update.UpdateResponseHeader;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.database.DropDatabaseStatement;

/**
 * 由 {@link org.apache.shardingsphere.proxy.backend.handler.database.DatabaseOperateProxyBackendHandlerFactory#createProxyBackendHandler} 构造。调用方可通过 {@link ProxyBackendHandler}
 * 的契约使用该实现。
 * Drop database proxy backend handler.
 */
@RequiredArgsConstructor
public final class DropDatabaseProxyBackendHandler implements ProxyBackendHandler {
    
    private final DropDatabaseStatement sqlStatement;
    
    private final ContextManager contextManager;
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    /**
     * 可在本方法内定位到 {@link UpdateResponseHeader} 的构造表达式.
     *
     * @see ProxyBackendHandler#execute
     */
    @Override
    public ResponseHeader execute() {
        ShardingSphereMetaData metaData = contextManager.getMetaDataContexts().getMetaData();
        check(sqlStatement, metaData, connectionSession.getConnectionContext().getGrantee());
        if (isDropCurrentDatabase(sqlStatement.getDatabaseName())) {
            checkSupportedDropCurrentDatabase(connectionSession);
            connectionSession.setCurrentDatabaseName(null);
        }
        if (metaData.containsDatabase(sqlStatement.getDatabaseName())) {
            ShardingSphereDatabase database = metaData.getDatabase(sqlStatement.getDatabaseName());
            contextManager.getPersistServiceFacade().getModeFacade().getMetaDataManagerService().dropDatabase(database);
        }
        return new UpdateResponseHeader(sqlStatement);
    }
    
    /**
     * 处理 {@code check} 时使用 {@link AuthorityChecker}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param metaData 元数据
     * @param grantee 访问主体
     */
    private void check(final DropDatabaseStatement sqlStatement, final ShardingSphereMetaData metaData, final Grantee grantee) {
        String databaseName = sqlStatement.getDatabaseName().toLowerCase();
        AuthorityRule authorityRule = metaData.getGlobalRuleMetaData().getSingleRule(AuthorityRule.class);
        AuthorityChecker authorityChecker = new AuthorityChecker(authorityRule, grantee);
        ShardingSpherePreconditions.checkState(authorityChecker.isAuthorized(databaseName), () -> new UnknownDatabaseException(databaseName));
        ShardingSpherePreconditions.checkState(sqlStatement.isIfExists() || metaData.containsDatabase(databaseName), () -> new DatabaseDropNotExistsException(databaseName));
    }
    
    private boolean isDropCurrentDatabase(final String databaseName) {
        return !Strings.isNullOrEmpty(connectionSession.getUsedDatabaseName()) && connectionSession.getUsedDatabaseName().equals(databaseName);
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedOperationException} 说明失败原因.
     *
     * @param connectionSession 客户端连接会话
     */
    private void checkSupportedDropCurrentDatabase(final ConnectionSession connectionSession) {
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(connectionSession.getProtocolType()).getDialectDatabaseMetaData();
        ShardingSpherePreconditions.checkState(!dialectDatabaseMetaData.getSchemaOption().getDefaultSchema().isPresent(),
                () -> new UnsupportedOperationException("cannot drop the currently open database"));
    }
}

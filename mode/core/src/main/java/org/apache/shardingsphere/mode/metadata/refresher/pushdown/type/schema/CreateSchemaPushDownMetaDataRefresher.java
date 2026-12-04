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

package org.apache.shardingsphere.mode.metadata.refresher.pushdown.type.schema;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.mode.metadata.refresher.pushdown.PushDownMetaDataRefresher;
import org.apache.shardingsphere.mode.metadata.refresher.util.SchemaRefreshUtils;
import org.apache.shardingsphere.mode.persist.service.MetaDataManagerPersistService;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.schema.CreateSchemaStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Optional;

/**
 * 通过 {@link PushDownMetaDataRefresher} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code CreateSchemaStatement.class}。
 * Create schema push down meta data refresher.
 */
public final class CreateSchemaPushDownMetaDataRefresher implements PushDownMetaDataRefresher<CreateSchemaStatement> {
    
    /**
     * 在此实现中调用 {@code ifPresent}.
     *
     * @see PushDownMetaDataRefresher#refresh
     */
    @Override
    public void refresh(final MetaDataManagerPersistService metaDataManagerPersistService, final ShardingSphereDatabase database, final String logicDataSourceName,
                        final String schemaName, final DatabaseType databaseType, final CreateSchemaStatement sqlStatement, final ConfigurationProperties props) {
        getSchemaName(sqlStatement).ifPresent(optional -> metaDataManagerPersistService.createSchema(database, SchemaRefreshUtils.getActualSchemaName(database, optional)));
    }
    
    /**
     * 取得Schema名.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 本次调用返回的 {@code Optional<IdentifierValue>}
     */
    private static Optional<IdentifierValue> getSchemaName(final CreateSchemaStatement sqlStatement) {
        return sqlStatement.getSchemaName().isPresent() ? sqlStatement.getSchemaName() : sqlStatement.getUsername();
    }
    
    /**
     * 此实现的类型标识为 {@code CreateSchemaStatement.class}.
     *
     * @see PushDownMetaDataRefresher#getType
     */
    @Override
    public Class<CreateSchemaStatement> getType() {
        return CreateSchemaStatement.class;
    }
}

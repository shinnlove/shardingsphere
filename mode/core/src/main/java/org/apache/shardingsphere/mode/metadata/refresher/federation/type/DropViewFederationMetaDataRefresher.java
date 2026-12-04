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

package org.apache.shardingsphere.mode.metadata.refresher.federation.type;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.mode.metadata.refresher.federation.FederationMetaDataRefresher;
import org.apache.shardingsphere.mode.persist.service.MetaDataManagerPersistService;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.DropViewStatement;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 通过 {@link FederationMetaDataRefresher} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code DropViewStatement.class}。
 * Drop view federation meta data refresher.
 */
public final class DropViewFederationMetaDataRefresher implements FederationMetaDataRefresher<DropViewStatement> {
    
    /**
     * 此方法实现 {@link FederationMetaDataRefresher#refresh} 定义的契约.
     */
    @Override
    public void refresh(final MetaDataManagerPersistService metaDataManagerPersistService,
                        final DatabaseType databaseType, final ShardingSphereDatabase database, final String schemaName, final DropViewStatement sqlStatement) {
        Collection<String> droppedViews = sqlStatement.getViews().stream().map(each -> each.getTableName().getIdentifier().getValue()).collect(Collectors.toList());
        metaDataManagerPersistService.dropViews(database, schemaName, droppedViews);
    }
    
    /**
     * 此实现的类型标识为 {@code DropViewStatement.class}.
     *
     * @see FederationMetaDataRefresher#getType
     */
    @Override
    public Class<DropViewStatement> getType() {
        return DropViewStatement.class;
    }
}

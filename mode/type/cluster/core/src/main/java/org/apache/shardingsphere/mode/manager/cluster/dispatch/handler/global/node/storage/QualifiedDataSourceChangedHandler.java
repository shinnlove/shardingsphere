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

package org.apache.shardingsphere.mode.manager.cluster.dispatch.handler.global.node.storage;

import com.google.common.base.Strings;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.UnknownDatabaseException;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedDataSource;
import org.apache.shardingsphere.infra.rule.attribute.datasource.StaticDataSourceRuleAttribute;
import org.apache.shardingsphere.infra.state.datasource.qualified.QualifiedDataSourceState;
import org.apache.shardingsphere.infra.state.datasource.qualified.yaml.YamlQualifiedDataSourceState;
import org.apache.shardingsphere.infra.state.datasource.qualified.yaml.YamlQualifiedDataSourceStateSwapper;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.mode.event.DataChangedEvent;
import org.apache.shardingsphere.mode.event.DataChangedEvent.Type;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.manager.cluster.dispatch.handler.global.GlobalDataChangedEventHandler;
import org.apache.shardingsphere.mode.node.path.NodePath;
import org.apache.shardingsphere.mode.node.path.engine.searcher.NodePathSearcher;
import org.apache.shardingsphere.mode.node.path.type.global.node.storage.QualifiedDataSourceNodePath;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

/**
 * 通过 {@link GlobalDataChangedEventHandler} 服务描述文件注册的提供者。
 * Qualified data source changed handler.
 */
public final class QualifiedDataSourceChangedHandler implements GlobalDataChangedEventHandler {
    
    /**
     * 创建 {@link QualifiedDataSourceNodePath} 作为返回值.
     *
     * @see GlobalDataChangedEventHandler#getSubscribedNodePath
     */
    @Override
    public NodePath getSubscribedNodePath() {
        return new QualifiedDataSourceNodePath((String) null);
    }
    
    /**
     * 取 {@code Arrays.asList} 的返回值作为本次调用结果.
     *
     * @see GlobalDataChangedEventHandler#getSubscribedTypes
     */
    @Override
    public Collection<Type> getSubscribedTypes() {
        return Arrays.asList(Type.ADDED, Type.UPDATED);
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(event.getValue())}时提前结束本次处理.
     *
     * @see GlobalDataChangedEventHandler#handle
     */
    @Override
    public void handle(final ContextManager contextManager, final DataChangedEvent event) {
        if (Strings.isNullOrEmpty(event.getValue())) {
            return;
        }
        Optional<QualifiedDataSource> qualifiedDataSource = NodePathSearcher.find(event.getKey(), QualifiedDataSourceNodePath.createQualifiedDataSourceSearchCriteria()).map(QualifiedDataSource::new);
        if (!qualifiedDataSource.isPresent()) {
            return;
        }
        QualifiedDataSourceState state = new YamlQualifiedDataSourceStateSwapper().swapToObject(YamlEngine.unmarshal(event.getValue(), YamlQualifiedDataSourceState.class));
        handleQualifiedDataSourceStateChanged(contextManager.getMetaDataContexts().getMetaData(), qualifiedDataSource.get(), state);
    }
    
    /**
     * 校验失败的分支使用 {@code UnknownDatabaseException} 说明失败原因.
     *
     * @param metaData 元数据
     * @param qualifiedDataSource qualified data source
     * @param state 状态
     */
    private void handleQualifiedDataSourceStateChanged(final ShardingSphereMetaData metaData, final QualifiedDataSource qualifiedDataSource, final QualifiedDataSourceState state) {
        ShardingSphereDatabase database = metaData.getDatabase(qualifiedDataSource.getDatabaseName());
        ShardingSpherePreconditions.checkNotNull(database, () -> new UnknownDatabaseException(qualifiedDataSource.getDatabaseName()));
        database.getRuleMetaData().getAttributes(StaticDataSourceRuleAttribute.class).forEach(each -> each.updateStatus(qualifiedDataSource, state.getState()));
    }
}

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

package org.apache.shardingsphere.mode.manager.cluster.dispatch.handler.database.datasource;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mode.event.DataChangedEvent;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.manager.cluster.dispatch.handler.database.DatabaseLeafValueChangedHandler;
import org.apache.shardingsphere.mode.node.path.NodePath;
import org.apache.shardingsphere.mode.node.path.engine.searcher.NodePathPattern;
import org.apache.shardingsphere.mode.node.path.engine.searcher.NodePathSearcher;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.datasource.StorageNodeNodePath;

/**
 * 运行模式与元数据治理中的{@code StorageNodeChangedHandler}，保存管理当前实例元数据和运行状态的上下文。
 * Storage node changed handler.
 */
@RequiredArgsConstructor
public final class StorageNodeChangedHandler implements DatabaseLeafValueChangedHandler {
    
    private final ContextManager contextManager;
    
    /**
     * 创建 {@link StorageNodeNodePath} 作为返回值.
     *
     * @see org.apache.shardingsphere.mode.manager.cluster.dispatch.handler.database.DatabaseChangedHandler#getSubscribedNodePath
     */
    @Override
    public NodePath getSubscribedNodePath(final String databaseName) {
        return new StorageNodeNodePath(databaseName, NodePathPattern.IDENTIFIER);
    }
    
    /**
     * 此方法实现 {@link org.apache.shardingsphere.mode.manager.cluster.dispatch.handler.database.DatabaseChangedHandler#handle} 定义的契约.
     */
    @Override
    public void handle(final String databaseName, final DataChangedEvent event) {
        String storageNodeName = NodePathSearcher.get(event.getKey(), StorageNodeNodePath.createStorageNodeSearchCriteria(databaseName));
        switch (event.getType()) {
            case ADDED:
                handleRegistered(databaseName, storageNodeName);
                break;
            case UPDATED:
                handleAltered(databaseName, storageNodeName);
                break;
            case DELETED:
                handleUnregistered(databaseName, storageNodeName);
                break;
            default:
                break;
        }
    }
    
    private void handleRegistered(final String databaseName, final String storageNodeName) {
        // TODO
    }
    
    private void handleAltered(final String databaseName, final String storageNodeName) {
        // TODO
    }
    
    private void handleUnregistered(final String databaseName, final String storageNodeName) {
        // TODO
    }
}

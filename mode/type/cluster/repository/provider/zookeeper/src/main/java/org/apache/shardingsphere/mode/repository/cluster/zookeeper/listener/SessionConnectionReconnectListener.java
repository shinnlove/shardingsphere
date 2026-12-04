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

package org.apache.shardingsphere.mode.repository.cluster.zookeeper.listener;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.state.ConnectionState;
import org.apache.curator.framework.state.ConnectionStateListener;
import org.apache.shardingsphere.infra.instance.ComputeNodeInstanceContext;
import org.apache.shardingsphere.mode.manager.cluster.persist.service.ClusterComputeNodePersistService;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepository;

import java.util.Properties;

/**
 * 由 {@link org.apache.shardingsphere.mode.repository.cluster.zookeeper.ZookeeperRepository#init} 构造。
 * Session connection reconnect listener.
 */
@Slf4j
public final class SessionConnectionReconnectListener implements ConnectionStateListener {
    
    private static final long RECONNECT_INTERVAL_SECONDS = 5L;
    
    private final ComputeNodeInstanceContext computeNodeInstanceContext;
    
    private final ClusterComputeNodePersistService computeNodePersistService;
    
    /**
     * 初始化 {@code computeNodePersistService}，由 {@code ClusterComputeNodePersistService} 承担该对象内的相应职责.
     *
     * @param computeNodeInstanceContext 计算节点实例上下文
     * @param repository 持久化仓库
     */
    public SessionConnectionReconnectListener(final ComputeNodeInstanceContext computeNodeInstanceContext, final ClusterPersistRepository repository) {
        this.computeNodeInstanceContext = computeNodeInstanceContext;
        computeNodePersistService = new ClusterComputeNodePersistService(repository);
    }
    
    /**
     * 满足 {@code ConnectionState.LOST != connectionState}时提前结束本次处理.
     */
    @Override
    public void stateChanged(final CuratorFramework client, final ConnectionState connectionState) {
        if (ConnectionState.LOST != connectionState) {
            return;
        }
        boolean isReconnectFailed;
        do {
            isReconnectFailed = !reconnect(client);
        } while (isReconnectFailed);
        log.info("Instance reconnect success, instance ID: {}", computeNodeInstanceContext.getInstance().getMetaData().getId());
    }
    
    private boolean reconnect(final CuratorFramework client) {
        try {
            if (client.getZookeeperClient().blockUntilConnectedOrTimedOut()) {
                if (isNeedGenerateWorkerId()) {
                    computeNodeInstanceContext.generateWorkerId(new Properties());
                }
                computeNodePersistService.registerOnline(computeNodeInstanceContext.getInstance());
                return true;
            }
            sleepInterval();
            return false;
        } catch (final InterruptedException ex) {
            Thread.currentThread().interrupt();
            return true;
        }
    }
    
    /**
     * 最终按 {@code -1 != computeNodeInstanceContext.getInstance().getWorkerId()} 判断.
     *
     * @return 条件满足时返回 true
     */
    private boolean isNeedGenerateWorkerId() {
        return -1 != computeNodeInstanceContext.getInstance().getWorkerId();
    }
    
    /**
     * 将调用交给 {@code Thread.sleep}.
     */
    @SneakyThrows(InterruptedException.class)
    private void sleepInterval() {
        Thread.sleep(RECONNECT_INTERVAL_SECONDS * 1000L);
    }
}

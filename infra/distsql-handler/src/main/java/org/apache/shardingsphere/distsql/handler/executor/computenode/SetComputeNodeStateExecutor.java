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

package org.apache.shardingsphere.distsql.handler.executor.computenode;

import org.apache.shardingsphere.distsql.handler.executor.required.DistSQLExecutorClusterModeRequired;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.DistSQLUpdateExecutor;
import org.apache.shardingsphere.distsql.statement.type.ral.updatable.SetComputeNodeStateStatement;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.state.instance.InstanceState;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.manager.cluster.persist.facade.ClusterPersistServiceFacade;

/**
 * 执行与 {@link SetComputeNodeStateStatement} 对应的 DistSQL 管理操作。通过 {@link DistSQLUpdateExecutor} 的 SPI 描述文件注册。
 * Set compute node state executor.
 */
@DistSQLExecutorClusterModeRequired
public final class SetComputeNodeStateExecutor implements DistSQLUpdateExecutor<SetComputeNodeStateStatement> {
    
    /**
     * 此方法实现 {@link DistSQLUpdateExecutor#executeUpdate} 定义的契约.
     */
    @Override
    public void executeUpdate(final SetComputeNodeStateStatement sqlStatement, final ContextManager contextManager) {
        if ("DISABLE".equals(sqlStatement.getState())) {
            checkDisablingIsValid(contextManager, sqlStatement.getInstanceId());
        } else {
            checkEnablingIsValid(contextManager, sqlStatement.getInstanceId());
        }
        ClusterPersistServiceFacade clusterPersistServiceFacade = (ClusterPersistServiceFacade) contextManager.getPersistServiceFacade().getModeFacade();
        clusterPersistServiceFacade.getComputeNodeService().updateState(sqlStatement.getInstanceId(), "DISABLE".equals(sqlStatement.getState()) ? InstanceState.CIRCUIT_BREAK : InstanceState.OK);
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @param contextManager 管理当前实例元数据和运行状态的上下文
     * @param instanceId instance id
     */
    private void checkEnablingIsValid(final ContextManager contextManager, final String instanceId) {
        ShardingSpherePreconditions.checkState(contextManager.getComputeNodeInstanceContext().getClusterInstanceRegistry().find(instanceId).isPresent(),
                () -> new UnsupportedSQLOperationException(String.format("`%s` does not exist", instanceId)));
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @param contextManager 管理当前实例元数据和运行状态的上下文
     * @param instanceId instance id
     */
    private void checkDisablingIsValid(final ContextManager contextManager, final String instanceId) {
        ShardingSpherePreconditions.checkState(!contextManager.getComputeNodeInstanceContext().getInstance().getMetaData().getId().equals(instanceId),
                () -> new UnsupportedSQLOperationException(String.format("`%s` is the currently in use instance and cannot be disabled", instanceId)));
        ShardingSpherePreconditions.checkState(contextManager.getComputeNodeInstanceContext().getClusterInstanceRegistry().find(instanceId).isPresent(),
                () -> new UnsupportedSQLOperationException(String.format("`%s` does not exist", instanceId)));
        ShardingSpherePreconditions.checkState(
                InstanceState.CIRCUIT_BREAK != contextManager.getComputeNodeInstanceContext().getClusterInstanceRegistry().find(instanceId).get().getState().getCurrentState(),
                () -> new UnsupportedSQLOperationException(String.format("`%s` compute node has been disabled", instanceId)));
    }
    
    /**
     * 此实现的类型标识为 {@code SetComputeNodeStateStatement.class}.
     *
     * @see DistSQLUpdateExecutor#getType
     */
    @Override
    public Class<SetComputeNodeStateStatement> getType() {
        return SetComputeNodeStateStatement.class;
    }
}

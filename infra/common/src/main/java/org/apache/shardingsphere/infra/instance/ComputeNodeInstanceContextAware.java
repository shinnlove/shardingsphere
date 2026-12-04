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

package org.apache.shardingsphere.infra.instance;

/**
 * 定义 {@code ComputeNodeInstanceContextAware} 契约。
 * Compute node instance context aware.
 */
public interface ComputeNodeInstanceContextAware {
    
    /**
     * 设置计算节点实例上下文。
     * Set compute node instance context.
     *
     * @param computeNodeInstanceContext 计算节点实例上下文 (compute node instance context)
     */
    void setComputeNodeInstanceContext(ComputeNodeInstanceContext computeNodeInstanceContext);
}

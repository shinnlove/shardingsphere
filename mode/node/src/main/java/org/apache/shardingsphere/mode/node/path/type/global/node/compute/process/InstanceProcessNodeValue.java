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

package org.apache.shardingsphere.mode.node.path.type.global.node.compute.process;

import lombok.RequiredArgsConstructor;

/**
 * 运行模式与元数据治理中的{@code InstanceProcessNodeValue}，保存{@code instanceId}、本次执行的过程标识。
 * Instance process node value.
 */
@RequiredArgsConstructor
public final class InstanceProcessNodeValue {
    
    private final String instanceId;
    
    /** 本次执行的过程标识.  */
    private final String processId;
    
    /**
     * 取 {@code String.join} 的返回值作为本次调用结果.
     */
    @Override
    public String toString() {
        return String.join(":", instanceId, processId);
    }
}

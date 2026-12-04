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

package org.apache.shardingsphere.mode.node.path.type.global.execution;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mode.node.path.NodePath;
import org.apache.shardingsphere.mode.node.path.NodePathEntity;

/**
 * 运行模式与元数据治理中的{@code ProcessNodePath}，保存本次执行的过程标识、{@code instanceId}。
 * Execution node path.
 */
@NodePathEntity("/execution_nodes/${processId}/${instanceId}")
@RequiredArgsConstructor
@Getter
public final class ProcessNodePath implements NodePath {
    
    /** 本次执行的过程标识.  */
    private final String processId;
    
    private final String instanceId;
}

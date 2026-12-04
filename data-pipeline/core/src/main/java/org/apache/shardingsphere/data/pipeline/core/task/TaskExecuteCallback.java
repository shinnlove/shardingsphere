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

package org.apache.shardingsphere.data.pipeline.core.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.data.pipeline.core.execute.ExecuteCallback;

/**
 * 由 {@link InventoryTask#start} 构造。调用方可通过 {@link ExecuteCallback} 的契约使用该实现。
 * Task execute callback.
 */
@RequiredArgsConstructor
@Slf4j
public final class TaskExecuteCallback implements ExecuteCallback {
    
    private final PipelineTask task;
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void onSuccess() {
    }
    
    /**
     * 此方法实现 {@link ExecuteCallback#onFailure} 定义的契约.
     */
    @Override
    public void onFailure(final Throwable throwable) {
        log.error("onFailure, task ID={}", task.getTaskId(), throwable);
        task.stop();
    }
}

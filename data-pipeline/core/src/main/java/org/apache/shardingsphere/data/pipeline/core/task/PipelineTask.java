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

import org.apache.shardingsphere.data.pipeline.core.task.progress.TaskProgress;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/**
 * 定义 数据管道中的扩展契约。可从实现 {@link InventoryTask} 进入具体处理。
 * Pipeline task interface.
 */
public interface PipelineTask {
    
    /**
     * Start task.
     *
     * @return future
     */
    Collection<CompletableFuture<?>> start();
    
    /**
     * Stop task.
     */
    void stop();
    
    /**
     * 取得任务标识。
     * Get task id.
     *
     * @return task id
     */
    String getTaskId();
    
    /**
     * 取得任务进度。
     * Get task progress.
     *
     * @return task progress
     */
    TaskProgress getTaskProgress();
}

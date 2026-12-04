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

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.data.pipeline.core.execute.PipelineExecuteEngine;
import org.apache.shardingsphere.data.pipeline.core.importer.Importer;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.Dumper;
import org.apache.shardingsphere.data.pipeline.core.ingest.position.IngestPosition;
import org.apache.shardingsphere.data.pipeline.core.task.progress.InventoryTaskProgress;

import java.util.Collection;
import java.util.LinkedList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.core.preparer.inventory.splitter.InventoryTaskSplitter#split} 构造。调用方可通过 {@link PipelineTask} 的契约使用该实现。
 * Inventory task.
 */
@RequiredArgsConstructor
@ToString(of = {"taskId", "position"})
public final class InventoryTask implements PipelineTask {
    
    @Getter
    private final String taskId;
    
    private final PipelineExecuteEngine inventoryDumperExecuteEngine;
    
    private final PipelineExecuteEngine inventoryImporterExecuteEngine;
    
    private final Dumper dumper;
    
    private final Importer importer;
    
    private final AtomicReference<IngestPosition> position;
    
    /**
     * 处理 {@code start} 时使用 {@link TaskExecuteCallback}.
     *
     * @see PipelineTask#start
     */
    @Override
    public Collection<CompletableFuture<?>> start() {
        Collection<CompletableFuture<?>> result = new LinkedList<>();
        synchronized (inventoryDumperExecuteEngine) {
            result.add(inventoryDumperExecuteEngine.submit(dumper, new TaskExecuteCallback(this)));
            result.add(inventoryImporterExecuteEngine.submit(importer, new TaskExecuteCallback(this)));
        }
        return result;
    }
    
    /**
     * 此方法实现 {@link PipelineTask#stop} 定义的契约.
     */
    @Override
    public void stop() {
        dumper.stop();
        importer.stop();
    }
    
    /**
     * 创建 {@link InventoryTaskProgress} 作为返回值.
     *
     * @see PipelineTask#getTaskProgress
     */
    @Override
    public InventoryTaskProgress getTaskProgress() {
        return new InventoryTaskProgress(position.get());
    }
}

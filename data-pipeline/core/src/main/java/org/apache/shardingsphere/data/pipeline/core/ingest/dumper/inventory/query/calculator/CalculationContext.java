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

package org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.calculator;

import lombok.Getter;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.PipelineDatabaseResources;

import java.util.Deque;
import java.util.LinkedList;

/**
 * 由 {@link AbstractRecordTableInventoryCalculator#prepareCalculationContext} 创建，用于在该次处理过程中传递上下文。
 * Calculation context.
 *
 * @param <C> the type of record
 */
@Getter
public final class CalculationContext<C> implements AutoCloseable {
    
    private final PipelineDatabaseResources databaseResources = new PipelineDatabaseResources();
    
    private final Deque<C> recordDeque = new LinkedList<>();
    
    /**
     * 对 {@code databaseResources} 执行关闭资源操作.
     */
    @Override
    public void close() {
        databaseResources.close();
        recordDeque.clear();
    }
}

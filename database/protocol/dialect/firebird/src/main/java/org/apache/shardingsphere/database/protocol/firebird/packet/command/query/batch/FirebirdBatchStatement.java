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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 数据库线协议中的{@code FirebirdBatchStatement}，保存{@code statementHandle}、{@code columnDescriptors}、{@code bufferSize}。
 * Firebird batch statement metadata.
 */
@RequiredArgsConstructor
@Getter
public final class FirebirdBatchStatement {
    
    private final int statementHandle;
    
    private final List<FirebirdBatchColumnDescriptor> columnDescriptors;
    
    private final long bufferSize;
    
    private final boolean recordCounts;
    
    private final boolean multiError;
    
    private final List<List<Object>> parameterValues = new ArrayList<>();
    
    private long accumulatedSize;
    
    public FirebirdBatchStatement(final int statementHandle) {
        this(statementHandle, Collections.emptyList(), 0L, false, false);
    }
    
    public FirebirdBatchStatement(final int statementHandle, final List<FirebirdBatchColumnDescriptor> columnDescriptors, final long bufferSize) {
        this(statementHandle, columnDescriptors, bufferSize, false, false);
    }
    
    /**
     * 将调用交给 {@code parameterValues.add}。
     * Add batched parameter values.
     * @param values 值集合 (parameter values to add)
     */
    public void addParameterValues(final List<Object> values) {
        parameterValues.add(values);
    }
    
    /**
     * 添加大小。
     * Add accumulated batch message size in bytes.
     * @param size 大小 (size in bytes to add)
     */
    public void addSize(final long size) {
        accumulatedSize += size;
    }
    
    /**
     * 对 {@code parameterValues} 执行清空已有条目操作。
     * Reset accumulated batch state.
     */
    public void reset() {
        parameterValues.clear();
        accumulatedSize = 0;
    }
}

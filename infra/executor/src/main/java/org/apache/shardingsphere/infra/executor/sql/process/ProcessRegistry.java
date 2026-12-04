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

package org.apache.shardingsphere.infra.executor.sql.process;

import com.google.common.base.Strings;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.connection.SQLExecutionInterruptedException;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 物理 SQL 执行中的{@code ProcessRegistry}，保存{@code processes}。
 * Process registry.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProcessRegistry {
    
    private static final ProcessRegistry INSTANCE = new ProcessRegistry();
    
    private final Map<String, Process> processes = new ConcurrentHashMap<>();
    
    /**
     * 返回当前保存的 {@code INSTANCE}。
     * Get process registry.
     *
     * @return got instance
     */
    @HighFrequencyInvocation
    public static ProcessRegistry getInstance() {
        return INSTANCE;
    }
    
    /**
     * Put process.
     *
     * @param process process
     */
    @HighFrequencyInvocation
    public void add(final Process process) {
        if (isSameExecutionProcess(process)) {
            merge(processes.get(process.getId()), process);
        } else {
            processes.put(process.getId(), process);
        }
    }
    
    private boolean isSameExecutionProcess(final Process process) {
        return !Strings.isNullOrEmpty(process.getSql()) && processes.containsKey(process.getId()) && processes.get(process.getId()).getSql().equalsIgnoreCase(process.getSql());
    }
    
    /**
     * 上层入口见 {@link #add}.
     *
     * @param oldProcess old process
     * @param newProcess new process
     */
    private void merge(final Process oldProcess, final Process newProcess) {
        ShardingSpherePreconditions.checkState(!oldProcess.isInterrupted(), SQLExecutionInterruptedException::new);
        oldProcess.getTotalUnitCount().addAndGet(newProcess.getTotalUnitCount().get());
        oldProcess.getCompletedUnitCount().addAndGet(newProcess.getCompletedUnitCount().get());
        oldProcess.getIdle().set(newProcess.getIdle().get());
        oldProcess.getInterrupted().compareAndSet(false, newProcess.getInterrupted().get());
        oldProcess.getProcessStatements().putAll(newProcess.getProcessStatements());
    }
    
    /**
     * 取 {@code processes.get} 的返回值作为本次调用结果。
     * Get process.
     *
     * @param id 标识 (process ID)
     * @return process
     */
    @HighFrequencyInvocation
    public Process get(final String id) {
        return processes.get(id);
    }
    
    /**
     * 将调用交给 {@code processes.remove}。
     * Remove process.
     *
     * @param id 标识 (process ID)
     */
    @HighFrequencyInvocation
    public void remove(final String id) {
        processes.remove(id);
    }
    
    /**
     * 取 {@code processes.values} 的返回值作为本次调用结果。
     * List all processes.
     *
     * @return all processes
     */
    public Collection<Process> listAll() {
        return processes.values();
    }
    
    /**
     * Kill process.
     *
     * @param processId process ID
     * @throws SQLException SQL exception
     */
    public void kill(final String processId) throws SQLException {
        Process process = getInstance().get(processId);
        if (null != process) {
            process.kill();
        }
    }
}

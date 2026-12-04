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
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupReportContext;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.SQLExecutionUnit;
import org.apache.shardingsphere.infra.metadata.user.Grantee;
import org.apache.shardingsphere.infra.session.query.QueryContext;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 从 {@link #getProcessId} 可进入物理 SQL 执行的处理逻辑。
 * Process engine.
 */
@HighFrequencyInvocation
public final class ProcessEngine {
    
    /**
     * Connect.
     *
     * @param databaseName database name
     * @return process ID
     */
    public String connect(final String databaseName) {
        return connect(new ExecutionGroupReportContext(getProcessId(), databaseName));
    }
    
    /**
     * Connect.
     *
     * @param databaseName database name
     * @param grantee grantee
     * @return process ID
     */
    public String connect(final String databaseName, final Grantee grantee) {
        return connect(new ExecutionGroupReportContext(getProcessId(), databaseName, grantee));
    }
    
    /**
     * 处理 {@code connect} 时使用 {@link ExecutionGroupContext}、{@link Process}.
     *
     * @param reportContext report context
     * @return {@code String} 类型的结果
     */
    private String connect(final ExecutionGroupReportContext reportContext) {
        ExecutionGroupContext<? extends SQLExecutionUnit> executionGroupContext = new ExecutionGroupContext<>(Collections.emptyList(), reportContext);
        ProcessRegistry.getInstance().add(new Process(executionGroupContext));
        return executionGroupContext.getReportContext().getProcessId();
    }
    
    /**
     * 从新建的 {@code UUID} 开始计算，返回表达式最终取 {@code replace} 的结果，类型为 {@code String}.
     *
     * @return 本次执行的过程标识
     */
    private String getProcessId() {
        return new UUID(ThreadLocalRandom.current().nextLong(), ThreadLocalRandom.current().nextLong()).toString().replace("-", "");
    }
    
    /**
     * Disconnect.
     *
     * @param processId process ID
     */
    public void disconnect(final String processId) {
        ProcessRegistry.getInstance().remove(processId);
    }
    
    /**
     * Execute SQL.
     *
     * @param executionGroupContext execution group context
     * @param queryContext query context
     */
    public void executeSQL(final ExecutionGroupContext<? extends SQLExecutionUnit> executionGroupContext, final QueryContext queryContext) {
        ProcessRegistry.getInstance().add(new Process(queryContext.getSql(), executionGroupContext));
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(processId)}时提前结束本次处理。
     * Complete SQL unit execution.
     *
     * @param executionUnit 目标数据源及其物理 SQL 单元 (execution unit)
     * @param processId 本次执行的过程标识 (process ID)
     */
    public void completeSQLUnitExecution(final SQLExecutionUnit executionUnit, final String processId) {
        if (Strings.isNullOrEmpty(processId)) {
            return;
        }
        Process process = ProcessRegistry.getInstance().get(processId);
        if (null == process) {
            return;
        }
        process.completeExecutionUnit();
        process.removeProcessStatement(executionUnit.getExecutionUnit());
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(processId)}时提前结束本次处理。
     * Complete SQL execution.
     *
     * @param processId 本次执行的过程标识 (process ID)
     */
    public void completeSQLExecution(final String processId) {
        if (Strings.isNullOrEmpty(processId)) {
            return;
        }
        Process process = ProcessRegistry.getInstance().get(processId);
        if (null == process) {
            return;
        }
        ExecutionGroupContext<? extends SQLExecutionUnit> executionGroupContext = new ExecutionGroupContext<>(
                Collections.emptyList(), new ExecutionGroupReportContext(processId, process.getDatabaseName(), new Grantee(process.getUsername(), process.getHostname())));
        ProcessRegistry.getInstance().add(new Process(executionGroupContext));
    }
}

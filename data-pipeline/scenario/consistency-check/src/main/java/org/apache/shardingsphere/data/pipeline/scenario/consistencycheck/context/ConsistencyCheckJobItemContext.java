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

package org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.context;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.ConsistencyCheckJobItemProgressContext;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineJobItemContext;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineProcessContext;
import org.apache.shardingsphere.data.pipeline.core.job.JobStatus;
import org.apache.shardingsphere.data.pipeline.core.job.progress.ConsistencyCheckJobItemProgress;
import org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.config.ConsistencyCheckJobConfiguration;

import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.ConsistencyCheckJobExecutorCallback#buildJobItemContext} 创建，用于在该次处理过程中传递上下文。
 * Consistency check job item context.
 */
@Getter
@Setter
public final class ConsistencyCheckJobItemContext implements PipelineJobItemContext {
    
    /** 作业标识.  */
    private final String jobId;
    
    private final int shardingItem;
    
    /** 数据源名称.  */
    private String dataSourceName;
    
    private volatile boolean stopping;
    
    private final ConsistencyCheckJobConfiguration jobConfig;
    
    private final ConsistencyCheckJobItemProgressContext progressContext;
    
    private final ConsistencyCheckProcessContext processContext;
    
    /**
     * 初始化 {@code processContext}，由 {@code ConsistencyCheckProcessContext} 承担该对象内的相应职责.
     *
     * @param jobConfig 作业配置
     * @param shardingItem 分片条目
     * @param status 状态
     * @param jobItemProgress 作业分片进度
     */
    public ConsistencyCheckJobItemContext(final ConsistencyCheckJobConfiguration jobConfig, final int shardingItem, final JobStatus status, final ConsistencyCheckJobItemProgress jobItemProgress) {
        this.jobConfig = jobConfig;
        jobId = jobConfig.getJobId();
        this.shardingItem = shardingItem;
        progressContext = new ConsistencyCheckJobItemProgressContext(jobId, shardingItem, jobConfig.getSourceDatabaseType().getType());
        progressContext.setStatus(status);
        if (null != jobItemProgress) {
            progressContext.getCheckedRecordsCount().set(Optional.ofNullable(jobItemProgress.getCheckedRecordsCount()).orElse(0L));
            progressContext.getTableCheckRangePositions().addAll(jobItemProgress.getTableCheckRangePositions());
        }
        processContext = new ConsistencyCheckProcessContext(jobId);
    }
    
    /**
     * 取 {@code progressContext.getStatus} 的返回值作为本次调用结果.
     *
     * @see PipelineJobItemContext#getStatus
     */
    @Override
    public JobStatus getStatus() {
        return progressContext.getStatus();
    }
    
    /**
     * 将调用交给 {@code progressContext.setStatus}.
     *
     * @see PipelineJobItemContext#setStatus
     */
    @Override
    public void setStatus(final JobStatus status) {
        progressContext.setStatus(status);
    }
    
    /**
     * 返回处理上下文.
     *
     * @see PipelineJobItemContext#getJobProcessContext
     */
    @Override
    public PipelineProcessContext getJobProcessContext() {
        return processContext;
    }
    
    /**
     * 创建 {@link ConsistencyCheckJobItemProgress} 作为返回值.
     *
     * @see PipelineJobItemContext#toProgress
     */
    @Override
    public ConsistencyCheckJobItemProgress toProgress() {
        return new ConsistencyCheckJobItemProgress(progressContext);
    }
}

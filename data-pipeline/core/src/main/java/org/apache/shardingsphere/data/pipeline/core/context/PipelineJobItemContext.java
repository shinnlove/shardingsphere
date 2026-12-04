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

package org.apache.shardingsphere.data.pipeline.core.context;

import org.apache.shardingsphere.data.pipeline.core.job.JobStatus;
import org.apache.shardingsphere.data.pipeline.core.job.config.PipelineJobConfiguration;
import org.apache.shardingsphere.data.pipeline.core.job.progress.PipelineJobItemProgress;

/**
 * 定义 数据管道中的扩展契约。可从实现 {@link TransmissionJobItemContext} 进入具体处理。
 * Pipeline job item context.
 */
public interface PipelineJobItemContext {
    
    /**
     * 取得作业标识。
     * Get job id.
     *
     * @return job id
     */
    String getJobId();
    
    /**
     * 取得分片条目。
     * Get sharding item.
     *
     * @return sharding item
     */
    int getShardingItem();
    
    /**
     * 取得数据源名。
     * Get data source name.
     *
     * @return data source name
     */
    String getDataSourceName();
    
    /**
     * 取得状态。
     * Get job status.
     *
     * @return job status
     */
    JobStatus getStatus();
    
    /**
     * 设置状态。
     * Set job status.
     *
     * @param status 状态 (job status)
     */
    void setStatus(JobStatus status);
    
    /**
     * 取得作业配置。
     * Get job configuration.
     *
     * @return job configuration
     */
    PipelineJobConfiguration getJobConfig();
    
    /**
     * Get job process context.
     *
     * @return job process context
     */
    PipelineProcessContext getJobProcessContext();
    
    /**
     * Set stopping.
     * @param stopping stopping
     */
    void setStopping(boolean stopping);
    
    /**
     * Get stopping.
     * @return stopping
     */
    boolean isStopping();
    
    /**
     * Convert to pipeline job item progress.
     *
     * @return converted pipeline job item progress
     */
    PipelineJobItemProgress toProgress();
}

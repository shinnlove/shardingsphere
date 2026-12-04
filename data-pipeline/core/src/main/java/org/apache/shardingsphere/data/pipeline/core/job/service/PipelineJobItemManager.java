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

package org.apache.shardingsphere.data.pipeline.core.job.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineJobItemContext;
import org.apache.shardingsphere.data.pipeline.core.job.JobStatus;
import org.apache.shardingsphere.data.pipeline.core.job.api.PipelineAPIFactory;
import org.apache.shardingsphere.data.pipeline.core.job.id.PipelineJobIdUtils;
import org.apache.shardingsphere.data.pipeline.core.job.progress.PipelineJobItemProgress;
import org.apache.shardingsphere.data.pipeline.core.job.progress.yaml.config.YamlPipelineJobItemProgressConfiguration;
import org.apache.shardingsphere.data.pipeline.core.job.progress.yaml.swapper.YamlPipelineJobItemProgressSwapper;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;

import java.util.Optional;

/**
 * 由 {@link PipelineJobManager#resume} 构造。
 * Pipeline job item manager.
 * 
 * @param <T> type of pipeline job item progress
 */
@Slf4j
public final class PipelineJobItemManager<T extends PipelineJobItemProgress> {
    
    private final YamlPipelineJobItemProgressSwapper<YamlPipelineJobItemProgressConfiguration, T> swapper;
    
    @SuppressWarnings({"rawtypes", "unchecked"})
    public PipelineJobItemManager(final YamlPipelineJobItemProgressSwapper swapper) {
        this.swapper = swapper;
    }
    
    /**
     * 更新状态。
     * Update job item status.
     *
     * @param jobId 作业标识 (job id)
     * @param shardingItem 分片条目 (sharding item)
     * @param status 状态 (status)
     */
    public void updateStatus(final String jobId, final int shardingItem, final JobStatus status) {
        Optional<T> jobItemProgress = getProgress(jobId, shardingItem);
        if (!jobItemProgress.isPresent()) {
            log.info("Skip update status for non-existent job item progress, jobId={}, shardingItem={}, status={}", jobId, shardingItem, status);
            return;
        }
        jobItemProgress.get().setStatus(status);
        PipelineAPIFactory.getPipelineGovernanceFacade(PipelineJobIdUtils.parseContextKey(jobId))
                .getJobItemFacade().getProcess().update(jobId, shardingItem, YamlEngine.marshal(swapper.swapToYamlConfiguration(jobItemProgress.get())));
    }
    
    /**
     * 取得进度。
     * Get job item progress.
     *
     * @param jobId 作业标识 (job id)
     * @param shardingItem 分片条目 (sharding item)
     * @return job item progress
     */
    public Optional<T> getProgress(final String jobId, final int shardingItem) {
        return PipelineAPIFactory.getPipelineGovernanceFacade(PipelineJobIdUtils.parseContextKey(jobId)).getJobItemFacade().getProcess().load(jobId, shardingItem)
                .map(optional -> swapper.swapToObject(YamlEngine.unmarshal(optional, swapper.getYamlProgressClass(), true)));
    }
    
    /**
     * 持久化进度。
     * Persist job item progress.
     *
     * @param jobItemContext 作业分片上下文 (job item context)
     */
    public void persistProgress(final PipelineJobItemContext jobItemContext) {
        PipelineAPIFactory.getPipelineGovernanceFacade(PipelineJobIdUtils.parseContextKey(jobItemContext.getJobId()))
                .getJobItemFacade().getProcess().persist(jobItemContext.getJobId(), jobItemContext.getShardingItem(), convertProgressYamlContent(jobItemContext));
    }
    
    /**
     * 更新进度。
     * Update job item progress.
     *
     * @param jobItemContext 作业分片上下文 (job item context)
     */
    public void updateProgress(final PipelineJobItemContext jobItemContext) {
        PipelineAPIFactory.getPipelineGovernanceFacade(PipelineJobIdUtils.parseContextKey(jobItemContext.getJobId()))
                .getJobItemFacade().getProcess().update(jobItemContext.getJobId(), jobItemContext.getShardingItem(), convertProgressYamlContent(jobItemContext));
    }
    
    /**
     * 由 {@link #persistProgress} 和 {@link #updateProgress} 复用该处理步骤.
     *
     * @param jobItemContext 作业分片上下文
     * @return {@code String} 类型的结果
     */
    @SuppressWarnings("unchecked")
    private String convertProgressYamlContent(final PipelineJobItemContext jobItemContext) {
        return YamlEngine.marshal(swapper.swapToYamlConfiguration((T) jobItemContext.toProgress()));
    }
}

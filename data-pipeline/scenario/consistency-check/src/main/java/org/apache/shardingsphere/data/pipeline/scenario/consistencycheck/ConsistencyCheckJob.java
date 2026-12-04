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

package org.apache.shardingsphere.data.pipeline.scenario.consistencycheck;

import org.apache.shardingsphere.data.pipeline.core.job.PipelineJob;
import org.apache.shardingsphere.data.pipeline.core.job.engine.PipelineJobRunnerManager;
import org.apache.shardingsphere.data.pipeline.core.job.executor.DistributedPipelineJobExecutor;
import org.apache.shardingsphere.elasticjob.api.ShardingContext;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.metadata.processor.ConsistencyCheckJobConfigurationChangedProcessor#createJob} 构造。调用方可通过
 * {@link PipelineJob} 的契约使用该实现。
 * Consistency check job.
 */
public final class ConsistencyCheckJob implements PipelineJob {
    
    private final DistributedPipelineJobExecutor executor;
    
    public ConsistencyCheckJob() {
        executor = new DistributedPipelineJobExecutor(new ConsistencyCheckJobExecutorCallback());
    }
    
    /**
     * 取 {@code executor.getJobRunnerManager} 的返回值作为本次调用结果.
     *
     * @see PipelineJob#getJobRunnerManager
     */
    @Override
    public PipelineJobRunnerManager getJobRunnerManager() {
        return executor.getJobRunnerManager();
    }
    
    /**
     * 将调用交给 {@code executor.execute}.
     */
    @Override
    public void execute(final ShardingContext shardingContext) {
        executor.execute(shardingContext);
    }
}

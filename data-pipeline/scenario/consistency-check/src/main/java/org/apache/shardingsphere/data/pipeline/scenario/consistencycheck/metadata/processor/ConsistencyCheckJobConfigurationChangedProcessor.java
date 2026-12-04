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

package org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.metadata.processor;

import org.apache.shardingsphere.data.pipeline.core.job.PipelineJob;
import org.apache.shardingsphere.data.pipeline.core.metadata.node.config.processor.JobConfigurationChangedProcessor;
import org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.ConsistencyCheckJob;
import org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.config.ConsistencyCheckJobConfiguration;

/**
 * 通过 {@link JobConfigurationChangedProcessor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "CONSISTENCY_CHECK"}。
 * Consistency check job configuration changed processor.
 */
public final class ConsistencyCheckJobConfigurationChangedProcessor implements JobConfigurationChangedProcessor<ConsistencyCheckJobConfiguration> {
    
    /**
     * 创建 {@link ConsistencyCheckJob} 作为返回值.
     *
     * @see JobConfigurationChangedProcessor#createJob
     */
    @Override
    public PipelineJob createJob(final ConsistencyCheckJobConfiguration jobConfig) {
        return new ConsistencyCheckJob();
    }
    
    /**
     * 此实现的类型标识为 {@code "CONSISTENCY_CHECK"}.
     *
     * @see JobConfigurationChangedProcessor#getType
     */
    @Override
    public String getType() {
        return "CONSISTENCY_CHECK";
    }
}

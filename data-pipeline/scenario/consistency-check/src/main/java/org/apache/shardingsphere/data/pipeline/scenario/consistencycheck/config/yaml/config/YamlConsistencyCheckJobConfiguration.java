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

package org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.config.yaml.config;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.data.pipeline.core.job.config.yaml.config.YamlPipelineJobConfiguration;

import java.util.Properties;

/**
 * 保存 {@code ConsistencyCheckJob} 的 YAML 配置形态。可在
 * {@link org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.config.yaml.swapper.YamlConsistencyCheckJobConfigurationSwapper#swapToYamlConfiguration} 查看构造位置。
 * Consistency check job configuration for YAML.
 */
@Getter
@Setter
public final class YamlConsistencyCheckJobConfiguration implements YamlPipelineJobConfiguration {
    
    /** 作业标识.  */
    private String jobId;
    
    private String parentJobId;
    
    private String algorithmTypeName;
    
    private Properties algorithmProps;
    
    private String sourceDatabaseType;
    
    /**
     * 此实现直接抛出 {@code UnsupportedOperationException}.
     *
     * @see YamlPipelineJobConfiguration#getDatabaseName
     */
    @Override
    public String getDatabaseName() {
        throw new UnsupportedOperationException("");
    }
}

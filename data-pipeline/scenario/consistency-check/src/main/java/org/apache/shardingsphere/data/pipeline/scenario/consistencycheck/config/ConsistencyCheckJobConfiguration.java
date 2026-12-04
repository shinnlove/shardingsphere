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

package org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.data.pipeline.core.job.config.PipelineJobConfiguration;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;

import java.util.Properties;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.scenario.consistencycheck.api.ConsistencyCheckJobAPI#start} 构造。调用方可通过 {@link PipelineJobConfiguration} 的契约使用该实现。
 * Consistency check job configuration.
 */
@RequiredArgsConstructor
@Getter
@ToString
public final class ConsistencyCheckJobConfiguration implements PipelineJobConfiguration {
    
    /** 作业标识.  */
    private final String jobId;
    
    private final String parentJobId;
    
    private final String algorithmTypeName;
    
    private final Properties algorithmProps;
    
    private final DatabaseType sourceDatabaseType;
    
    /**
     * 返回固定值 {@code 1}.
     *
     * @see PipelineJobConfiguration#getJobShardingCount
     */
    @Override
    public int getJobShardingCount() {
        return 1;
    }
}

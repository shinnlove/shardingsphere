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

package org.apache.shardingsphere.data.pipeline.scenario.migration.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.data.pipeline.api.PipelineDataSourceConfiguration;
import org.apache.shardingsphere.data.pipeline.core.datanode.JobDataNodeLine;
import org.apache.shardingsphere.data.pipeline.core.job.config.PipelineJobConfiguration;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;

import java.util.List;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.scenario.migration.api.MigrationJobAPI#buildJobConfiguration} 构造。调用方可通过 {@link PipelineJobConfiguration} 的契约使用该实现。
 * Migration job configuration.
 */
@RequiredArgsConstructor
@Getter
@ToString(exclude = {"sources", "target"})
public final class MigrationJobConfiguration implements PipelineJobConfiguration {
    
    /** 作业标识.  */
    private final String jobId;
    
    private final String targetDatabaseName;
    
    private final DatabaseType sourceDatabaseType;
    
    private final DatabaseType targetDatabaseType;
    
    private final Map<String, PipelineDataSourceConfiguration> sources;
    
    private final PipelineDataSourceConfiguration target;
    
    private final List<String> targetTableNames;
    
    /**
     * Map {logic table names, schema name}.
     */
    private final Map<String, String> targetTableSchemaMap;
    
    private final JobDataNodeLine tablesFirstDataNodes;
    
    private final List<JobDataNodeLine> jobShardingDataNodes;
    
    private final int concurrency;
    
    private final int retryTimes;
    
    /**
     * 取 {@code jobShardingDataNodes.size} 的返回值作为本次调用结果.
     *
     * @see PipelineJobConfiguration#getJobShardingCount
     */
    @Override
    public int getJobShardingCount() {
        return jobShardingDataNodes.size();
    }
    
    /**
     * 取 {@code jobShardingDataNodes.get} 的返回值作为本次调用结果。
     * Get job data node line.
     *
     * @param jobShardingItem 作业分片条目 (job sharding item)
     * @return job data node line
     */
    public JobDataNodeLine getJobDataNodeLine(final int jobShardingItem) {
        return jobShardingDataNodes.get(jobShardingItem);
    }
}

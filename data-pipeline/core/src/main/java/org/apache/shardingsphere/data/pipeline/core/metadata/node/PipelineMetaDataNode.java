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

package org.apache.shardingsphere.data.pipeline.core.metadata.node;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.regex.Pattern;

/**
 * 从 {@link #getMetaDataDataSourcesPath} 可进入数据管道的处理逻辑。
 * Pipeline meta data node.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PipelineMetaDataNode {
    
    private static final String JOB_PATTERN_PREFIX = PipelineNodePath.DATA_PIPELINE_ROOT + "/jobs/(j\\d{2}\\d{2}[0-9a-z]+)";
    
    public static final Pattern CONFIG_PATTERN = Pattern.compile(JOB_PATTERN_PREFIX + "/config");
    
    public static final Pattern BARRIER_PATTERN = Pattern.compile(JOB_PATTERN_PREFIX + "/barrier/(enable|disable)/\\d+");
    
    /**
     * 取得元数据数据源集合路径。
     * Get meta data data sources path.
     *
     * @param jobType 作业类型 (job type)
     * @return data sources path
     */
    public static String getMetaDataDataSourcesPath(final String jobType) {
        return String.join("/", getMetaDataRootPath(jobType), "data_sources");
    }
    
    /**
     * 由 {@link #getMetaDataDataSourcesPath} 和 {@link #getMetaDataProcessConfigPath} 复用该处理步骤.
     *
     * @param jobType 作业类型
     * @return {@code String} 类型的结果
     */
    private static String getMetaDataRootPath(final String jobType) {
        return null == jobType
                ? String.join("/", PipelineNodePath.DATA_PIPELINE_ROOT, "metadata")
                : String.join("/", PipelineNodePath.DATA_PIPELINE_ROOT, jobType.toLowerCase(), "metadata");
    }
    
    /**
     * Get meta data process configuration path.
     *
     * @param jobType job type
     * @return data sources path
     */
    public static String getMetaDataProcessConfigPath(final String jobType) {
        return String.join("/", getMetaDataRootPath(jobType), "process_config");
    }
    
    /**
     * 取 {@code getJobsPath} 的返回值作为本次调用结果。
     * Get ElasticJob namespace.
     *
     * @return namespace
     */
    public static String getElasticJobNamespace() {
        // ElasticJob will persist job to namespace
        return getJobsPath();
    }
    
    /**
     * 取 {@code String.join} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    private static String getJobsPath() {
        return String.join("/", PipelineNodePath.DATA_PIPELINE_ROOT, "jobs");
    }
    
    /**
     * 由 {@link #getJobOffsetPath} 和 {@link #getJobConfigurationPath} 复用该处理步骤。
     * Get job root path.
     *
     * @param jobId 作业标识 (job id.)
     * @return root path
     */
    public static String getJobRootPath(final String jobId) {
        return String.join("/", getJobsPath(), jobId);
    }
    
    /**
     * 取得作业偏移量条目路径。
     * Get job offset item path.
     *
     * @param jobId 作业标识 (job id)
     * @param shardingItem 分片条目 (sharding item)
     * @return job offset path
     */
    public static String getJobOffsetItemPath(final String jobId, final int shardingItem) {
        return String.join("/", getJobOffsetPath(jobId), Integer.toString(shardingItem));
    }
    
    /**
     * 取得作业偏移量路径。
     * Get job offset path.
     *
     * @param jobId 作业标识 (job id)
     * @return job offset path
     */
    public static String getJobOffsetPath(final String jobId) {
        return String.join("/", getJobRootPath(jobId), "offset");
    }
    
    /**
     * 取得作业配置路径。
     * Get job configuration path.
     *
     * @param jobId 作业标识 (job id)
     * @return job configuration path
     */
    public static String getJobConfigurationPath(final String jobId) {
        return String.join("/", getJobRootPath(jobId), "config");
    }
    
    /**
     * Get latest check job id path.
     *
     * @param jobId job id
     * @return latest check job id path
     */
    public static String getLatestCheckJobIdPath(final String jobId) {
        return String.join("/", getJobRootPath(jobId), "check", "latest_job_id");
    }
    
    /**
     * 取得检查作业结果路径。
     * Get check job result path.
     *
     * @param jobId 作业标识 (job id)
     * @param checkJobId 检查作业标识 (check job id)
     * @return check latest result path
     */
    public static String getCheckJobResultPath(final String jobId, final String checkJobId) {
        return String.join("/", getCheckJobIdsRootPath(jobId), checkJobId);
    }
    
    /**
     * Get check job ids root path.
     *
     * @param jobId job id
     * @return check job ids root path
     */
    public static String getCheckJobIdsRootPath(final String jobId) {
        return String.join("/", getJobRootPath(jobId), "check", "job_ids");
    }
    
    /**
     * Get job barrier enable path.
     *
     * @param jobId job id
     * @return job barrier enable path
     */
    public static String getJobBarrierEnablePath(final String jobId) {
        return String.join("/", getJobRootPath(jobId), "barrier", "enable");
    }
    
    /**
     * Get job barrier disable path.
     *
     * @param jobId job id
     * @return job barrier disable path
     */
    public static String getJobBarrierDisablePath(final String jobId) {
        return String.join("/", getJobRootPath(jobId), "barrier", "disable");
    }
    
    /**
     * 取得作业条目错误消息路径。
     * Get job item error msg.
     *
     * @param jobId 作业标识 (job id)
     * @param shardingItem 分片条目 (sharding item)
     * @return job item error msg
     */
    public static String getJobItemErrorMessagePath(final String jobId, final int shardingItem) {
        return String.join("/", getJobRootPath(jobId), "error", Integer.toString(shardingItem));
    }
}

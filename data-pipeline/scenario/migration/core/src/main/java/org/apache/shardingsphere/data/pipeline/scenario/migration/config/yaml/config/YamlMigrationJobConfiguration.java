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

package org.apache.shardingsphere.data.pipeline.scenario.migration.config.yaml.config;

import com.google.common.base.Preconditions;
import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.data.pipeline.core.datasource.yaml.config.YamlPipelineDataSourceConfiguration;
import org.apache.shardingsphere.data.pipeline.core.job.config.yaml.config.YamlPipelineJobConfiguration;

import java.util.List;
import java.util.Map;

/**
 * 保存 {@code MigrationJob} 的 YAML 配置形态。可在
 * {@link org.apache.shardingsphere.data.pipeline.scenario.migration.config.yaml.swapper.YamlMigrationJobConfigurationSwapper#swapToYamlConfiguration} 查看构造位置。
 * Migration job configuration for YAML.
 */
@Getter
@Setter
public final class YamlMigrationJobConfiguration implements YamlPipelineJobConfiguration {
    
    /** 作业标识.  */
    private String jobId;
    
    private String targetDatabaseName;
    
    private String sourceDatabaseType;
    
    private String targetDatabaseType;
    
    private Map<String, YamlPipelineDataSourceConfiguration> sources;
    
    private YamlPipelineDataSourceConfiguration target;
    
    private List<String> targetTableNames;
    
    /**
     * Map{logic table names, schema name}.
     */
    private Map<String, String> targetTableSchemaMap;
    
    private String tablesFirstDataNodes;
    
    private List<String> jobShardingDataNodes;
    
    private int concurrency = 3;
    
    private int retryTimes = 3;
    
    /**
     * 返回目标逻辑数据库名称.
     *
     * @see YamlPipelineJobConfiguration#getDatabaseName
     */
    @Override
    public String getDatabaseName() {
        return targetDatabaseName;
    }
    
    /**
     * 设置来源集合。
     * Set sources.
     *
     * @param sources 来源集合 (source configurations)
     */
    public void setSources(final Map<String, YamlPipelineDataSourceConfiguration> sources) {
        sources.values().forEach(this::checkParameters);
        this.sources = sources;
    }
    
    /**
     * 设置目标。
     * Set target.
     *
     * @param target 目标 (target configuration)
     */
    public void setTarget(final YamlPipelineDataSourceConfiguration target) {
        checkParameters(target);
        this.target = target;
    }
    
    /**
     * 检查参数列表.
     *
     * @param yamlConfig YAML 配置对象
     */
    private void checkParameters(final YamlPipelineDataSourceConfiguration yamlConfig) {
        Preconditions.checkNotNull(yamlConfig);
        Preconditions.checkNotNull(yamlConfig.getType());
        Preconditions.checkNotNull(yamlConfig.getParameter());
    }
}

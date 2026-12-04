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

package org.apache.shardingsphere.mode.manager.builder;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.config.database.DatabaseConfiguration;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.instance.metadata.InstanceMetaData;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.Map;
import java.util.Properties;

/**
 * 运行模式与元数据治理中的{@code ContextManagerBuilderParameter}，保存运行模式配置、数据库配置集合、{@code globalDataSources}。
 * Context manager builder parameter.
 */
@RequiredArgsConstructor
@Getter
public final class ContextManagerBuilderParameter {
    
    @Getter(AccessLevel.NONE)
    private final ModeConfiguration modeConfig;
    
    private final Map<String, DatabaseConfiguration> databaseConfigs;
    
    private final Map<String, DataSource> globalDataSources;
    
    private final Collection<RuleConfiguration> globalRuleConfigs;
    
    /** 配置属性.  */
    private final Properties props;
    
    private final InstanceMetaData instanceMetaData;
    
    /**
     * 取得模式配置。
     * Get mode configuration.
     *
     * @return mode configuration
     */
    public ModeConfiguration getModeConfiguration() {
        return null == modeConfig ? new ModeConfiguration("Standalone", null) : modeConfig;
    }
}

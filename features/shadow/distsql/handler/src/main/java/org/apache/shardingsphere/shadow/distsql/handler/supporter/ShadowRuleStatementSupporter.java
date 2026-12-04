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

package org.apache.shardingsphere.shadow.distsql.handler.supporter;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.shadow.config.ShadowRuleConfiguration;
import org.apache.shardingsphere.shadow.config.table.ShadowTableConfiguration;
import org.apache.shardingsphere.shadow.distsql.segment.ShadowAlgorithmSegment;
import org.apache.shardingsphere.shadow.distsql.segment.ShadowRuleSegment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 从 {@link #getDataSources} 可进入影子库的处理逻辑。
 * Shadow rule statement supporter.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShadowRuleStatementSupporter {
    
    /**
     * 取得规则名称集合。
     * Get rule names from the shadow rule configuration.
     *
     * @param ruleConfig 规则配置 (shadow rule configuration)
     * @return rule names
     */
    public static List<String> getRuleNames(final ShadowRuleConfiguration ruleConfig) {
        return null == ruleConfig ? Collections.emptyList() : getDataSources(ruleConfig);
    }
    
    /**
     * 取得规则名称集合。
     * Get rule names from the segments.
     *
     * @param segments 片段集合 (shadow rule segments)
     * @return rule names
     */
    public static List<String> getRuleNames(final Collection<ShadowRuleSegment> segments) {
        return segments.isEmpty() ? Collections.emptyList() : segments.stream().map(ShadowRuleSegment::getRuleName).collect(Collectors.toList());
    }
    
    /**
     * 取得数据源集合.
     *
     * @param ruleConfig 规则配置
     * @return 数据源集合
     */
    private static List<String> getDataSources(final ShadowRuleConfiguration ruleConfig) {
        List<String> result = new LinkedList<>();
        ruleConfig.getDataSources().forEach(each -> result.add(each.getName()));
        return result;
    }
    
    /**
     * 取得存储单元名称集合。
     * Get storage unit names from the segments.
     *
     * @param segments 片段集合 (shadow rule segments)
     * @return storage unit names
     */
    public static List<String> getStorageUnitNames(final Collection<ShadowRuleSegment> segments) {
        return segments.isEmpty()
                ? Collections.emptyList()
                : segments.stream().map(each -> Arrays.asList(each.getSource(), each.getShadow())).flatMap(Collection::stream).filter(Objects::nonNull).collect(Collectors.toList());
    }
    
    /**
     * 取得算法名称集合。
     * Get the algorithm names from the shadow rule configuration.
     *
     * @param ruleConfig 规则配置 (shadow rule configuration)
     * @return algorithm names
     */
    public static List<String> getAlgorithmNames(final ShadowRuleConfiguration ruleConfig) {
        return null == ruleConfig ? Collections.emptyList() : new ArrayList<>(ruleConfig.getShadowAlgorithms().keySet());
    }
    
    /**
     * 取得算法名称集合。
     * Get the algorithm names from the rules.
     *
     * @param segments 片段集合 (shadow rule segments)
     * @return algorithm names
     */
    public static List<String> getAlgorithmNames(final Collection<ShadowRuleSegment> segments) {
        return segments.isEmpty()
                ? Collections.emptyList()
                : segments.stream().flatMap(each -> each.getShadowTableRules().values().stream()).flatMap(Collection::stream)
                        .map(ShadowAlgorithmSegment::getAlgorithmName).collect(Collectors.toList());
    }
    
    /**
     * 合并配置。
     * Merge configuration.
     *
     * @param existingTableConfig existing shadow table configuration
     * @param newTableConfig 新表配置 (new shadow table configuration)
     * @return shadow table configuration
     */
    public static ShadowTableConfiguration mergeConfiguration(final ShadowTableConfiguration existingTableConfig, final ShadowTableConfiguration newTableConfig) {
        existingTableConfig.getDataSourceNames().addAll(newTableConfig.getDataSourceNames());
        existingTableConfig.getShadowAlgorithmNames().addAll(newTableConfig.getShadowAlgorithmNames());
        return existingTableConfig;
    }
}

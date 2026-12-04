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

package org.apache.shardingsphere.shadow.rule.changed;

import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.algorithm.core.processor.AlgorithmChangedProcessor;
import org.apache.shardingsphere.mode.spi.rule.RuleChangedItemType;
import org.apache.shardingsphere.shadow.config.ShadowRuleConfiguration;
import org.apache.shardingsphere.shadow.rule.ShadowRule;

import java.util.Map;

/**
 * 通过 {@link org.apache.shardingsphere.mode.spi.rule.RuleItemConfigurationChangedProcessor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code new RuleChangedItemType("shadow", "shadow_algorithms")}。
 * Shadow algorithm changed processor.
 */
public final class ShadowAlgorithmChangedProcessor extends AlgorithmChangedProcessor<ShadowRuleConfiguration> {
    
    public ShadowAlgorithmChangedProcessor() {
        super(ShadowRule.class);
    }
    
    /**
     * 创建 {@link ShadowRuleConfiguration} 作为返回值.
     *
     * @see AlgorithmChangedProcessor#createEmptyRuleConfiguration
     */
    @Override
    protected ShadowRuleConfiguration createEmptyRuleConfiguration() {
        return new ShadowRuleConfiguration();
    }
    
    /**
     * 取 {@code currentRuleConfig.getShadowAlgorithms} 的返回值作为本次调用结果.
     *
     * @see AlgorithmChangedProcessor#getAlgorithmConfigurations
     */
    @Override
    protected Map<String, AlgorithmConfiguration> getAlgorithmConfigurations(final ShadowRuleConfiguration currentRuleConfig) {
        return currentRuleConfig.getShadowAlgorithms();
    }
    
    /**
     * 创建 {@link RuleChangedItemType} 作为返回值.
     *
     * @see org.apache.shardingsphere.mode.spi.rule.RuleItemConfigurationChangedProcessor#getType
     */
    @Override
    public RuleChangedItemType getType() {
        return new RuleChangedItemType("shadow", "shadow_algorithms");
    }
}

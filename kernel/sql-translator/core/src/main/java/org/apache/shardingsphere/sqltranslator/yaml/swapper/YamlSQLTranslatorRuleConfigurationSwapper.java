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

package org.apache.shardingsphere.sqltranslator.yaml.swapper;

import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapper;
import org.apache.shardingsphere.sqltranslator.config.SQLTranslatorRuleConfiguration;
import org.apache.shardingsphere.sqltranslator.constant.SQLTranslatorOrder;
import org.apache.shardingsphere.sqltranslator.yaml.config.YamlSQLTranslatorRuleConfiguration;

/**
 * 将 YAML 节点转换为 {@code SQLTranslatorRuleConfiguration}，供规则或配置的 Java API 使用。通过 {@link YamlRuleConfigurationSwapper} 的 SPI 描述文件注册。
 * YAML SQL translator rule configuration swapper.
 */
public final class YamlSQLTranslatorRuleConfigurationSwapper implements YamlRuleConfigurationSwapper<YamlSQLTranslatorRuleConfiguration, SQLTranslatorRuleConfiguration> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlSQLTranslatorRuleConfiguration swapToYamlConfiguration(final SQLTranslatorRuleConfiguration data) {
        YamlSQLTranslatorRuleConfiguration result = new YamlSQLTranslatorRuleConfiguration();
        result.setType(data.getType());
        result.setProps(data.getProps());
        result.setUseOriginalSQLWhenTranslatingFailed(data.isUseOriginalSQLWhenTranslatingFailed());
        return result;
    }
    
    /**
     * 创建 {@link SQLTranslatorRuleConfiguration} 作为返回值.
     *
     * @see org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper#swapToObject
     */
    @Override
    public SQLTranslatorRuleConfiguration swapToObject(final YamlSQLTranslatorRuleConfiguration yamlConfig) {
        return new SQLTranslatorRuleConfiguration(yamlConfig.getType(), yamlConfig.getProps(), yamlConfig.isUseOriginalSQLWhenTranslatingFailed());
    }
    
    /**
     * 匹配的目标类型为 {@code SQLTranslatorRuleConfiguration.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<SQLTranslatorRuleConfiguration> getTypeClass() {
        return SQLTranslatorRuleConfiguration.class;
    }
    
    /**
     * 规则在 YAML 中的标签为 {@code "SQL_TRANSLATOR"}.
     *
     * @see YamlRuleConfigurationSwapper#getRuleTagName
     */
    @Override
    public String getRuleTagName() {
        return "SQL_TRANSLATOR";
    }
    
    /**
     * 排序值为 {@code SQLTranslatorOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return SQLTranslatorOrder.ORDER;
    }
}

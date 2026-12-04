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

package org.apache.shardingsphere.infra.yaml.schema.swapper;

import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereColumn;
import org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper;
import org.apache.shardingsphere.infra.yaml.schema.pojo.YamlShardingSphereColumn;

/**
 * 将 YAML 节点转换为 {@code ShardingSphereColumn}，供规则或配置的 Java API 使用。
 * YAML column swapper.
 */
public final class YamlColumnSwapper implements YamlConfigurationSwapper<YamlShardingSphereColumn, ShardingSphereColumn> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlShardingSphereColumn swapToYamlConfiguration(final ShardingSphereColumn data) {
        YamlShardingSphereColumn result = new YamlShardingSphereColumn();
        result.setName(data.getName());
        result.setDataType(data.getDataType());
        result.setPrimaryKey(data.isPrimaryKey());
        result.setGenerated(data.isGenerated());
        result.setCaseSensitive(data.isCaseSensitive());
        result.setVisible(data.isVisible());
        result.setUnsigned(data.isUnsigned());
        result.setNullable(data.isNullable());
        return result;
    }
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象.
     *
     * @see YamlConfigurationSwapper#swapToObject
     */
    @Override
    public ShardingSphereColumn swapToObject(final YamlShardingSphereColumn yamlConfig) {
        return new ShardingSphereColumn(yamlConfig.getName(), yamlConfig.getDataType(),
                yamlConfig.isPrimaryKey(), yamlConfig.isGenerated(), yamlConfig.isCaseSensitive(), yamlConfig.isVisible(), yamlConfig.isUnsigned(), yamlConfig.isNullable());
    }
}

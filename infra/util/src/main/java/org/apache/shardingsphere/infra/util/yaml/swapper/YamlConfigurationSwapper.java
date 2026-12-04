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

package org.apache.shardingsphere.infra.util.yaml.swapper;

import org.apache.shardingsphere.infra.util.yaml.YamlConfiguration;

/**
 * 将 YAML 节点转换为 {@code T}，供规则或配置的 Java API 使用。
 * YAML configuration swapper.
 *
 * @param <Y> type of YAML configuration
 * @param <T> type of swapped object
 */
public interface YamlConfigurationSwapper<Y extends YamlConfiguration, T> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点。
     * Swap to YAML configuration.
     *
     * @param data 待转换的数据 (data to be swapped)
     * @return YAML configuration
     */
    Y swapToYamlConfiguration(T data);
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象。
     * Swap from YAML configuration to object.
     *
     * @param yamlConfig YAML 配置对象 (YAML configuration)
     * @return swapped object
     */
    T swapToObject(Y yamlConfig);
}

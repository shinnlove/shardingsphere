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

package org.apache.shardingsphere.infra.algorithm.core.config;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import javax.validation.constraints.NotEmpty;
import java.util.Properties;

/**
 * 由 {@link org.apache.shardingsphere.infra.algorithm.core.yaml.YamlAlgorithmConfigurationSwapper#swapToObject} 构造。
 * Algorithm configuration.
 */
@Getter
@EqualsAndHashCode
public final class AlgorithmConfiguration {
    
    @NotEmpty(message = "Type is required.")
    private final String type;
    
    /** 配置属性.  */
    private final Properties props;
    
    /**
     * 构造时同时保存类型与配置属性.
     *
     * @param type 类型
     * @param props 配置属性
     */
    public AlgorithmConfiguration(final String type, final Properties props) {
        this.type = type;
        this.props = null == props ? new Properties() : props;
    }
}

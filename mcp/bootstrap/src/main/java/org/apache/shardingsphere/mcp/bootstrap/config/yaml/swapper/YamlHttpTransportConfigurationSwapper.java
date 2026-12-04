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

package org.apache.shardingsphere.mcp.bootstrap.config.yaml.swapper;

import org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper;
import org.apache.shardingsphere.mcp.bootstrap.config.HttpTransportConfiguration;
import org.apache.shardingsphere.mcp.bootstrap.config.SessionAttributionSourceConfiguration;
import org.apache.shardingsphere.mcp.bootstrap.config.yaml.config.YamlHttpTransportConfiguration;
import org.apache.shardingsphere.mcp.bootstrap.config.yaml.config.YamlSessionAttributionSourceConfiguration;
import org.apache.shardingsphere.mcp.support.configuration.MCPConfigurationValidator;

import java.util.Objects;

/**
 * 将 YAML 节点转换为 {@code HttpTransportConfiguration}，供规则或配置的 Java API 使用。
 * YAML HTTP transport configuration swapper.
 */
public final class YamlHttpTransportConfigurationSwapper implements YamlConfigurationSwapper<YamlHttpTransportConfiguration, HttpTransportConfiguration> {
    
    private static final String DEFAULT_BIND_HOST = "127.0.0.1";
    
    private static final int DEFAULT_PORT = 18088;
    
    private static final String DEFAULT_ENDPOINT_PATH = "/mcp";
    
    private static final String DEFAULT_SUBJECT_HEADER = "X-ShardingSphere-MCP-Subject";
    
    private static final String DEFAULT_SOURCE_HEADER = "X-ShardingSphere-MCP-Source";
    
    private static final String DEFAULT_ATTRIBUTE_HEADER_PREFIX = "X-ShardingSphere-MCP-Attribute-";
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlHttpTransportConfiguration swapToYamlConfiguration(final HttpTransportConfiguration data) {
        YamlHttpTransportConfiguration result = new YamlHttpTransportConfiguration();
        result.setBindHost(data.getBindHost());
        result.setPort(data.getPort());
        result.setEndpointPath(data.getEndpointPath());
        result.setSessionAttributionSource(swapToYamlConfiguration(data.getSessionAttributionSource()));
        return result;
    }
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @param data 待转换的数据
     * @return 结果
     */
    private YamlSessionAttributionSourceConfiguration swapToYamlConfiguration(final SessionAttributionSourceConfiguration data) {
        if (null == data) {
            return null;
        }
        YamlSessionAttributionSourceConfiguration result = new YamlSessionAttributionSourceConfiguration();
        result.setSubjectHeader(data.getSubjectHeader());
        result.setSourceHeader(data.getSourceHeader());
        result.setAttributeHeaderPrefix(data.getAttributeHeaderPrefix());
        return result;
    }
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象.
     *
     * @see YamlConfigurationSwapper#swapToObject
     */
    @Override
    public HttpTransportConfiguration swapToObject(final YamlHttpTransportConfiguration yamlConfig) {
        if (null == yamlConfig) {
            return new HttpTransportConfiguration(DEFAULT_BIND_HOST, DEFAULT_PORT, DEFAULT_ENDPOINT_PATH);
        }
        MCPConfigurationValidator.validate(yamlConfig, "MCP HTTP transport configuration");
        return new HttpTransportConfiguration(getValueOrDefault(yamlConfig.getBindHost(), DEFAULT_BIND_HOST), null == yamlConfig.getPort() ? DEFAULT_PORT : yamlConfig.getPort(),
                getValueOrDefault(yamlConfig.getEndpointPath(), DEFAULT_ENDPOINT_PATH), swapToObject(yamlConfig.getSessionAttributionSource()));
    }
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象.
     *
     * @param yamlConfig YAML 配置对象
     * @return {@code SessionAttributionSourceConfiguration} 类型的结果
     */
    private SessionAttributionSourceConfiguration swapToObject(final YamlSessionAttributionSourceConfiguration yamlConfig) {
        if (null == yamlConfig) {
            return null;
        }
        return new SessionAttributionSourceConfiguration(getValueOrDefault(yamlConfig.getSubjectHeader(), DEFAULT_SUBJECT_HEADER),
                getValueOrDefault(yamlConfig.getSourceHeader(), DEFAULT_SOURCE_HEADER), getValueOrDefault(yamlConfig.getAttributeHeaderPrefix(), DEFAULT_ATTRIBUTE_HEADER_PREFIX));
    }
    
    /**
     * 取得值或默认.
     *
     * @param value 值
     * @param defaultValue 默认值
     * @return 值或默认
     */
    private String getValueOrDefault(final String value, final String defaultValue) {
        String result = Objects.toString(value, "").trim();
        return result.isEmpty() ? defaultValue : result;
    }
}

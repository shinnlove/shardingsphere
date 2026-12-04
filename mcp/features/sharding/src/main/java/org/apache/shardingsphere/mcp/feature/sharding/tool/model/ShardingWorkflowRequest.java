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

package org.apache.shardingsphere.mcp.feature.sharding.tool.model;

import lombok.Getter;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowRequest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 服务中的{@code ShardingWorkflowRequest}，保存规则名称、实际数据节点集合、存储单元集合。
 * Sharding workflow request.
 */
@Getter
public final class ShardingWorkflowRequest extends WorkflowRequest {
    
    private String ruleName = "";
    
    private String dataNodes = "";
    
    private String storageUnits = "";
    
    private String strategyType = "";
    
    private String shardingColumns = "";
    
    private String defaultStrategyType = "";
    
    private String keyGenerateColumn = "";
    
    private String keyGeneratorName = "";
    
    private String keyGeneratorType = "";
    
    private String sequenceName = "";
    
    private String keyGenerateStrategyName = "";
    
    private String componentType = "";
    
    private String componentName = "";
    
    private String allowHintDisable = "";
    
    private final List<String> referenceTables = new ArrayList<>();
    
    private final List<String> auditorNames = new ArrayList<>();
    
    private final Map<String, String> keyGeneratorProperties = new LinkedHashMap<>(8, 1F);
    
    /**
     * Merge previous and current requests.
     *
     * @param previous previous request
     * @param current current request
     * @return merged request
     */
    public static ShardingWorkflowRequest merge(final WorkflowRequest previous, final ShardingWorkflowRequest current) {
        ShardingWorkflowRequest result = copyPreviousRequest(previous);
        current.overlayTo(result);
        return result;
    }
    
    private static ShardingWorkflowRequest copyPreviousRequest(final WorkflowRequest previous) {
        return previous instanceof ShardingWorkflowRequest request ? request.copy() : copyFieldsTo(previous, new ShardingWorkflowRequest());
    }
    
    /**
     * 在处理过程中构造 {@link ShardingWorkflowRequest}.
     *
     * @see WorkflowRequest#copy
     */
    @Override
    public ShardingWorkflowRequest copy() {
        ShardingWorkflowRequest result = copyFieldsTo(this, new ShardingWorkflowRequest());
        result.setRuleName(ruleName);
        result.setDataNodes(dataNodes);
        result.setStorageUnits(storageUnits);
        result.setStrategyType(strategyType);
        result.setShardingColumns(shardingColumns);
        result.setDefaultStrategyType(defaultStrategyType);
        result.setKeyGenerateColumn(keyGenerateColumn);
        result.setKeyGeneratorName(keyGeneratorName);
        result.setKeyGeneratorType(keyGeneratorType);
        result.setSequenceName(sequenceName);
        result.setKeyGenerateStrategyName(keyGenerateStrategyName);
        result.setComponentType(componentType);
        result.setComponentName(componentName);
        result.setAllowHintDisable(allowHintDisable);
        result.getReferenceTables().addAll(referenceTables);
        result.getAuditorNames().addAll(auditorNames);
        result.getKeyGeneratorProperties().putAll(keyGeneratorProperties);
        return result;
    }
    
    /**
     * 设置规则名称.
     *
     * @param ruleName 规则名称
     */
    public void setRuleName(final String ruleName) {
        this.ruleName = normalizeShardingValue(ruleName);
    }
    
    /**
     * 设置数据节点集合.
     *
     * @param dataNodes 描述实际数据节点的表达式文本
     */
    public void setDataNodes(final String dataNodes) {
        this.dataNodes = normalizeShardingValue(dataNodes);
    }
    
    /**
     * 设置存储单元集合.
     *
     * @param storageUnits 请求中的存储单元文本
     */
    public void setStorageUnits(final String storageUnits) {
        this.storageUnits = normalizeShardingValue(storageUnits);
    }
    
    /**
     * 设置策略类型.
     *
     * @param strategyType 策略类型
     */
    public void setStrategyType(final String strategyType) {
        this.strategyType = normalizeShardingValue(strategyType);
    }
    
    /**
     * 设置分片各列.
     *
     * @param shardingColumns 分片各列
     */
    public void setShardingColumns(final String shardingColumns) {
        this.shardingColumns = normalizeShardingValue(shardingColumns);
    }
    
    /**
     * 设置默认策略类型.
     *
     * @param defaultStrategyType 默认策略类型
     */
    public void setDefaultStrategyType(final String defaultStrategyType) {
        this.defaultStrategyType = normalizeShardingValue(defaultStrategyType);
    }
    
    /**
     * 执行 {@code setKeyGenerateColumn} 负责的处理步骤.
     *
     * @param keyGenerateColumn key generate column
     */
    public void setKeyGenerateColumn(final String keyGenerateColumn) {
        this.keyGenerateColumn = normalizeShardingValue(keyGenerateColumn);
    }
    
    /**
     * 设置主键生成器名称.
     *
     * @param keyGeneratorName 主键生成器名称
     */
    public void setKeyGeneratorName(final String keyGeneratorName) {
        this.keyGeneratorName = normalizeShardingValue(keyGeneratorName);
    }
    
    /**
     * 设置主键生成器类型.
     *
     * @param keyGeneratorType 主键生成器类型
     */
    public void setKeyGeneratorType(final String keyGeneratorType) {
        this.keyGeneratorType = normalizeShardingValue(keyGeneratorType);
    }
    
    /**
     * 设置序列名称.
     *
     * @param sequenceName 序列名称
     */
    public void setSequenceName(final String sequenceName) {
        this.sequenceName = normalizeShardingValue(sequenceName);
    }
    
    /**
     * 执行 {@code setKeyGenerateStrategyName} 负责的处理步骤.
     *
     * @param keyGenerateStrategyName key generate strategy name
     */
    public void setKeyGenerateStrategyName(final String keyGenerateStrategyName) {
        this.keyGenerateStrategyName = normalizeShardingValue(keyGenerateStrategyName);
    }
    
    /**
     * 执行 {@code setComponentType} 负责的处理步骤.
     *
     * @param componentType component type
     */
    public void setComponentType(final String componentType) {
        this.componentType = normalizeShardingValue(componentType);
    }
    
    /**
     * 执行 {@code setComponentName} 负责的处理步骤.
     *
     * @param componentName component name
     */
    public void setComponentName(final String componentName) {
        this.componentName = normalizeShardingValue(componentName);
    }
    
    /**
     * 执行 {@code setAllowHintDisable} 负责的处理步骤.
     *
     * @param allowHintDisable allow hint disable
     */
    public void setAllowHintDisable(final String allowHintDisable) {
        this.allowHintDisable = normalizeShardingValue(allowHintDisable);
    }
    
    /**
     * Put primary sharding algorithm properties.
     *
     * @param props algorithm properties
     */
    public void putAlgorithmProperties(final Map<String, String> props) {
        getPrimaryAlgorithmProperties().putAll(props);
    }
    
    /**
     * 将调用交给 {@code keyGeneratorProperties.putAll}。
     * Put sharding key generator properties.
     *
     * @param props 配置属性 (key generator properties)
     */
    public void putKeyGeneratorProperties(final Map<String, String> props) {
        keyGeneratorProperties.putAll(props);
    }
    
    /**
     * 取得算法属性集合.
     *
     * @see WorkflowRequest#getAlgorithmProperties
     */
    @Override
    public Map<String, String> getAlgorithmProperties(final String algorithmRole) {
        return "key_generator".equals(algorithmRole) ? keyGeneratorProperties : super.getAlgorithmProperties(algorithmRole);
    }
    
    private void overlayTo(final ShardingWorkflowRequest target) {
        super.overlayTo(target);
        target.setRuleName(resolveShardingValue(target.getRuleName(), ruleName));
        target.setDataNodes(resolveShardingValue(target.getDataNodes(), dataNodes));
        target.setStorageUnits(resolveShardingValue(target.getStorageUnits(), storageUnits));
        target.setStrategyType(resolveShardingValue(target.getStrategyType(), strategyType));
        target.setShardingColumns(resolveShardingValue(target.getShardingColumns(), shardingColumns));
        target.setDefaultStrategyType(resolveShardingValue(target.getDefaultStrategyType(), defaultStrategyType));
        target.setKeyGenerateColumn(resolveShardingValue(target.getKeyGenerateColumn(), keyGenerateColumn));
        target.setKeyGeneratorName(resolveShardingValue(target.getKeyGeneratorName(), keyGeneratorName));
        target.setKeyGeneratorType(resolveShardingValue(target.getKeyGeneratorType(), keyGeneratorType));
        target.setSequenceName(resolveShardingValue(target.getSequenceName(), sequenceName));
        target.setKeyGenerateStrategyName(resolveShardingValue(target.getKeyGenerateStrategyName(), keyGenerateStrategyName));
        target.setComponentType(resolveShardingValue(target.getComponentType(), componentType));
        target.setComponentName(resolveShardingValue(target.getComponentName(), componentName));
        target.setAllowHintDisable(resolveShardingValue(target.getAllowHintDisable(), allowHintDisable));
        if (!referenceTables.isEmpty()) {
            target.getReferenceTables().clear();
            target.getReferenceTables().addAll(referenceTables);
        }
        if (!auditorNames.isEmpty()) {
            target.getAuditorNames().clear();
            target.getAuditorNames().addAll(auditorNames);
        }
        target.getKeyGeneratorProperties().putAll(keyGeneratorProperties);
    }
    
    private String resolveShardingValue(final String previousValue, final String currentValue) {
        return currentValue.isEmpty() ? previousValue : currentValue;
    }
    
    /**
     * 由 {@link #setRuleName} 和 {@link #setDataNodes} 复用该处理步骤.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private String normalizeShardingValue(final String value) {
        return null == value ? "" : value.trim();
    }
}

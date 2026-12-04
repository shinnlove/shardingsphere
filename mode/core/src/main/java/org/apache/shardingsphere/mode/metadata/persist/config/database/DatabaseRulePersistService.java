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

package org.apache.shardingsphere.mode.metadata.persist.config.database;

import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.validator.RuleConfigurationValidator;
import org.apache.shardingsphere.infra.yaml.config.pojo.rule.YamlRuleConfiguration;
import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapperEngine;
import org.apache.shardingsphere.mode.metadata.persist.version.VersionPersistService;
import org.apache.shardingsphere.mode.node.path.engine.generator.NodePathGenerator;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.rule.DatabaseRuleItem;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.rule.DatabaseRuleNodePath;
import org.apache.shardingsphere.mode.node.path.version.MetaDataVersion;
import org.apache.shardingsphere.mode.node.path.version.VersionNodePath;
import org.apache.shardingsphere.mode.node.rule.node.DatabaseRuleNode;
import org.apache.shardingsphere.mode.node.rule.node.DatabaseRuleNodeGenerator;
import org.apache.shardingsphere.mode.node.rule.tuple.RuleNodeTuple;
import org.apache.shardingsphere.mode.node.rule.tuple.YamlRuleNodeTupleSwapperEngine;
import org.apache.shardingsphere.mode.spi.repository.PersistRepository;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 运行模式与元数据治理中的{@code DatabaseRulePersistService}，保存持久化仓库、{@code versionPersistService}、{@code yamlSwapperEngine}。
 * Database rule persist service.
 */
public final class DatabaseRulePersistService {
    
    private final PersistRepository repository;
    
    private final VersionPersistService versionPersistService;
    
    private final YamlRuleConfigurationSwapperEngine yamlSwapperEngine;
    
    private final YamlRuleNodeTupleSwapperEngine tupleSwapperEngine;
    
    /**
     * 初始化 {@code versionPersistService}，由 {@code VersionPersistService} 承担该对象内的相应职责.
     *
     * @param repository 持久化仓库
     */
    public DatabaseRulePersistService(final PersistRepository repository) {
        this.repository = repository;
        versionPersistService = new VersionPersistService(repository);
        yamlSwapperEngine = new YamlRuleConfigurationSwapperEngine();
        tupleSwapperEngine = new YamlRuleNodeTupleSwapperEngine();
    }
    
    /**
     * 可在本方法内定位到 {@link DatabaseRuleNodePath} 的构造表达式.
     * Load configurations.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return configurations
     */
    public Collection<RuleConfiguration> load(final String databaseName) {
        return repository.getChildrenKeys(NodePathGenerator.toPath(new DatabaseRuleNodePath(databaseName, null, null))).stream()
                .map(each -> load(databaseName, each)).collect(Collectors.toList());
    }
    
    private RuleConfiguration load(final String databaseName, final String ruleType) {
        return yamlSwapperEngine.swapToRuleConfiguration(
                tupleSwapperEngine.swapToYamlDatabaseRuleConfiguration(databaseName, ruleType, load(databaseName, DatabaseRuleNodeGenerator.generate(ruleType))));
    }
    
    /**
     * 本方法包含 {@link RuleNodeTuple}、{@link VersionNodePath} 的构造逻辑.
     *
     * @param databaseName 逻辑数据库名称
     * @param databaseRuleNode 数据库规则节点
     * @return 结果集合，元素类型为 {@code RuleNodeTuple}
     */
    private Collection<RuleNodeTuple> load(final String databaseName, final DatabaseRuleNode databaseRuleNode) {
        Collection<DatabaseRuleNodePath> nodePaths = new LinkedList<>();
        nodePaths.addAll(getUniqueItemNodePaths(databaseName, databaseRuleNode.getRuleType(), databaseRuleNode.getUniqueItems()));
        nodePaths.addAll(getNamedItemNodePaths(databaseName, databaseRuleNode.getRuleType(), databaseRuleNode.getNamedItems()));
        return nodePaths.stream().map(each -> new RuleNodeTuple(each, versionPersistService.loadContent(new VersionNodePath(each)))).collect(Collectors.toList());
    }
    
    private Collection<DatabaseRuleNodePath> getUniqueItemNodePaths(final String databaseName, final String ruleType, final Collection<String> uniqueItems) {
        return uniqueItems.stream().map(each -> new DatabaseRuleNodePath(databaseName, ruleType, new DatabaseRuleItem(each))).collect(Collectors.toList());
    }
    
    private Collection<DatabaseRuleNodePath> getNamedItemNodePaths(final String databaseName, final String ruleType, final Collection<String> namedItems) {
        return namedItems.stream().flatMap(each -> getNamedItemNodePaths(databaseName, ruleType, each).stream()).collect(Collectors.toList());
    }
    
    private Collection<DatabaseRuleNodePath> getNamedItemNodePaths(final String databaseName, final String ruleType, final String namedItem) {
        return repository.getChildrenKeys(NodePathGenerator.toPath(new DatabaseRuleNodePath(databaseName, ruleType, new DatabaseRuleItem(namedItem)))).stream()
                .map(each -> new DatabaseRuleNodePath(databaseName, ruleType, new DatabaseRuleItem(namedItem, each))).collect(Collectors.toList());
    }
    
    /**
     * Persist configurations.
     *
     * @param databaseName database name
     * @param configs to be persisted configurations
     * @return meta data versions
     */
    public Collection<MetaDataVersion> persist(final String databaseName, final Collection<RuleConfiguration> configs) {
        RuleConfigurationValidator.validate(configs);
        Collection<MetaDataVersion> result = new LinkedList<>();
        for (YamlRuleConfiguration each : yamlSwapperEngine.swapToYamlRuleConfigurations(configs)) {
            result.addAll(persistTuples(tupleSwapperEngine.swapToTuples(databaseName, each)));
        }
        return result;
    }
    
    private Collection<MetaDataVersion> persistTuples(final Collection<RuleNodeTuple> tuples) {
        return tuples.stream().map(each -> new MetaDataVersion(each.getNodePath(),
                versionPersistService.persist(new VersionNodePath(each.getNodePath()), each.getContent()))).collect(Collectors.toList());
    }
    
    /**
     * 将调用交给 {@code repository.delete}。
     * Delete configurations.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param ruleType 规则类型 (rule type)
     */
    public void delete(final String databaseName, final String ruleType) {
        repository.delete(NodePathGenerator.toPath(new DatabaseRuleNodePath(databaseName, ruleType, null)));
    }
    
    /**
     * Delete configurations.
     *
     * @param databaseName database name
     * @param configs to be deleted configurations
     * @return meta data versions
     */
    public Collection<MetaDataVersion> delete(final String databaseName, final Collection<RuleConfiguration> configs) {
        Collection<MetaDataVersion> result = new LinkedList<>();
        for (YamlRuleConfiguration each : yamlSwapperEngine.swapToYamlRuleConfigurations(configs)) {
            List<RuleNodeTuple> tuples = new LinkedList<>(tupleSwapperEngine.swapToTuples(databaseName, each));
            Collections.reverse(tuples);
            result.addAll(deleteTuples(tuples));
        }
        return result;
    }
    
    /**
     * 处理 {@code deleteTuples} 时使用 {@link MetaDataVersion}.
     *
     * @param tuples tuples
     * @return 结果
     */
    private Collection<MetaDataVersion> deleteTuples(final Collection<RuleNodeTuple> tuples) {
        Collection<MetaDataVersion> result = new LinkedList<>();
        for (RuleNodeTuple each : tuples) {
            repository.delete(each.getPath());
            result.add(new MetaDataVersion(each.getNodePath()));
        }
        return result;
    }
}

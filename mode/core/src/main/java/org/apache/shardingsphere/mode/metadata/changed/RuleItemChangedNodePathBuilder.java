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

package org.apache.shardingsphere.mode.metadata.changed;

import org.apache.shardingsphere.mode.event.DataChangedEvent.Type;
import org.apache.shardingsphere.mode.node.path.engine.searcher.NodePathSearcher;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.rule.DatabaseRuleItem;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.rule.DatabaseRuleNodePath;
import org.apache.shardingsphere.mode.node.path.version.VersionNodePath;
import org.apache.shardingsphere.mode.node.rule.node.DatabaseRuleNode;
import org.apache.shardingsphere.mode.node.rule.node.DatabaseRuleNodeGenerator;

import java.util.Optional;

/**
 * 从 {@link #build} 可进入运行模式与元数据治理的处理逻辑。
 * Rule item changed node path builder.
 */
public final class RuleItemChangedNodePathBuilder {
    
    /**
     * 满足 {@code !ruleType.isPresent()}时返回 {@code Optional.empty()}。
     * Build rule item.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param path 路径 (path)
     * @param eventType 事件类型 (event type)
     * @return built database rule node path
     */
    public Optional<DatabaseRuleNodePath> build(final String databaseName, final String path, final Type eventType) {
        Optional<String> ruleType = NodePathSearcher.find(path, DatabaseRuleNodePath.createRuleTypeSearchCriteria(databaseName));
        if (!ruleType.isPresent()) {
            return Optional.empty();
        }
        if (Type.DELETED == eventType && DatabaseRuleNodePath.isRuleTypePath(databaseName, path)) {
            return Optional.of(new DatabaseRuleNodePath(databaseName, ruleType.get(), null));
        }
        DatabaseRuleNode databaseRuleNode = DatabaseRuleNodeGenerator.generate(ruleType.get());
        for (String each : databaseRuleNode.getNamedItems()) {
            Optional<String> itemName = NodePathSearcher.find(path, DatabaseRuleNodePath.createRuleItemNameSearchCriteria(databaseName, databaseRuleNode.getRuleType(), each));
            if (!itemName.isPresent()) {
                continue;
            }
            DatabaseRuleNodePath databaseRuleNodePath = new DatabaseRuleNodePath(databaseName, databaseRuleNode.getRuleType(), new DatabaseRuleItem(each, itemName.get()));
            if (Type.DELETED == eventType) {
                return DatabaseRuleNodePath.isNamedRuleItemPath(databaseName, databaseRuleNode.getRuleType(), each, path) ? Optional.of(databaseRuleNodePath) : Optional.empty();
            }
            if (new VersionNodePath(databaseRuleNodePath).isActiveVersionPath(path)) {
                return Optional.of(databaseRuleNodePath);
            }
        }
        return buildUniqueItem(databaseName, path, eventType, databaseRuleNode);
    }
    
    /**
     * 构建唯一条目.构造过程使用 {@link DatabaseRuleNodePath}.
     *
     * @param databaseName 逻辑数据库名称
     * @param path 路径
     * @param eventType 事件类型
     * @param databaseRuleNode 数据库规则节点
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<DatabaseRuleNodePath> buildUniqueItem(final String databaseName, final String path, final Type eventType, final DatabaseRuleNode databaseRuleNode) {
        for (String each : databaseRuleNode.getUniqueItems()) {
            DatabaseRuleNodePath databaseRuleNodePath = new DatabaseRuleNodePath(databaseName, databaseRuleNode.getRuleType(), new DatabaseRuleItem(each));
            if (Type.DELETED == eventType) {
                return DatabaseRuleNodePath.isUniqueRuleItemPath(databaseName, databaseRuleNode.getRuleType(), each, path) ? Optional.of(databaseRuleNodePath) : Optional.empty();
            }
            if (new VersionNodePath(databaseRuleNodePath).isActiveVersionPath(path)) {
                return Optional.of(databaseRuleNodePath);
            }
        }
        return Optional.empty();
    }
}

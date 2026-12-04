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

package org.apache.shardingsphere.mode.node.path.type.database.statistics;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mode.node.path.NodePath;
import org.apache.shardingsphere.mode.node.path.NodePathEntity;
import org.apache.shardingsphere.mode.node.path.engine.searcher.NodePathPattern;
import org.apache.shardingsphere.mode.node.path.engine.searcher.NodePathSearchCriteria;

/**
 * 运行模式与元数据治理中的{@code StatisticsDataNodePath}，保存表、{@code uniqueKey}。
 * Statistics data node path.
 */
@NodePathEntity("${table}/${uniqueKey}")
@RequiredArgsConstructor
@Getter
public final class StatisticsDataNodePath implements NodePath {
    
    private final StatisticsTableNodePath table;
    
    private final String uniqueKey;
    
    /**
     * 初始化 {@code table}，由 {@code StatisticsTableNodePath} 承担该对象内的相应职责.
     *
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @param uniqueKey 唯一键
     */
    public StatisticsDataNodePath(final String databaseName, final String schemaName, final String tableName, final String uniqueKey) {
        table = new StatisticsTableNodePath(databaseName, schemaName, tableName);
        this.uniqueKey = uniqueKey;
    }
    
    /**
     * Create row unique key search criteria.
     *
     * @return created search criteria
     */
    public static NodePathSearchCriteria createRowUniqueKeySearchCriteria() {
        return new NodePathSearchCriteria(new StatisticsDataNodePath(NodePathPattern.IDENTIFIER, NodePathPattern.IDENTIFIER, NodePathPattern.IDENTIFIER, NodePathPattern.IDENTIFIER), false, 4);
    }
}

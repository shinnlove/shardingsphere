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
 * 运行模式与元数据治理中的{@code StatisticsTableNodePath}，保存Schema、表名。
 * Statistics table node path.
 */
@NodePathEntity("${schema}/tables/${tableName}")
@RequiredArgsConstructor
@Getter
public final class StatisticsTableNodePath implements NodePath {
    
    private final StatisticsSchemaNodePath schema;
    
    private final String tableName;
    
    /**
     * 初始化 {@code schema}，由 {@code StatisticsSchemaNodePath} 承担该对象内的相应职责.
     *
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @param tableName 表名
     */
    public StatisticsTableNodePath(final String databaseName, final String schemaName, final String tableName) {
        schema = new StatisticsSchemaNodePath(databaseName, schemaName);
        this.tableName = tableName;
    }
    
    /**
     * Create table search criteria.
     *
     * @param containsChildPath contains child path
     * @return created search criteria
     */
    public static NodePathSearchCriteria createTableSearchCriteria(final boolean containsChildPath) {
        return new NodePathSearchCriteria(new StatisticsTableNodePath(NodePathPattern.IDENTIFIER, NodePathPattern.IDENTIFIER, NodePathPattern.IDENTIFIER), containsChildPath, 3);
    }
}

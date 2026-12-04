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

package org.apache.shardingsphere.sharding.exception.metadata;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.sharding.exception.ShardingSQLException;

/**
 * 在 数据分片 路径上报告 {@code DuplicateShardingActualDataNode} 错误。可从 {@link org.apache.shardingsphere.sharding.rule.checker.ShardingRuleChecker#checkUniqueActualDataNodes} 的构造位置查看触发条件。
 * Duplicate sharding actual data node exception.
 */
public final class DuplicateShardingActualDataNodeException extends ShardingSQLException {
    
    private static final long serialVersionUID = 3503761639898230998L;
    
    /**
     * 以 {@code XOpenSQLState.DUPLICATE} 标记该异常所属的 SQL 错误类别.
     *
     * @param logicalTableName 逻辑表名
     * @param dataSourceName 数据源名称
     * @param tableName 表名
     */
    public DuplicateShardingActualDataNodeException(final String logicalTableName, final String dataSourceName, final String tableName) {
        super(XOpenSQLState.DUPLICATE, 12,
                "Same actual data node cannot be configured in multiple logic tables in same database, logical table '%s', actual data node '%s.%s'.", logicalTableName, dataSourceName, tableName);
    }
}

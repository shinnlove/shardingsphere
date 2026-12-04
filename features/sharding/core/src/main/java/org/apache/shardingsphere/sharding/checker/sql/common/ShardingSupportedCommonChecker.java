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

package org.apache.shardingsphere.sharding.checker.sql.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.exception.core.exception.syntax.table.NoSuchTableException;
import org.apache.shardingsphere.database.exception.core.exception.syntax.table.TableExistsException;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.sharding.exception.syntax.DMLWithMultipleShardingTablesException;
import org.apache.shardingsphere.sharding.exception.syntax.UnsupportedShardingOperationException;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;

/**
 * 从 {@link #checkShardingTable} 可进入数据分片的处理逻辑。
 * Sharding supported common checker.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShardingSupportedCommonChecker {
    
    /**
     * 检查逻辑表的分片拓扑。
     * Check sharding table.
     *
     * @param shardingRule 运行时分片规则 (sharding rule)
     * @param operation operation
     * @param tables 表集合 (tables)
     * @throws UnsupportedShardingOperationException unsupported sharding operation exception
     */
    public static void checkShardingTable(final ShardingRule shardingRule, final String operation, final Collection<SimpleTableSegment> tables) {
        for (SimpleTableSegment each : tables) {
            String tableName = each.getTableName().getIdentifier().getValue();
            ShardingSpherePreconditions.checkState(!shardingRule.isShardingTable(tableName), () -> new UnsupportedShardingOperationException(operation, tableName));
        }
    }
    
    /**
     * 校验失败的分支使用 {@code NoSuchTableException} 说明失败原因。
     * Check table exist.
     *
     * @param schema Schema (ShardingSphere schema)
     * @param tables 表集合 (tables)
     * @throws NoSuchTableException no such table exception
     */
    public static void checkTableExist(final ShardingSphereSchema schema, final Collection<SimpleTableSegment> tables) {
        for (SimpleTableSegment each : tables) {
            IdentifierValue tableName = each.getTableName().getIdentifier();
            ShardingSpherePreconditions.checkState(schema.containsTable(tableName), () -> new NoSuchTableException(tableName.getValue()));
        }
    }
    
    /**
     * 校验失败的分支使用 {@code TableExistsException} 说明失败原因。
     * Check table not exist.
     *
     * @param schema Schema (ShardingSphere schema)
     * @param tables 表集合 (tables)
     * @throws TableExistsException table exists exception
     */
    public static void checkTableNotExist(final ShardingSphereSchema schema, final Collection<SimpleTableSegment> tables) {
        for (SimpleTableSegment each : tables) {
            IdentifierValue tableName = each.getTableName().getIdentifier();
            ShardingSpherePreconditions.checkState(!schema.containsTable(tableName), () -> new TableExistsException(tableName.getValue()));
        }
    }
    
    /**
     * 校验失败的分支使用 {@code DMLWithMultipleShardingTablesException} 说明失败原因。
     * Check multiple table.
     *
     * @param shardingRule 运行时分片规则 (sharding rule)
     * @param sqlStatementContext 已绑定的语句上下文 (sqlStatementContext)
     */
    public static void checkMultipleTable(final ShardingRule shardingRule, final SQLStatementContext sqlStatementContext) {
        Collection<String> tableNames = sqlStatementContext.getTablesContext().getTableNames();
        boolean isAllShardingTables = shardingRule.isAllShardingTables(tableNames) && (1 == tableNames.size() || shardingRule.isAllConfigBindingTables(tableNames));
        boolean isAllSingleTables = !shardingRule.containsShardingTable(tableNames);
        ShardingSpherePreconditions.checkState(isAllShardingTables || isAllSingleTables, () -> new DMLWithMultipleShardingTablesException(tableNames));
    }
}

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

package org.apache.shardingsphere.infra.binder.engine.segment.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.ColumnNotFoundException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.DuplicateColumnException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.DuplicateIndexException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.IndexNotFoundException;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.AddColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ChangeColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.DropColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ModifyColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.RenameColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint.alter.AddConstraintDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.DropIndexDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.RenameIndexDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.AlterTableStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;

/**
 * 从 {@link #checkAlterTable} 可进入SQL 绑定的处理逻辑。
 * Alter table metadata checker.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AlterTableMetadataCheckUtils {
    
    /**
     * 检查变更表。
     * Check alter table.
     *
     * @param alterTableStatement 变更表语句 (alter table statement)
     * @param table 表 (ShardingSphere table)
     */
    public static void checkAlterTable(final AlterTableStatement alterTableStatement, final ShardingSphereTable table) {
        validateAddColumns(table, alterTableStatement.getAddColumnDefinitions());
        validateModifyColumns(table, alterTableStatement.getModifyColumnDefinitions());
        validateChangeColumns(table, alterTableStatement.getChangeColumnDefinitions());
        validateRenameColumns(table, alterTableStatement.getRenameColumnDefinitions());
        validateDropColumns(table, alterTableStatement.getDropColumnDefinitions());
        validateAddIndexes(table, alterTableStatement.getAddConstraintDefinitions());
        validateDropIndexes(table, alterTableStatement.getDropIndexDefinitions());
        validateRenameIndexes(table, alterTableStatement.getRenameIndexDefinitions());
    }
    
    /**
     * 校验失败的分支使用 {@code DuplicateColumnException} 说明失败原因.
     *
     * @param table 表
     * @param addColumns 加入各列
     */
    private static void validateAddColumns(final ShardingSphereTable table, final Collection<AddColumnDefinitionSegment> addColumns) {
        for (AddColumnDefinitionSegment each : addColumns) {
            for (ColumnDefinitionSegment columnDefinition : each.getColumnDefinitions()) {
                IdentifierValue addColumnName = columnDefinition.getColumnName().getIdentifier();
                ShardingSpherePreconditions.checkState(each.isIfNotExists() || !containsColumn(table, addColumnName), () -> new DuplicateColumnException(addColumnName.getValue()));
            }
        }
    }
    
    /**
     * 校验失败的分支使用 {@code ColumnNotFoundException} 说明失败原因.
     *
     * @param table 表
     * @param modifyColumns modify columns
     */
    private static void validateModifyColumns(final ShardingSphereTable table, final Collection<ModifyColumnDefinitionSegment> modifyColumns) {
        for (ModifyColumnDefinitionSegment each : modifyColumns) {
            IdentifierValue columnName = each.getColumnDefinition().getColumnName().getIdentifier();
            ShardingSpherePreconditions.checkState(containsColumn(table, columnName), () -> new ColumnNotFoundException(columnName.getValue(), table.getName()));
        }
    }
    
    private static void validateChangeColumns(final ShardingSphereTable table, final Collection<ChangeColumnDefinitionSegment> changeColumnDefinitions) {
        for (ChangeColumnDefinitionSegment each : changeColumnDefinitions) {
            IdentifierValue newColumnName = each.getColumnDefinition().getColumnName().getIdentifier();
            ShardingSpherePreconditions.checkState(!containsColumn(table, newColumnName), () -> new DuplicateColumnException(newColumnName.getValue()));
            IdentifierValue oldColumnName = each.getPreviousColumn().getIdentifier();
            ShardingSpherePreconditions.checkState(containsColumn(table, oldColumnName), () -> new ColumnNotFoundException(oldColumnName.getValue(), table.getName()));
        }
    }
    
    private static void validateRenameColumns(final ShardingSphereTable table, final Collection<RenameColumnSegment> renameColumns) {
        for (RenameColumnSegment each : renameColumns) {
            IdentifierValue newColumnName = each.getColumnName().getIdentifier();
            ShardingSpherePreconditions.checkState(!containsColumn(table, newColumnName), () -> new DuplicateColumnException(newColumnName.getValue()));
            IdentifierValue oldColumnName = each.getOldColumnName().getIdentifier();
            ShardingSpherePreconditions.checkState(containsColumn(table, oldColumnName), () -> new ColumnNotFoundException(oldColumnName.getValue(), table.getName()));
        }
    }
    
    /**
     * 校验删除各列.
     *
     * @param table 表
     * @param dropColumns 删除各列
     */
    private static void validateDropColumns(final ShardingSphereTable table, final Collection<DropColumnDefinitionSegment> dropColumns) {
        for (DropColumnDefinitionSegment each : dropColumns) {
            for (ColumnSegment column : each.getColumns()) {
                IdentifierValue columnName = column.getIdentifier();
                ShardingSpherePreconditions.checkState(each.isIfExists() || containsColumn(table, columnName), () -> new ColumnNotFoundException(columnName.getValue(), table.getName()));
            }
        }
    }
    
    /**
     * 校验失败的分支使用 {@code DuplicateIndexException} 说明失败原因.
     *
     * @param table 表
     * @param addConstraints add constraints
     */
    private static void validateAddIndexes(final ShardingSphereTable table, final Collection<AddConstraintDefinitionSegment> addConstraints) {
        for (AddConstraintDefinitionSegment each : addConstraints) {
            String indexName = each.getConstraintDefinition().getIndexName().map(optional -> optional.getIndexName().getIdentifier().getValue()).orElse("");
            if (indexName.isEmpty()) {
                continue;
            }
            ShardingSpherePreconditions.checkState(!containsIndex(table, indexName), () -> new DuplicateIndexException(indexName));
        }
    }
    
    /**
     * 校验删除索引集合.
     *
     * @param table 表
     * @param dropIndexes 删除索引集合
     */
    private static void validateDropIndexes(final ShardingSphereTable table, final Collection<DropIndexDefinitionSegment> dropIndexes) {
        for (DropIndexDefinitionSegment each : dropIndexes) {
            String indexName = each.getIndexSegment().getIndexName().getIdentifier().getValue();
            ShardingSpherePreconditions.checkState(containsIndex(table, indexName), () -> new IndexNotFoundException(indexName));
        }
    }
    
    private static void validateRenameIndexes(final ShardingSphereTable table, final Collection<RenameIndexDefinitionSegment> renameIndexes) {
        for (RenameIndexDefinitionSegment each : renameIndexes) {
            String oldIndexName = each.getIndexSegment().getIndexName().getIdentifier().getValue();
            ShardingSpherePreconditions.checkState(containsIndex(table, oldIndexName), () -> new IndexNotFoundException(oldIndexName));
            String newIndexName = each.getRenameIndexSegment().getIndexName().getIdentifier().getValue();
            ShardingSpherePreconditions.checkState(!containsIndex(table, newIndexName), () -> new DuplicateIndexException(newIndexName));
        }
    }
    
    /**
     * 取 {@code table.containsColumn} 的返回值作为本次调用结果.
     *
     * @param table 表
     * @param columnName 列名
     * @return 条件满足时返回 true
     */
    private static boolean containsColumn(final ShardingSphereTable table, final IdentifierValue columnName) {
        return table.containsColumn(columnName);
    }
    
    /**
     * 取 {@code table.containsIndex} 的返回值作为本次调用结果.
     *
     * @param table 表
     * @param indexName 索引名称
     * @return 条件满足时返回 true
     */
    private static boolean containsIndex(final ShardingSphereTable table, final String indexName) {
        return table.containsIndex(indexName);
    }
}

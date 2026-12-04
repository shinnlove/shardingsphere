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

package org.apache.shardingsphere.encrypt.checker.sql.orderby;

import org.apache.shardingsphere.encrypt.exception.syntax.UnsupportedEncryptSQLException;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.select.orderby.OrderByItem;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.checker.SupportedSQLChecker;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.ColumnOrderByItemSegment;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 扩展 {@link SupportedSQLChecker}，提供 {@code EncryptOrderByItemSupportedChecker} 的专用实现。
 * Order by item supported checker for encrypt.
 */
@HighFrequencyInvocation
public final class EncryptOrderByItemSupportedChecker implements SupportedSQLChecker<SQLStatementContext, EncryptRule> {
    
    /**
     * 此方法实现 {@link SupportedSQLChecker#isCheck} 定义的契约.
     */
    @Override
    public boolean isCheck(final SQLStatementContext sqlStatementContext) {
        if (sqlStatementContext instanceof SelectStatementContext) {
            return containsOrderByItem((SelectStatementContext) sqlStatementContext);
        }
        return false;
    }
    
    /**
     * 由 {@link #isCheck} 和 {@link #containsSubqueryOrderByItem} 复用该处理步骤.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 条件满足时返回 true
     */
    private boolean containsOrderByItem(final SelectStatementContext sqlStatementContext) {
        if (!sqlStatementContext.getOrderByContext().getItems().isEmpty() && !sqlStatementContext.getOrderByContext().isGenerated()) {
            return true;
        }
        return containsSubqueryOrderByItem(sqlStatementContext.getSubqueryContexts().values());
    }
    
    /**
     * 上层入口见 {@link #containsOrderByItem}.
     *
     * @param subqueryContexts 子查询上下文集合
     * @return 条件满足时返回 true
     */
    private boolean containsSubqueryOrderByItem(final Collection<SelectStatementContext> subqueryContexts) {
        for (SelectStatementContext each : subqueryContexts) {
            if (containsOrderByItem(each)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 在此实现中调用 {@code getOrderByColumns}.
     *
     * @see SupportedSQLChecker#check
     */
    @Override
    public void check(final EncryptRule rule, final ShardingSphereDatabase database, final ShardingSphereSchema currentSchema, final SQLStatementContext sqlStatementContext) {
        for (ColumnSegment each : getOrderByColumns(sqlStatementContext)) {
            checkColumnOrderByItem(rule, each);
        }
    }
    
    /**
     * 上层入口见 {@link #check}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 顺序依据各列
     */
    private Collection<ColumnSegment> getOrderByColumns(final SQLStatementContext sqlStatementContext) {
        Collection<ColumnSegment> result = new LinkedList<>();
        if (sqlStatementContext instanceof SelectStatementContext) {
            result.addAll(getSelectOrderByColumns((SelectStatementContext) sqlStatementContext));
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #getOrderByColumns}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 查询顺序依据各列
     */
    private Collection<ColumnSegment> getSelectOrderByColumns(final SelectStatementContext sqlStatementContext) {
        Collection<ColumnSegment> result = new LinkedList<>();
        if (!sqlStatementContext.getOrderByContext().isGenerated()) {
            for (OrderByItem each : sqlStatementContext.getOrderByContext().getItems()) {
                if (each.getSegment() instanceof ColumnOrderByItemSegment) {
                    result.add(((ColumnOrderByItemSegment) each.getSegment()).getColumn());
                }
            }
        }
        for (SelectStatementContext each : sqlStatementContext.getSubqueryContexts().values()) {
            result.addAll(getSelectOrderByColumns(each));
        }
        return result;
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedEncryptSQLException} 说明失败原因.
     *
     * @param rule 当前规则
     * @param columnSegment 列片段
     */
    private void checkColumnOrderByItem(final EncryptRule rule, final ColumnSegment columnSegment) {
        Optional<EncryptTable> encryptTable = rule.findEncryptTable(columnSegment.getColumnBoundInfo().getOriginalTable().getValue());
        String columnName = columnSegment.getIdentifier().getValue();
        ShardingSpherePreconditions.checkState(!encryptTable.isPresent() || !encryptTable.get().isEncryptColumn(columnName), () -> new UnsupportedEncryptSQLException("ORDER BY"));
    }
}

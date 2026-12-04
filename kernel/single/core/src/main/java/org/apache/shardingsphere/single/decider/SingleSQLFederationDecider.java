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

package org.apache.shardingsphere.single.decider;

import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dal.ExplainStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedTable;
import org.apache.shardingsphere.single.constant.SingleOrder;
import org.apache.shardingsphere.single.rule.SingleRule;
import org.apache.shardingsphere.sql.parser.statement.core.enums.JoinType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.JoinTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationDecider;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

/**
 * 通过 {@link SQLFederationDecider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code SingleRule.class}。
 * Single SQL federation decider.
 */
public final class SingleSQLFederationDecider implements SQLFederationDecider<SingleRule> {
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @see SQLFederationDecider#decide
     */
    @Override
    public boolean decide(final SQLStatementContext sqlStatementContext, final List<Object> parameters, final RuleMetaData globalRuleMetaData,
                          final ShardingSphereDatabase database, final SingleRule rule, final Collection<DataNode> includedDataNodes) {
        if (sqlStatementContext instanceof SelectStatementContext) {
            return decide0(sqlStatementContext, database, rule, includedDataNodes);
        } else if (sqlStatementContext instanceof ExplainStatementContext) {
            ExplainStatementContext explainStatementContext = (ExplainStatementContext) sqlStatementContext;
            return decide(explainStatementContext.getExplainableSQLStatementContext(), parameters, globalRuleMetaData, database, rule, includedDataNodes);
        }
        throw new UnsupportedSQLOperationException(String.format("unsupported SQL statement %s in sql federation", sqlStatementContext.getSqlStatement().getClass().getSimpleName()));
    }
    
    /**
     * {@code singleTables}为空时返回 {@code false}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param database 数据库
     * @param rule 当前规则
     * @param includedDataNodes included data nodes
     * @return 条件满足时返回 true
     */
    private boolean decide0(final SQLStatementContext sqlStatementContext, final ShardingSphereDatabase database, final SingleRule rule, final Collection<DataNode> includedDataNodes) {
        Collection<QualifiedTable> singleTables = getSingleTables(sqlStatementContext, database, rule);
        if (singleTables.isEmpty()) {
            return false;
        }
        if (containsView(database, singleTables)) {
            return true;
        }
        if (!includedDataNodes.isEmpty() && !isInnerCommaJoin(sqlStatementContext.getSqlStatement())) {
            return true;
        }
        boolean result = rule.isAllTablesInSameComputeNode(includedDataNodes, singleTables, database);
        includedDataNodes.addAll(getTableDataNodes(rule, singleTables, database));
        return !result;
    }
    
    /**
     * 上层入口见 {@link #decide0}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isInnerCommaJoin(final SQLStatement sqlStatement) {
        SelectStatement selectStatement = (SelectStatement) sqlStatement;
        if (!selectStatement.getFrom().isPresent() || !(selectStatement.getFrom().get() instanceof JoinTableSegment)) {
            return true;
        }
        JoinTableSegment joinTableSegment = (JoinTableSegment) selectStatement.getFrom().get();
        return JoinType.INNER.name().equalsIgnoreCase(joinTableSegment.getJoinType()) || JoinType.COMMA.name().equalsIgnoreCase(joinTableSegment.getJoinType());
    }
    
    /**
     * 为 {@link #decide0} 计算所需结果，返回路径使用 {@code rule.getSingleTables(qualifiedTables, database)}.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param database 数据库
     * @param rule 当前规则
     * @return 结果集合，元素类型为 {@code QualifiedTable}
     */
    private Collection<QualifiedTable> getSingleTables(final SQLStatementContext sqlStatementContext, final ShardingSphereDatabase database, final SingleRule rule) {
        Collection<QualifiedTable> qualifiedTables = rule.getQualifiedTables(sqlStatementContext, database);
        return rule.getSingleTables(qualifiedTables, database);
    }
    
    /**
     * 上层入口见 {@link #decide0}.
     *
     * @param database 数据库
     * @param singleTables single tables
     * @return 条件满足时返回 true
     */
    private boolean containsView(final ShardingSphereDatabase database, final Collection<QualifiedTable> singleTables) {
        for (QualifiedTable each : singleTables) {
            if (database.getSchema(each.getSchemaName()).containsView(each.getTableName())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 取得表实际数据节点集合.
     *
     * @param rule 当前规则
     * @param singleTables single tables
     * @param database 数据库
     * @return 表实际数据节点集合
     */
    private Collection<DataNode> getTableDataNodes(final SingleRule rule, final Collection<QualifiedTable> singleTables, final ShardingSphereDatabase database) {
        Collection<DataNode> result = new HashSet<>(singleTables.size(), 1F);
        for (QualifiedTable each : singleTables) {
            rule.findTableDataNode(database, each).ifPresent(result::add);
        }
        return result;
    }
    
    /**
     * 排序值为 {@code SingleOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return SingleOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code SingleRule.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<SingleRule> getTypeClass() {
        return SingleRule.class;
    }
}

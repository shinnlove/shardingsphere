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

package org.apache.shardingsphere.sharding.route.engine;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dal.ExplainStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.hint.HintManager;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.lifecycle.EntranceSQLRouter;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.HintShardingStrategyConfiguration;
import org.apache.shardingsphere.sharding.constant.ShardingOrder;
import org.apache.shardingsphere.sharding.route.engine.checker.ShardingRouteContextCheckerFactory;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingCondition;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingConditions;
import org.apache.shardingsphere.sharding.route.engine.condition.engine.ShardingConditionEngine;
import org.apache.shardingsphere.sharding.route.engine.type.ShardingRouteEngineFactory;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sharding.rule.ShardingTable;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.CursorSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 分片规则提供的入口路由器。提取命中的逻辑表，将谓词与本次参数转换成分片条件，再选择标准、复合或其他路由算法。
 * Sharding SQL router.
 */
@HighFrequencyInvocation
public final class ShardingSQLRouter implements EntranceSQLRouter<ShardingRule> {
    
    /**
     * 从规则中筛出需要分片的表.构造并按需要合并本次条件，选路由引擎生成目标映射，再做路由后检查.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param globalRuleMetaData 全局规则元数据
     * @param database 数据库
     * @param rule 当前规则
     * @param tableNames 参与语句的表名集合
     * @param props 配置属性
     * @return 本次请求的路由映射
     * @see EntranceSQLRouter#createRouteContext
     */
    @Override
    public RouteContext createRouteContext(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ShardingSphereDatabase database,
                                           final ShardingRule rule, final Collection<String> tableNames, final ConfigurationProperties props) {
        Collection<String> logicTableNames = rule.getShardingLogicTableNames(tableNames);
        if (logicTableNames.isEmpty()) {
            return new RouteContext();
        }
        SQLStatement sqlStatement = queryContext.getSqlStatementContext().getSqlStatement();
        SQLStatementContext routingSQLStatementContext = getRoutingSQLStatementContext(queryContext.getSqlStatementContext(), rule, logicTableNames);
        // 预编译语句此时已经有实际参数，同一语句模板可以生成不同目标。
        ShardingConditions shardingConditions = createShardingConditions(routingSQLStatementContext, queryContext.getParameters(), globalRuleMetaData, database, rule);
        if (routingSQLStatementContext.getSqlStatement() instanceof DMLStatement && shardingConditions.isNeedMerge()) {
            shardingConditions.merge();
        }
        // 选择引擎取决于语句种类和表关系；这里取得的是候选节点映射。
        RouteContext result = ShardingRouteEngineFactory.newInstance(rule, database, queryContext, shardingConditions, logicTableNames, props).route(rule);
        checkRouteContext(queryContext, database, rule, props, sqlStatement, shardingConditions, result);
        return result;
    }
    
    /**
     * 取得路由SQL语句上下文.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param rule 当前规则
     * @param logicTableNames 逻辑表名集合
     * @return 已绑定的语句上下文
     */
    private SQLStatementContext getRoutingSQLStatementContext(final SQLStatementContext sqlStatementContext, final ShardingRule rule, final Collection<String> logicTableNames) {
        if (!(sqlStatementContext instanceof ExplainStatementContext) || !"MySQL".equals(sqlStatementContext.getSqlStatement().getDatabaseType().getType())) {
            return sqlStatementContext;
        }
        SQLStatementContext explainableSQLStatementContext = ((ExplainStatementContext) sqlStatementContext).getExplainableSQLStatementContext();
        if (!(explainableSQLStatementContext instanceof SelectStatementContext) || 1 != logicTableNames.size() || 1 != explainableSQLStatementContext.getTablesContext().getSimpleTables().size()
                || ((SelectStatementContext) explainableSQLStatementContext).isContainsJoinQuery()) {
            return sqlStatementContext;
        }
        return hasShardingHint(rule, logicTableNames.iterator().next()) ? explainableSQLStatementContext : sqlStatementContext;
    }
    
    /**
     * 检查是否具有分片Hint.
     *
     * @param rule 当前规则
     * @param logicTableName SQL 中使用的逻辑表名
     * @return 条件满足时返回 true
     */
    private boolean hasShardingHint(final ShardingRule rule, final String logicTableName) {
        ShardingTable shardingTable = rule.getShardingTable(logicTableName);
        boolean databaseHint = rule.getDatabaseShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration
                && !(HintManager.isDatabaseShardingOnly() ? HintManager.getDatabaseShardingValues() : HintManager.getDatabaseShardingValues(logicTableName)).isEmpty();
        return databaseHint || rule.getTableShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration && !HintManager.getTableShardingValues(logicTableName).isEmpty();
    }
    
    /**
     * 对 DML 或带游标属性的语句调用条件引擎.其他类型先用空条件集合交给路由工厂决定范围.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param params 当前调用的参数列表
     * @param globalRuleMetaData 全局规则元数据
     * @param database 数据库
     * @param rule 当前规则
     * @return 路由使用的分片条件
     */
    private ShardingConditions createShardingConditions(final SQLStatementContext sqlStatementContext, final List<Object> params, final RuleMetaData globalRuleMetaData,
                                                        final ShardingSphereDatabase database, final ShardingRule rule) {
        List<ShardingCondition> shardingConditions;
        if (sqlStatementContext.getSqlStatement() instanceof DMLStatement || sqlStatementContext.getSqlStatement().getAttributes().findAttribute(CursorSQLStatementAttribute.class).isPresent()) {
            shardingConditions = new ShardingConditionEngine(globalRuleMetaData, database, rule).createShardingConditions(sqlStatementContext, params);
        } else {
            shardingConditions = Collections.emptyList();
        }
        return new ShardingConditions(shardingConditions, sqlStatementContext, rule);
    }
    
    /**
     * 根据语句和分片条件查找相应检查器，存在时对已经计算的路由结果作后置校验.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param database 数据库
     * @param rule 当前规则
     * @param props 配置属性
     * @param sqlStatement 语法解析得到的语句对象
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     * @param routeContext 本次请求的路由映射
     */
    private void checkRouteContext(final QueryContext queryContext, final ShardingSphereDatabase database, final ShardingRule rule, final ConfigurationProperties props,
                                   final SQLStatement sqlStatement, final ShardingConditions shardingConditions, final RouteContext routeContext) {
        ShardingRouteContextCheckerFactory.newInstance(sqlStatement, shardingConditions).ifPresent(optional -> optional.check(rule, queryContext, database, props, routeContext));
    }
    
    /**
     * 此实现的类型标识为 {@code Type.DATA_NODE}.
     *
     * @see org.apache.shardingsphere.infra.route.SQLRouter#getType
     */
    @Override
    public Type getType() {
        return Type.DATA_NODE;
    }
    
    /**
     * 排序值为 {@code ShardingOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return ShardingOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code ShardingRule.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<ShardingRule> getTypeClass() {
        return ShardingRule.class;
    }
}

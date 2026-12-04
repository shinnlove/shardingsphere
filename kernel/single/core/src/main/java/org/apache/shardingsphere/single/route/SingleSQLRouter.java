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

package org.apache.shardingsphere.single.route;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedTable;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.context.RouteMapper;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.infra.route.lifecycle.DecorateSQLRouter;
import org.apache.shardingsphere.infra.route.lifecycle.EntranceSQLRouter;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;
import org.apache.shardingsphere.infra.rule.attribute.table.TableMapperRuleAttribute;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.single.constant.SingleOrder;
import org.apache.shardingsphere.single.route.engine.SingleRouteEngine;
import org.apache.shardingsphere.single.rule.SingleRule;
import org.apache.shardingsphere.single.rule.attribute.SingleDataNodeRuleAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.CreateTableStatement;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 通过 {@link org.apache.shardingsphere.infra.route.SQLRouter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code Type.DATA_NODE}。
 * Single SQL router.
 */
@HighFrequencyInvocation
public final class SingleSQLRouter implements EntranceSQLRouter<SingleRule>, DecorateSQLRouter<SingleRule> {
    
    /**
     * 创建本次请求的路由映射.
     *
     * @see EntranceSQLRouter#createRouteContext
     */
    @Override
    public RouteContext createRouteContext(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ShardingSphereDatabase database,
                                           final SingleRule rule, final Collection<String> tableNames, final ConfigurationProperties props) {
        if (1 == database.getResourceMetaData().getStorageUnits().size()) {
            return createSingleDataSourceRouteContext(rule, database, queryContext);
        }
        SQLStatementContext sqlStatementContext = queryContext.getSqlStatementContext();
        RouteContext routeContext = new RouteContext();
        Collection<QualifiedTable> singleTables = getSingleTables(database, rule, sqlStatementContext);
        if (singleTables.isEmpty()) {
            return isAllowedToRouteWithSingleLogicalDataSource(database, rule) ? createSingleLogicalDataSourceRouteContext(rule, queryContext) : routeContext;
        }
        return new SingleRouteEngine(singleTables, sqlStatementContext.getSqlStatement(), queryContext.getHintValueContext()).route(routeContext, rule, database);
    }
    
    private boolean isAllowedToRouteWithSingleLogicalDataSource(final ShardingSphereDatabase database, final SingleRule rule) {
        return 1 == rule.getDataSourceNames().size() && isOnlySingleDataNodeRuleAttribute(database);
    }
    
    /**
     * 上层入口见 {@link #isAllowedToRouteWithSingleLogicalDataSource}.
     *
     * @param database 数据库
     * @return 条件满足时返回 true
     */
    private boolean isOnlySingleDataNodeRuleAttribute(final ShardingSphereDatabase database) {
        Collection<DataNodeRuleAttribute> dataNodeRuleAttributes = database.getRuleMetaData().getAttributes(DataNodeRuleAttribute.class);
        return 1 == dataNodeRuleAttributes.size() && dataNodeRuleAttributes.iterator().next() instanceof SingleDataNodeRuleAttribute;
    }
    
    /**
     * {@code singleTables}为空时提前结束本次处理.
     *
     * @see DecorateSQLRouter#decorateRouteContext
     */
    @Override
    public void decorateRouteContext(final RouteContext routeContext, final QueryContext queryContext, final ShardingSphereDatabase database,
                                     final SingleRule rule, final Collection<String> tableNames, final ConfigurationProperties props) {
        SQLStatementContext sqlStatementContext = queryContext.getSqlStatementContext();
        Collection<QualifiedTable> singleTables = getSingleTables(database, rule, sqlStatementContext);
        if (singleTables.isEmpty()) {
            return;
        }
        new SingleRouteEngine(singleTables, sqlStatementContext.getSqlStatement(), queryContext.getHintValueContext()).route(routeContext, rule, database);
    }
    
    /**
     * 处理 {@code createSingleDataSourceRouteContext} 时使用 {@link RouteContext}、{@link RouteUnit}.
     *
     * @param rule 当前规则
     * @param database 数据库
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return 本次请求的路由映射
     */
    private RouteContext createSingleDataSourceRouteContext(final SingleRule rule, final ShardingSphereDatabase database, final QueryContext queryContext) {
        String logicDataSource = rule.getDataSourceNames().iterator().next();
        String actualDataSource = database.getResourceMetaData().getStorageUnits().keySet().iterator().next();
        RouteContext result = new RouteContext();
        Collection<String> tableNames = queryContext.getSqlStatementContext().getTablesContext().getTableNames();
        result.getRouteUnits().add(new RouteUnit(new RouteMapper(logicDataSource, actualDataSource), createTableMappers(tableNames)));
        return result;
    }
    
    /**
     * 处理 {@code createSingleLogicalDataSourceRouteContext} 时使用 {@link RouteContext}、{@link RouteUnit}.
     *
     * @param rule 当前规则
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return 本次请求的路由映射
     */
    private RouteContext createSingleLogicalDataSourceRouteContext(final SingleRule rule, final QueryContext queryContext) {
        String logicDataSource = rule.getDataSourceNames().iterator().next();
        RouteContext result = new RouteContext();
        Collection<String> tableNames = queryContext.getSqlStatementContext().getTablesContext().getTableNames();
        result.getRouteUnits().add(new RouteUnit(new RouteMapper(logicDataSource, logicDataSource), createTableMappers(tableNames)));
        return result;
    }
    
    /**
     * 处理 {@code createTableMappers} 时使用 {@link RouteMapper}.
     *
     * @param tableNames 参与语句的表名集合
     * @return 结果
     */
    private Collection<RouteMapper> createTableMappers(final Collection<String> tableNames) {
        Collection<RouteMapper> result = new LinkedList<>();
        for (String each : tableNames) {
            result.add(new RouteMapper(each, each));
        }
        return result;
    }
    
    /**
     * 由 {@link #createRouteContext} 和 {@link #decorateRouteContext} 复用该处理步骤.
     *
     * @param database 数据库
     * @param rule 当前规则
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 结果集合，元素类型为 {@code QualifiedTable}
     */
    private Collection<QualifiedTable> getSingleTables(final ShardingSphereDatabase database, final SingleRule rule, final SQLStatementContext sqlStatementContext) {
        Collection<QualifiedTable> result = new LinkedList<>();
        Collection<TableMapperRuleAttribute> tableMapperRuleAttributes = database.getRuleMetaData().getAttributes(TableMapperRuleAttribute.class);
        for (QualifiedTable each : rule.getQualifiedTables(sqlStatementContext, database)) {
            if (!isDistributedTable(tableMapperRuleAttributes, each.getTableName())) {
                result.add(each);
            }
        }
        return sqlStatementContext.getSqlStatement() instanceof CreateTableStatement ? result : rule.getSingleTables(result, database);
    }
    
    /**
     * 上层入口见 {@link #getSingleTables}.
     *
     * @param tableMapperRuleAttributes table mapper rule attributes
     * @param tableName 表名
     * @return 条件满足时返回 true
     */
    private boolean isDistributedTable(final Collection<TableMapperRuleAttribute> tableMapperRuleAttributes, final String tableName) {
        for (TableMapperRuleAttribute each : tableMapperRuleAttributes) {
            Collection<String> distributedTableNames = each.getDistributedTableNames();
            if (!distributedTableNames.isEmpty() && distributedTableNames.contains(tableName)) {
                return true;
            }
        }
        return false;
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

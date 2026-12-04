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

package org.apache.shardingsphere.infra.rewrite.engine;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.rewrite.context.SQLRewriteContext;
import org.apache.shardingsphere.infra.rewrite.engine.result.RouteSQLRewriteResult;
import org.apache.shardingsphere.infra.rewrite.engine.result.SQLRewriteUnit;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.ParameterBuilder;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.impl.GroupedParameterBuilder;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.impl.StandardParameterBuilder;
import org.apache.shardingsphere.infra.rewrite.sql.SQLBuilderEngine;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.sql.parser.statement.core.util.SQLUtils;
import org.apache.shardingsphere.sqltranslator.context.SQLTranslatorContext;
import org.apache.shardingsphere.sqltranslator.rule.SQLTranslatorRule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 同库的多个路由单元可以合成一条 UNION ALL。先按实际数据源分组，再根据语句形态和每库合并上限决定物理 SQL 的条数，参数按各子查询的顺序拼接。
 * Route SQL rewrite engine.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
public final class RouteSQLRewriteEngine {
    
    private final SQLTranslatorRule translatorRule;
    
    /** 数据库.  */
    private final ShardingSphereDatabase database;
    
    /** 全局规则元数据.  */
    private final RuleMetaData globalRuleMetaData;
    
    /**
     * 按实际库分组生成改写单元，并结合存储方言进行转换。ExecutionUnit 的数量可能少于 RouteUnit 的数量。
     * Rewrite SQL and parameters.
     *
     * @param sqlRewriteContext 本次 SQL 的改写上下文 (SQL rewrite context)
     * @param routeContext 本次请求的路由映射 (route context)
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @return SQL rewrite result
     */
    public RouteSQLRewriteResult rewrite(final SQLRewriteContext sqlRewriteContext, final RouteContext routeContext, final QueryContext queryContext) {
        int maxUnionSizePerDataSource = queryContext.getMetaData().getProps().getValue(ConfigurationPropertyKey.MAX_UNION_SIZE_PER_DATASOURCE);
        return new RouteSQLRewriteResult(translate(queryContext, createSQLRewriteUnits(sqlRewriteContext, routeContext, maxUnionSizePerDataSource)));
    }
    
    /**
     * 对每个实际数据源分别判断.可合并时生成聚合后的单元，否则让每个 RouteUnit 各自生成 SQL 与参数.
     *
     * @param sqlRewriteContext 本次 SQL 的改写上下文
     * @param routeContext 本次请求的路由映射
     * @param maxUnionSizePerDataSource max union size per data source
     * @return 结果
     */
    private Map<RouteUnit, SQLRewriteUnit> createSQLRewriteUnits(final SQLRewriteContext sqlRewriteContext, final RouteContext routeContext, final int maxUnionSizePerDataSource) {
        Map<RouteUnit, SQLRewriteUnit> result = new LinkedHashMap<>(routeContext.getRouteUnits().size(), 1F);
        for (Entry<String, List<RouteUnit>> entry : aggregateRouteUnitGroups(routeContext.getRouteUnits()).entrySet()) {
            List<RouteUnit> routeUnits = entry.getValue();
            // 保留各表的路由信息，在同一数据源内部决定发送一条 UNION ALL 还是多条 SQL。
            if (isNeedAggregateRewrite(sqlRewriteContext.getSqlStatementContext(), routeUnits, maxUnionSizePerDataSource)) {
                createAggregatedRewriteUnits(sqlRewriteContext, routeContext, routeUnits, maxUnionSizePerDataSource, result);
            } else {
                for (RouteUnit each : routeUnits) {
                    result.put(each, createSQLRewriteUnit(sqlRewriteContext, routeContext, each));
                }
            }
        }
        return result;
    }
    
    /**
     * 以实际数据源名归集 RouteUnit。同库的不同物理表才能在后续阶段作为一组尝试 UNION ALL，集合保留输入遍历顺序.
     *
     * @param routeUnits 参与本次改写的路由单元
     * @return 实际数据源到其路由单元列表的映射
     */
    private Map<String, List<RouteUnit>> aggregateRouteUnitGroups(final Collection<RouteUnit> routeUnits) {
        Map<String, List<RouteUnit>> result = new LinkedHashMap<>(routeUnits.size(), 1F);
        for (RouteUnit each : routeUnits) {
            result.computeIfAbsent(each.getDataSourceMapper().getActualName(), unused -> new ArrayList<>()).add(each);
        }
        return result;
    }
    
    /**
     * 检查同库多路的 SELECT 是否可合并.DISTINCT、子查询、关联、排序、分页或锁子句会排除当前优化. 上限为 1 同样关闭合并.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param routeUnits 路由单元集合
     * @param maxUnionSizePerDataSource max union size per data source
     * @return 布尔值
     */
    private boolean isNeedAggregateRewrite(final SQLStatementContext sqlStatementContext, final Collection<RouteUnit> routeUnits, final int maxUnionSizePerDataSource) {
        if (!(sqlStatementContext instanceof SelectStatementContext) || 1 == routeUnits.size() || 1 == maxUnionSizePerDataSource) {
            return false;
        }
        SelectStatementContext statementContext = (SelectStatementContext) sqlStatementContext;
        if (statementContext.getProjectionsContext().isDistinctRow()) {
            statementContext.setNeedAggregateRewrite(false);
            return false;
        }
        boolean containsSubqueryJoinQuery = statementContext.isContainsSubquery() || statementContext.isContainsJoinQuery();
        boolean containsOrderByLimitClause = !statementContext.getOrderByContext().getItems().isEmpty() || statementContext.getPaginationContext().isHasPagination();
        boolean containsLockClause = statementContext.getSqlStatement().getLock().isPresent();
        boolean result = !containsSubqueryJoinQuery && !containsOrderByLimitClause && !containsLockClause;
        statementContext.setNeedAggregateRewrite(result);
        return result;
    }
    
    /**
     * 同库目标数在上限以内时生成一个合并单元，超过上限就分批。每批从其路由单元中随机取一个作映射键，SQL 的生成仍遍历整批目标.
     *
     * @param sqlRewriteContext 本次语句的 SQL 改写上下文
     * @param routeContext 逻辑表与实际目标之间的路由映射
     * @param routeUnits 参与本次改写的路由单元
     * @param maxUnionSizePerDataSource 单条合并 SQL 允许包含的路由单元上限
     * @param sqlRewriteUnits 接收代表路由单元与合并 SQL 的映射
     */
    private void createAggregatedRewriteUnits(final SQLRewriteContext sqlRewriteContext, final RouteContext routeContext,
                                              final List<RouteUnit> routeUnits, final int maxUnionSizePerDataSource, final Map<RouteUnit, SQLRewriteUnit> sqlRewriteUnits) {
        if (routeUnits.size() <= maxUnionSizePerDataSource) {
            sqlRewriteUnits.put(routeUnits.get(ThreadLocalRandom.current().nextInt(routeUnits.size())), createSQLRewriteUnit(sqlRewriteContext, routeContext, routeUnits));
        } else {
            for (List<RouteUnit> batch : partitionRouteUnits(routeUnits, maxUnionSizePerDataSource)) {
                sqlRewriteUnits.put(batch.get(ThreadLocalRandom.current().nextInt(batch.size())), createSQLRewriteUnit(sqlRewriteContext, routeContext, batch));
            }
        }
    }
    
    /**
     * 按输入顺序切出不超过 batchSize 的连续子列表，末批可少于上限。调用方将各批分别改写为实际 SQL.
     *
     * @param routeUnits 参与本次改写的路由单元
     * @param batchSize 每批最多容纳的路由单元数
     * @return 同一数据源内的路由批次
     */
    private List<List<RouteUnit>> partitionRouteUnits(final List<RouteUnit> routeUnits, final int batchSize) {
        List<List<RouteUnit>> result = new ArrayList<>();
        for (int i = 0; i < routeUnits.size(); i += batchSize) {
            result.add(routeUnits.subList(i, Math.min(i + batchSize, routeUnits.size())));
        }
        return result;
    }
    
    /**
     * 创建SQL改写单元.构造过程使用 {@link SQLBuilderEngine}.
     *
     * @param sqlRewriteContext 本次 SQL 的改写上下文
     * @param routeContext 本次请求的路由映射
     * @param routeUnits 路由单元集合
     * @return {@code SQLRewriteUnit} 类型的结果
     */
    private SQLRewriteUnit createSQLRewriteUnit(final SQLRewriteContext sqlRewriteContext, final RouteContext routeContext, final Collection<RouteUnit> routeUnits) {
        Collection<String> sql = new LinkedList<>();
        List<Object> params = new LinkedList<>();
        boolean containsDollarMarker = sqlRewriteContext.getSqlStatementContext() instanceof SelectStatementContext
                && ((SelectStatementContext) sqlRewriteContext.getSqlStatementContext()).isContainsDollarParameterMarker();
        for (RouteUnit each : routeUnits) {
            sql.add(SQLUtils.trimSemicolon(new SQLBuilderEngine(sqlRewriteContext, each).buildSQL()));
            if (containsDollarMarker && !params.isEmpty()) {
                continue;
            }
            params.addAll(getParameters(sqlRewriteContext, routeContext, each));
        }
        return new SQLRewriteUnit(String.join(" UNION ALL ", sql), params);
    }
    
    /**
     * 创建 {@link SQLRewriteUnit} 作为返回值.
     *
     * @param sqlRewriteContext 本次 SQL 的改写上下文
     * @param routeContext 本次请求的路由映射
     * @param routeUnit 一个目标数据源及其表映射
     * @return {@code SQLRewriteUnit} 类型的结果
     */
    private SQLRewriteUnit createSQLRewriteUnit(final SQLRewriteContext sqlRewriteContext, final RouteContext routeContext, final RouteUnit routeUnit) {
        return new SQLRewriteUnit(getActualSQL(sqlRewriteContext, routeUnit), getParameters(sqlRewriteContext, routeContext, routeUnit));
    }
    
    /**
     * 从新建的 {@link SQLBuilderEngine} 开始计算，返回表达式最终取 {@code buildSQL} 的结果，类型为 {@code String}.
     *
     * @param sqlRewriteContext 本次 SQL 的改写上下文
     * @param routeUnit 一个目标数据源及其表映射
     * @return 实际SQL
     */
    private String getActualSQL(final SQLRewriteContext sqlRewriteContext, final RouteUnit routeUnit) {
        return new SQLBuilderEngine(sqlRewriteContext, routeUnit).buildSQL();
    }
    
    /**
     * 满足 {@code sqlRewriteContext.getParameters().isEmpty()}时返回 {@code Collections.emptyList()}.
     *
     * @param sqlRewriteContext 本次 SQL 的改写上下文
     * @param routeContext 本次请求的路由映射
     * @param routeUnit 一个目标数据源及其表映射
     * @return 参数列表
     */
    private List<Object> getParameters(final SQLRewriteContext sqlRewriteContext, final RouteContext routeContext, final RouteUnit routeUnit) {
        if (sqlRewriteContext.getParameters().isEmpty()) {
            return Collections.emptyList();
        }
        ParameterBuilder parameterBuilder = sqlRewriteContext.getParameterBuilder();
        if (parameterBuilder instanceof StandardParameterBuilder) {
            return parameterBuilder.getParameters();
        }
        return routeContext.getOriginalDataNodes().isEmpty()
                ? ((GroupedParameterBuilder) parameterBuilder).getParameters()
                : buildRouteParameters((GroupedParameterBuilder) parameterBuilder, routeContext, routeUnit);
    }
    
    /**
     * 构建路由参数列表.
     *
     * @param paramBuilder 保存参数改写结果的构建器
     * @param routeContext 本次请求的路由映射
     * @param routeUnit 一个目标数据源及其表映射
     * @return 结果
     */
    private List<Object> buildRouteParameters(final GroupedParameterBuilder paramBuilder, final RouteContext routeContext, final RouteUnit routeUnit) {
        List<Object> result = new LinkedList<>(paramBuilder.getBeforeGenericParameterBuilder().getParameters());
        int count = 0;
        for (Collection<DataNode> each : routeContext.getOriginalDataNodes()) {
            if (isInSameDataNode(each, routeUnit)) {
                result.addAll(paramBuilder.getParameters(count));
            }
            count++;
        }
        result.addAll(paramBuilder.getAfterGenericParameterBuilder().getParameters());
        return result;
    }
    
    /**
     * 实际数据节点集合为空时返回 {@code true}.
     *
     * @param dataNodes 实际数据节点集合
     * @param routeUnit 一个目标数据源及其表映射
     * @return 条件满足时返回 true
     */
    private boolean isInSameDataNode(final Collection<DataNode> dataNodes, final RouteUnit routeUnit) {
        if (dataNodes.isEmpty()) {
            return true;
        }
        for (DataNode each : dataNodes) {
            if (routeUnit.findTableMapper(each.getDataSourceName(), each.getTableName()).isPresent()) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 处理 {@code translate} 时使用 {@link SQLRewriteUnit}.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param sqlRewriteUnits SQL改写单元集合
     * @return 结果
     */
    private Map<RouteUnit, SQLRewriteUnit> translate(final QueryContext queryContext, final Map<RouteUnit, SQLRewriteUnit> sqlRewriteUnits) {
        Map<RouteUnit, SQLRewriteUnit> result = new LinkedHashMap<>(sqlRewriteUnits.size(), 1F);
        Map<String, StorageUnit> storageUnits = database.getResourceMetaData().getStorageUnits();
        for (Entry<RouteUnit, SQLRewriteUnit> entry : sqlRewriteUnits.entrySet()) {
            DatabaseType storageType = storageUnits.get(entry.getKey().getDataSourceMapper().getActualName()).getStorageType();
            String sql = entry.getValue().getSql();
            List<Object> parameters = entry.getValue().getParameters();
            Optional<SQLTranslatorContext> sqlTranslatorContext = translatorRule.translate(sql, parameters, queryContext, storageType, database, globalRuleMetaData);
            String translatedSQL = sqlTranslatorContext.isPresent() ? sqlTranslatorContext.get().getSql() : sql;
            List<Object> translatedParameters = sqlTranslatorContext.isPresent() ? sqlTranslatorContext.get().getParameters() : parameters;
            SQLRewriteUnit sqlRewriteUnit = new SQLRewriteUnit(translatedSQL, translatedParameters);
            result.put(entry.getKey(), sqlRewriteUnit);
        }
        return result;
    }
}

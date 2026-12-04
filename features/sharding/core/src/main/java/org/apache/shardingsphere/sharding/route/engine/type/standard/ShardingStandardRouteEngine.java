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

package org.apache.shardingsphere.sharding.route.engine.type.standard;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.hint.HintManager;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.context.RouteMapper;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.HintShardingStrategyConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.ShardingStrategyConfiguration;
import org.apache.shardingsphere.sharding.exception.algorithm.MismatchedShardingDataSourceRouteInfoException;
import org.apache.shardingsphere.sharding.exception.algorithm.NoShardingDatabaseRouteInfoException;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingCondition;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingConditions;
import org.apache.shardingsphere.sharding.route.engine.condition.value.ListShardingConditionValue;
import org.apache.shardingsphere.sharding.route.engine.condition.value.ShardingConditionValue;
import org.apache.shardingsphere.sharding.route.engine.type.ShardingRouteEngine;
import org.apache.shardingsphere.sharding.route.strategy.ShardingStrategy;
import org.apache.shardingsphere.sharding.route.strategy.ShardingStrategyFactory;
import org.apache.shardingsphere.sharding.route.strategy.type.hint.HintShardingStrategy;
import org.apache.shardingsphere.sharding.route.strategy.type.none.NoneShardingStrategy;
import org.apache.shardingsphere.sharding.rule.BindingTableRule;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sharding.rule.ShardingTable;
import org.apache.shardingsphere.sharding.spi.ShardingAlgorithm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 为单张逻辑表或满足条件的绑定表计算节点。分别选择库策略和表策略，在每个入选库自己的实际表集合上执行第二级筛选。
 * Sharding standard route engine.
 */
@RequiredArgsConstructor
public final class ShardingStandardRouteEngine implements ShardingRouteEngine {
    
    /** SQL 中使用的逻辑表名.  */
    private final String logicTableName;
    
    /** 从 SQL 和参数提取的分片条件.  */
    private final ShardingConditions shardingConditions;
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    /** 保存分条件求出的原始节点分组，输出 RouteContext 时一并传递.  */
    private final Collection<Collection<DataNode>> originalDataNodes = new LinkedList<>();
    
    /** 从 SQL 提取的 Hint 信息.  */
    private final HintValueContext hintValueContext;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    /**
     * 将筛到的 DataNode 转成 RouteUnit，保留数据源及逻辑表到实际表的映射，供 SQL 改写使用.
     *
     * @param shardingRule 运行时分片规则
     * @return 本次请求的路由映射
     * @see ShardingRouteEngine#route
     */
    @Override
    public RouteContext route(final ShardingRule shardingRule) {
        RouteContext result = new RouteContext();
        Collection<DataNode> dataNodes = getDataNodes(shardingRule, shardingRule.getShardingTable(logicTableName));
        result.getOriginalDataNodes().addAll(originalDataNodes);
        for (DataNode each : dataNodes) {
            result.getRouteUnits().add(
                    new RouteUnit(new RouteMapper(each.getDataSourceName(), each.getDataSourceName()), Collections.singleton(new RouteMapper(logicTableName, each.getTableName()))));
        }
        return result;
    }
    
    /**
     * 分别构建分库、分表策略，再在 Hint、SQL 条件和两者混合的取值方式之间分派.
     *
     * @param shardingRule 运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑
     * @return 数据节点集合
     */
    private Collection<DataNode> getDataNodes(final ShardingRule shardingRule, final ShardingTable shardingTable) {
        ShardingStrategy databaseShardingStrategy = createShardingStrategy(shardingRule.getDatabaseShardingStrategyConfiguration(shardingTable),
                shardingRule.getShardingAlgorithms(), shardingRule.getDefaultShardingColumn());
        ShardingStrategy tableShardingStrategy = createShardingStrategy(shardingRule.getTableShardingStrategyConfiguration(shardingTable),
                shardingRule.getShardingAlgorithms(), shardingRule.getDefaultShardingColumn());
        if (isRoutingByHint(shardingRule, shardingTable)) {
            return routeByHint(shardingTable, databaseShardingStrategy, tableShardingStrategy);
        }
        if (isRoutingByShardingConditions(shardingRule, shardingTable)) {
            return routeByShardingConditions(shardingRule, shardingTable, databaseShardingStrategy, tableShardingStrategy);
        }
        return routeByMixedConditions(shardingRule, shardingTable, databaseShardingStrategy, tableShardingStrategy);
    }
    
    /**
     * 分别读取逻辑表实际采用的分库、分表配置。两者都选用 Hint 策略时进入 {@link #routeByHint}.
     *
     * @param shardingRule 当前数据库的运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @return 两级均使用 Hint 策略时为 true
     */
    private boolean isRoutingByHint(final ShardingRule shardingRule, final ShardingTable shardingTable) {
        return shardingRule.getDatabaseShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration
                && shardingRule.getTableShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration;
    }
    
    /**
     * 遍历整条语句的表名，任一表命中库或表的 SQL 分片提示时启用 SQL Hint 取值路径.
     *
     * @return 至少一个相关表匹配 SQL 分片提示时返回 true
     */
    private boolean isRoutingBySQLHint() {
        Collection<String> tableNames = sqlStatementContext.getTablesContext().getTableNames();
        for (String each : tableNames) {
            if (hintValueContext.containsHintShardingValue(each)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 把分库和分表的提示值交给两级路由。两种值的来源均由 {@link #isRoutingBySQLHint} 对整条语句的判断决定.
     *
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @param databaseShardingStrategy 当前逻辑表使用的分库策略
     * @param tableShardingStrategy 当前逻辑表使用的分表策略
     * @return 按当前表的提示值筛出的节点
     */
    private Collection<DataNode> routeByHint(final ShardingTable shardingTable, final ShardingStrategy databaseShardingStrategy, final ShardingStrategy tableShardingStrategy) {
        return route0(shardingTable, databaseShardingStrategy, getDatabaseShardingValuesFromHint(), tableShardingStrategy, getTableShardingValuesFromHint());
    }
    
    /**
     * 分库和分表都未配置 Hint 策略时，两级路由都从已提取的条件中取值.
     *
     * @param shardingRule 当前数据库的运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @return 两个维度均可走普通条件分支时为 true
     */
    private boolean isRoutingByShardingConditions(final ShardingRule shardingRule, final ShardingTable shardingTable) {
        return !(shardingRule.getDatabaseShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration
                || shardingRule.getTableShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration);
    }
    
    /**
     * 无分片条件时从空条件进入两级路由，有条件时逐组计算并保留各组对应的节点.
     *
     * @param shardingRule 运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑
     * @param databaseShardingStrategy 分库策略
     * @param tableShardingStrategy 分表策略
     * @return 结果集合，元素类型为 {@code DataNode}
     */
    private Collection<DataNode> routeByShardingConditions(final ShardingRule shardingRule, final ShardingTable shardingTable,
                                                           final ShardingStrategy databaseShardingStrategy, final ShardingStrategy tableShardingStrategy) {
        return shardingConditions.getConditions().isEmpty()
                ? route0(shardingTable, databaseShardingStrategy, Collections.emptyList(), tableShardingStrategy, Collections.emptyList())
                : routeByShardingConditionsWithCondition(shardingRule, shardingTable, databaseShardingStrategy, tableShardingStrategy);
    }
    
    /**
     * 逐组读取 WHERE 或写入语句已提取的分片条件，分别按库、表策略的列取值。每组命中的节点同时记入 originalDataNodes，供后续按组处理.
     *
     * @param shardingRule 当前数据库的运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @param databaseShardingStrategy 当前逻辑表使用的分库策略
     * @param tableShardingStrategy 当前逻辑表使用的分表策略
     * @return 所有条件组命中的数据节点
     */
    private Collection<DataNode> routeByShardingConditionsWithCondition(final ShardingRule shardingRule, final ShardingTable shardingTable,
                                                                        final ShardingStrategy databaseShardingStrategy, final ShardingStrategy tableShardingStrategy) {
        Collection<DataNode> result = new LinkedList<>();
        for (ShardingCondition each : shardingConditions.getConditions()) {
            Collection<DataNode> dataNodes = route0(shardingTable,
                    databaseShardingStrategy, getShardingValuesFromShardingConditions(shardingRule, databaseShardingStrategy.getShardingColumns(), each),
                    tableShardingStrategy, getShardingValuesFromShardingConditions(shardingRule, tableShardingStrategy.getShardingColumns(), each));
            result.addAll(dataNodes);
            originalDataNodes.add(dataNodes);
        }
        return result;
    }
    
    /**
     * 只有一个维度使用 Hint。存在条件组时逐组路由，缺少条件组时仅把提示值交给启用 Hint 的维度.
     *
     * @param shardingRule 当前数据库的运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @param databaseShardingStrategy 当前逻辑表使用的分库策略
     * @param tableShardingStrategy 当前逻辑表使用的分表策略
     * @return 混合策略得到的数据节点
     */
    private Collection<DataNode> routeByMixedConditions(final ShardingRule shardingRule, final ShardingTable shardingTable,
                                                        final ShardingStrategy databaseShardingStrategy, final ShardingStrategy tableShardingStrategy) {
        return shardingConditions.getConditions().isEmpty()
                ? routeByMixedConditionsWithHint(shardingRule, shardingTable, databaseShardingStrategy, tableShardingStrategy)
                : routeByMixedConditionsWithCondition(shardingRule, shardingTable, databaseShardingStrategy, tableShardingStrategy);
    }
    
    /**
     * 对每组条件独立计算两个维度。Hint 维从提示取值，另一维按自身分片列从本组条件取值。记录每组目标后汇总.
     *
     * @param shardingRule 当前数据库的运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @param databaseShardingStrategy 当前逻辑表使用的分库策略
     * @param tableShardingStrategy 当前逻辑表使用的分表策略
     * @return 各条件组的目标节点
     */
    private Collection<DataNode> routeByMixedConditionsWithCondition(final ShardingRule shardingRule, final ShardingTable shardingTable,
                                                                     final ShardingStrategy databaseShardingStrategy, final ShardingStrategy tableShardingStrategy) {
        Collection<DataNode> result = new LinkedList<>();
        for (ShardingCondition each : shardingConditions.getConditions()) {
            Collection<DataNode> dataNodes = route0(shardingTable, databaseShardingStrategy,
                    getDatabaseShardingValues(shardingRule, databaseShardingStrategy, each), tableShardingStrategy, getTableShardingValues(shardingRule, tableShardingStrategy, each));
            result.addAll(dataNodes);
            originalDataNodes.add(dataNodes);
        }
        return result;
    }
    
    /**
     * 当前没有 SQL 分片条件。分库为 Hint 策略就仅传库提示值，否则仅传表提示值，另一维以空条件进入两级路由.
     *
     * @param shardingRule 当前数据库的运行时分片规则
     * @param shardingTable 逻辑表的分片拓扑及策略配置
     * @param databaseShardingStrategy 当前逻辑表使用的分库策略
     * @param tableShardingStrategy 当前逻辑表使用的分表策略
     * @return 启用提示的一维筛选后保留的节点
     */
    private Collection<DataNode> routeByMixedConditionsWithHint(final ShardingRule shardingRule, final ShardingTable shardingTable,
                                                                final ShardingStrategy databaseShardingStrategy, final ShardingStrategy tableShardingStrategy) {
        if (shardingRule.getDatabaseShardingStrategyConfiguration(shardingTable) instanceof HintShardingStrategyConfiguration) {
            return route0(shardingTable, databaseShardingStrategy, getDatabaseShardingValuesFromHint(), tableShardingStrategy, Collections.emptyList());
        }
        return route0(shardingTable, databaseShardingStrategy, Collections.emptyList(), tableShardingStrategy, getTableShardingValuesFromHint());
    }
    
    /**
     * 可从本类的 {@link #routeByMixedConditionsWithCondition} 跟入此方法.
     *
     * @param shardingRule 运行时分片规则
     * @param databaseShardingStrategy 分库策略
     * @param shardingCondition 一组分片条件
     * @return 用于选择数据源的分片值
     */
    private List<ShardingConditionValue> getDatabaseShardingValues(final ShardingRule shardingRule, final ShardingStrategy databaseShardingStrategy, final ShardingCondition shardingCondition) {
        return isGettingShardingValuesFromHint(databaseShardingStrategy)
                ? getDatabaseShardingValuesFromHint()
                : getShardingValuesFromShardingConditions(shardingRule, databaseShardingStrategy.getShardingColumns(), shardingCondition);
    }
    
    /**
     * 可从本类的 {@link #routeByMixedConditionsWithCondition} 跟入此方法.
     *
     * @param shardingRule 运行时分片规则
     * @param tableShardingStrategy 分表策略
     * @param shardingCondition 一组分片条件
     * @return 用于选择实际表的分片值
     */
    private List<ShardingConditionValue> getTableShardingValues(final ShardingRule shardingRule, final ShardingStrategy tableShardingStrategy, final ShardingCondition shardingCondition) {
        return isGettingShardingValuesFromHint(tableShardingStrategy)
                ? getTableShardingValuesFromHint()
                : getShardingValuesFromShardingConditions(shardingRule, tableShardingStrategy.getShardingColumns(), shardingCondition);
    }
    
    /**
     * 最终按 {@code shardingStrategy instanceof HintShardingStrategy} 判断.
     *
     * @param shardingStrategy 分片策略
     * @return 条件满足时返回 true
     */
    private boolean isGettingShardingValuesFromHint(final ShardingStrategy shardingStrategy) {
        return shardingStrategy instanceof HintShardingStrategy;
    }
    
    /**
     * 语句涉及的任一表带 SQL 分片 Hint 时，从 SQL 提示中查找本逻辑表的库值。整条语句没有此类提示时才读取线程 HintManager.
     *
     * @return 本逻辑表可用于分库的提示值，缺省时为空列表
     */
    private List<ShardingConditionValue> getDatabaseShardingValuesFromHint() {
        if (isRoutingBySQLHint()) {
            return getDatabaseShardingValuesFromSQLHint();
        }
        return getShardingConditions(HintManager.isDatabaseShardingOnly() ? HintManager.getDatabaseShardingValues() : HintManager.getDatabaseShardingValues(logicTableName));
    }
    
    /**
     * 遍历语句涉及的表，为当前逻辑表收集适用的 SQL 分库提示值，再用 {@link #getShardingConditions} 包装.
     *
     * @return 用于选择数据源的分片值来源于SQLHint
     */
    private List<ShardingConditionValue> getDatabaseShardingValuesFromSQLHint() {
        Collection<Comparable<?>> shardingValues = new LinkedList<>();
        Collection<String> tableNames = sqlStatementContext.getTablesContext().getTableNames();
        for (String each : tableNames) {
            if (each.equals(logicTableName) && hintValueContext.containsHintShardingDatabaseValue(each)) {
                shardingValues.addAll(hintValueContext.getHintShardingDatabaseValue(each));
            }
        }
        return getShardingConditions(shardingValues);
    }
    
    /**
     * 按语句级开关选择 SQL Hint 或线程 HintManager。SQL 分支中本表没有分表值时返回空列表.
     *
     * @return 本逻辑表可用于分表的提示值，缺省时为空列表
     */
    private List<ShardingConditionValue> getTableShardingValuesFromHint() {
        if (isRoutingBySQLHint()) {
            return getTableShardingValuesFromSQLHint();
        }
        return getShardingConditions(HintManager.getTableShardingValues(logicTableName));
    }
    
    /**
     * 遍历语句涉及的表，为当前逻辑表收集适用的 SQL 分表提示值，再用 {@link #getShardingConditions} 包装.
     *
     * @return 用于选择实际表的分片值来源于SQLHint
     */
    private List<ShardingConditionValue> getTableShardingValuesFromSQLHint() {
        Collection<Comparable<?>> shardingValues = new LinkedList<>();
        Collection<String> tableNames = sqlStatementContext.getTablesContext().getTableNames();
        for (String each : tableNames) {
            if (each.equals(logicTableName) && hintValueContext.containsHintShardingTableValue(each)) {
                shardingValues.addAll(hintValueContext.getHintShardingTableValue(each));
            }
        }
        return getShardingConditions(shardingValues);
    }
    
    /**
     * 把调用方提供的 Hint 值包装成当前逻辑表的列表条件，列名留空。没有值时直接返回空列表.
     *
     * @param shardingValue 来自 SQL Hint 或线程 HintManager 的候选分片值
     * @return 空列表或包含一个列表分片条件的集合
     */
    private List<ShardingConditionValue> getShardingConditions(final Collection<Comparable<?>> shardingValue) {
        return shardingValue.isEmpty() ? Collections.emptyList() : Collections.singletonList(new ListShardingConditionValue<>("", logicTableName, shardingValue));
    }
    
    /**
     * 只取属于目标表或其绑定组、且列名在当前策略分片列集合中的条件值.
     *
     * @param shardingRule 运行时分片规则
     * @param shardingColumns 分片各列
     * @param shardingCondition 一组分片条件
     * @return 分片值集合来源于分片条件集合
     */
    private List<ShardingConditionValue> getShardingValuesFromShardingConditions(final ShardingRule shardingRule, final Collection<String> shardingColumns, final ShardingCondition shardingCondition) {
        List<ShardingConditionValue> result = new ArrayList<>(shardingColumns.size());
        for (ShardingConditionValue each : shardingCondition.getValues()) {
            Optional<BindingTableRule> bindingTableRule = shardingRule.findBindingTableRule(each.getTableName());
            if ((logicTableName.equalsIgnoreCase(each.getTableName()) || bindingTableRule.isPresent() && bindingTableRule.get().hasLogicTable(logicTableName))
                    && shardingColumns.contains(each.getColumnName())) {
                result.add(each);
            }
        }
        return result;
    }
    
    /**
     * 先调用分库策略取得候选数据源，再逐库计算实际表.不同数据源可拥有不同的实际表集合.
     *
     * @param shardingTable 逻辑表的分片拓扑
     * @param databaseShardingStrategy 分库策略
     * @param databaseShardingValues 用于选择数据源的分片值
     * @param tableShardingStrategy 分表策略
     * @param tableShardingValues 用于选择实际表的分片值
     * @return 结果
     */
    private Collection<DataNode> route0(final ShardingTable shardingTable,
                                        final ShardingStrategy databaseShardingStrategy, final List<ShardingConditionValue> databaseShardingValues,
                                        final ShardingStrategy tableShardingStrategy, final List<ShardingConditionValue> tableShardingValues) {
        // 先缩小数据源范围，再在每一个入选数据源内部计算物理表名。
        Collection<String> routedDataSources = routeDataSources(shardingTable, databaseShardingStrategy, databaseShardingValues);
        Collection<DataNode> result = new LinkedList<>();
        for (String each : routedDataSources) {
            routeTables(shardingTable, each, tableShardingStrategy, tableShardingValues, result);
        }
        return result;
    }
    
    /**
     * 没有可用分库值时保留该逻辑表的全部候选数据源，否则用分库策略筛选并验证结果.
     *
     * @param shardingTable 逻辑表的分片拓扑
     * @param databaseShardingStrategy 分库策略
     * @param databaseShardingValues 用于选择数据源的分片值
     * @return 结果
     */
    private Collection<String> routeDataSources(final ShardingTable shardingTable, final ShardingStrategy databaseShardingStrategy, final List<ShardingConditionValue> databaseShardingValues) {
        if (databaseShardingValues.isEmpty()) {
            return shardingTable.getActualDataSourceNames();
        }
        Collection<String> result = databaseShardingStrategy.doSharding(shardingTable.getActualDataSourceNames(), databaseShardingValues, shardingTable.getDataSourceDataNode(), props);
        ShardingSpherePreconditions.checkNotEmpty(result, () -> new NoShardingDatabaseRouteInfoException(shardingTable.getActualDataSourceNames(), databaseShardingValues));
        ShardingSpherePreconditions.checkState(shardingTable.getActualDataSourceNames().containsAll(result),
                () -> new MismatchedShardingDataSourceRouteInfoException(result, shardingTable.getActualDataSourceNames(), databaseShardingValues));
        return result;
    }
    
    /**
     * 在指定数据源自己的实际表范围内执行分表策略.此次缺少分表条件时保留该库中该逻辑表的候选表.
     *
     * @param shardingTable 逻辑表的分片拓扑
     * @param routedDataSource routed data source
     * @param tableShardingStrategy 分表策略
     * @param tableShardingValues 用于选择实际表的分片值
     * @param result 结果
     */
    private void routeTables(final ShardingTable shardingTable, final String routedDataSource,
                             final ShardingStrategy tableShardingStrategy, final List<ShardingConditionValue> tableShardingValues, final Collection<DataNode> result) {
        Collection<String> availableTargetTables = shardingTable.getActualTableNames(routedDataSource);
        Collection<String> routedTables = tableShardingValues.isEmpty()
                ? availableTargetTables
                : tableShardingStrategy.doSharding(availableTargetTables, tableShardingValues, shardingTable.getTableDataNode(), props);
        for (String each : routedTables) {
            result.add(new DataNode(routedDataSource, (String) null, each));
        }
    }
    
    /**
     * 创建分片策略.构造过程使用 {@link NoneShardingStrategy}.
     *
     * @param shardingStrategyConfig 分片策略配置
     * @param shardingAlgorithms 按名称索引的分片算法
     * @param defaultShardingColumn 默认分片列
     * @return {@code ShardingStrategy} 类型的结果
     */
    private ShardingStrategy createShardingStrategy(final ShardingStrategyConfiguration shardingStrategyConfig, final Map<String, ShardingAlgorithm> shardingAlgorithms,
                                                    final String defaultShardingColumn) {
        return null == shardingStrategyConfig ? new NoneShardingStrategy()
                : ShardingStrategyFactory.newInstance(shardingStrategyConfig, shardingAlgorithms.get(shardingStrategyConfig.getShardingAlgorithmName()), defaultShardingColumn);
    }
}

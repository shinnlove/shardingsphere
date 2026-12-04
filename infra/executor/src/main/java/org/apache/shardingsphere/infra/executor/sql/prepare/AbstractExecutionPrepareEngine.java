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

package org.apache.shardingsphere.infra.executor.sql.prepare;

import com.google.common.collect.Lists;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroup;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupReportContext;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContext;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

/**
 * 先按数据源汇总执行单元，结合每次查询的连接上限分组，再决定连接模式。连接数约束作用于同一数据源的这些任务。
 * Abstract execution prepare engine.
 * 
 * @param <T> type of input value
 */
@HighFrequencyInvocation
public abstract class AbstractExecutionPrepareEngine<T> implements ExecutionPrepareEngine<T> {
    
    private final int maxConnectionsSizePerQuery;
    
    @SuppressWarnings("rawtypes")
    private final Map<ShardingSphereRule, ExecutionPrepareDecorator> decorators;
    
    /**
     * 记录单次查询在每个数据源上的连接上限，并根据已构建的规则取得有序的执行准备装饰器.
     *
     * @param maxConnectionsSizePerQuery 一次查询在每个数据源上的连接上限
     * @param rules 当前数据库已构建的规则集合
     */
    protected AbstractExecutionPrepareEngine(final int maxConnectionsSizePerQuery, final Collection<ShardingSphereRule> rules) {
        this.maxConnectionsSizePerQuery = maxConnectionsSizePerQuery;
        decorators = OrderedSPILoader.getServices(ExecutionPrepareDecorator.class, rules);
    }
    
    /**
     * 没有指定连接偏移时，以空映射委托给五参数 prepare。该重载按物理库分组，未指定偏移的库从 0 开始准备连接.
     *
     * @param databaseName 逻辑数据库名称
     * @param executionContext 下推执行上下文
     * @param executionUnits 待执行的物理 SQL 单元
     * @param reportContext 传入执行组的报告上下文
     * @return 已按库和连接约束准备的执行组上下文
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see ExecutionPrepareEngine#prepare
     */
    @Override
    public final ExecutionGroupContext<T> prepare(final String databaseName, final ExecutionContext executionContext, final Collection<ExecutionUnit> executionUnits,
                                                  final ExecutionGroupReportContext reportContext) throws SQLException {
        return prepare(databaseName, executionContext, Collections.emptyMap(), executionUnits, reportContext);
    }
    
    /**
     * 先按物理数据源归集执行单元，再把每个库的单元拆成连接可容纳的组。单元数超过连接上限时选择 CONNECTION_STRICTLY，随后由具体引擎准备各组并应用规则装饰器.
     *
     * @param databaseName 逻辑数据库名
     * @param executionContext 包含路由结果的本次执行上下文
     * @param connectionOffsets 各数据源获取连接时使用的起始偏移
     * @param executionUnits 待准备的物理 SQL 执行单元
     * @param reportContext 执行组使用的报告上下文
     * @return 带报告信息的执行组上下文
     * @throws SQLException 准备数据库执行组时底层操作失败
     * @see ExecutionPrepareEngine#prepare
     */
    @Override
    public final ExecutionGroupContext<T> prepare(final String databaseName, final ExecutionContext executionContext, final Map<String, Integer> connectionOffsets,
                                                  final Collection<ExecutionUnit> executionUnits, final ExecutionGroupReportContext reportContext) throws SQLException {
        Collection<ExecutionGroup<T>> result = new LinkedList<>();
        for (Entry<String, List<ExecutionUnit>> entry : aggregateExecutionUnitGroups(executionUnits).entrySet()) {
            String dataSourceName = entry.getKey();
            List<ExecutionUnit> groupedExecutionUnits = entry.getValue();
            List<List<ExecutionUnit>> executionUnitGroups = group(groupedExecutionUnits);
            // 同一数据源的单元数超过每查询连接上限时复用连接；否则优先保留流式读取能力。
            ConnectionMode connectionMode = maxConnectionsSizePerQuery < groupedExecutionUnits.size() ? ConnectionMode.CONNECTION_STRICTLY : ConnectionMode.MEMORY_STRICTLY;
            result.addAll(group(databaseName, dataSourceName, connectionOffsets.getOrDefault(dataSourceName, 0), executionUnitGroups, connectionMode));
        }
        return decorate(executionContext.getRouteContext(), result, reportContext);
    }
    
    /**
     * 用单元数除以单库连接上限并向上取整，得到每组容纳的 SQL 数。按原顺序切分，因此组数不会超过这个连接上限.
     *
     * @param sqlUnits 同一数据源上的 SQL 单元
     * @return 同一数据源内连续切分的 SQL 单元组
     */
    private List<List<ExecutionUnit>> group(final List<ExecutionUnit> sqlUnits) {
        int desiredPartitionSize = Math.max(0 == sqlUnits.size() % maxConnectionsSizePerQuery ? sqlUnits.size() / maxConnectionsSizePerQuery : sqlUnits.size() / maxConnectionsSizePerQuery + 1, 1);
        return Lists.partition(sqlUnits, desiredPartitionSize);
    }
    
    /**
     * 由具体执行引擎把同一数据源的 SQL 分组转换为可执行对象。JDBC 实现在 {@link org.apache.shardingsphere.infra.executor.sql.prepare.driver.DriverExecutionPrepareEngine#group} 中为每组取得对应连接.
     *
     * @param databaseName 逻辑数据库名
     * @param dataSourceName 实际数据源名
     * @param connectionOffset 该数据源获取连接时使用的起始偏移
     * @param executionUnitGroups 同一数据源内已切分的 SQL 单元组
     * @param connectionMode 本次准备阶段选定的连接模式
     * @return 为该数据源准备好的执行组
     * @throws SQLException 准备数据库执行组时底层操作失败
     */
    protected abstract List<ExecutionGroup<T>> group(String databaseName, String dataSourceName,
                                                     int connectionOffset, List<List<ExecutionUnit>> executionUnitGroups, ConnectionMode connectionMode) throws SQLException;
    
    /**
     * 以物理数据源名作为键归集单元。TreeMap 确定数据源的遍历顺序，同一库的列表沿用输入顺序.
     *
     * @param executionUnits 待准备的物理 SQL 执行单元
     * @return 数据源名到所属执行单元的映射
     */
    private Map<String, List<ExecutionUnit>> aggregateExecutionUnitGroups(final Collection<ExecutionUnit> executionUnits) {
        Map<String, List<ExecutionUnit>> result = new TreeMap<>();
        for (ExecutionUnit each : executionUnits) {
            String dataSourceName = each.getDataSourceName();
            result.computeIfAbsent(dataSourceName, unused -> new ArrayList<>(executionUnits.size())).add(each);
        }
        return result;
    }
    
    /**
     * 将各规则的执行准备装饰器按既有顺序作用于当前分组，最后把分组及报告信息包装为 {@link ExecutionGroupContext}.
     *
     * @param routeContext 本次请求的路由映射
     * @param executionGroups 执行分组集合
     * @param reportContext report context
     * @return {@code ExecutionGroupContext<T>} 类型的结果
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private ExecutionGroupContext<T> decorate(final RouteContext routeContext, final Collection<ExecutionGroup<T>> executionGroups, final ExecutionGroupReportContext reportContext) {
        Collection<ExecutionGroup<T>> result = executionGroups;
        for (Entry<ShardingSphereRule, ExecutionPrepareDecorator> each : decorators.entrySet()) {
            result = each.getValue().decorate(routeContext, each.getKey(), result);
        }
        return new ExecutionGroupContext(result, reportContext);
    }
}

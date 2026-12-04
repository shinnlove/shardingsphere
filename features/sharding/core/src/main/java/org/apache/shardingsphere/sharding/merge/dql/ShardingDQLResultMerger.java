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

package org.apache.shardingsphere.sharding.merge.dql;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.binder.context.segment.select.orderby.OrderByItem;
import org.apache.shardingsphere.infra.binder.context.segment.select.pagination.PaginationContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.merge.engine.merger.ResultMerger;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.merge.result.impl.stream.IteratorStreamMergedResult;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.sharding.merge.dql.groupby.GroupByMemoryMergedResult;
import org.apache.shardingsphere.sharding.merge.dql.groupby.GroupByStreamMergedResult;
import org.apache.shardingsphere.sharding.merge.dql.orderby.OrderByStreamMergedResult;
import org.apache.shardingsphere.sharding.merge.dql.pagination.builder.PaginationDecoratorMergedResultBuilder;
import org.apache.shardingsphere.sql.parser.statement.core.enums.OrderDirection;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.IndexOrderByItemSegment;
import org.apache.shardingsphere.sql.parser.statement.core.util.SQLUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 在拼接、排序归并和分组归并之间选择。多路结果的分页装饰位于基础归并之后，因此各分片读取的行数可能大于逻辑页大小。
 * DQL result merger for Sharding.
 */
@RequiredArgsConstructor
public final class ShardingDQLResultMerger implements ResultMerger {
    
    /** 对外使用的数据库协议类型.  */
    private final DatabaseType protocolType;
    
    /**
     * 单结果且无需聚合改写时直接使用迭代游标.其他情况先建立列标签到下标的映射，再选归并方式及分页装饰.
     *
     * @param queryResults 各目标返回的查询结果
     * @param sqlStatementContext 已绑定的语句上下文
     * @param database 数据库
     * @param connectionContext 连接级上下文
     * @return 归并结果游标
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see ResultMerger#merge
     */
    @Override
    public MergedResult merge(final List<QueryResult> queryResults, final SQLStatementContext sqlStatementContext,
                              final ShardingSphereDatabase database, final ConnectionContext connectionContext) throws SQLException {
        if (1 == queryResults.size() && !isNeedAggregateRewrite(sqlStatementContext)) {
            return new IteratorStreamMergedResult(queryResults);
        }
        Map<String, Integer> columnLabelIndexMap = getColumnLabelIndexMap(queryResults.get(0));
        SelectStatementContext selectStatementContext = (SelectStatementContext) sqlStatementContext;
        selectStatementContext.setIndexes(columnLabelIndexMap);
        // 先得到全局顺序或全局分组，逻辑分页随后消费这个游标。
        MergedResult mergedResult = build(queryResults, selectStatementContext, columnLabelIndexMap, database);
        return decorate(queryResults, selectStatementContext, mergedResult);
    }
    
    /**
     * 读取 SELECT 上下文里由改写阶段留下的同库聚合改写标志。归并入口用它判断单个物理结果能否直接透传.
     *
     * @param sqlStatementContext 已绑定的 SQL 语句上下文
     * @return 此 SELECT 已标记需要聚合改写时为 true
     */
    private boolean isNeedAggregateRewrite(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext instanceof SelectStatementContext && ((SelectStatementContext) sqlStatementContext).isNeedAggregateRewrite();
    }
    
    /**
     * 取得结果列标签索引映射.
     *
     * @param queryResult 单个查询结果
     * @return 结果列标签索引映射
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private Map<String, Integer> getColumnLabelIndexMap(final QueryResult queryResult) throws SQLException {
        Map<String, Integer> result = new CaseInsensitiveMap<>();
        for (int i = queryResult.getMetaData().getColumnCount(); i > 0; i--) {
            result.put(SQLUtils.getExactlyValue(queryResult.getMetaData().getColumnLabel(i)), i);
        }
        return result;
    }
    
    /**
     * 优先处理分组或聚合，其次处理 DISTINCT，再处理 ORDER BY，剩余查询按结果集顺序迭代.
     *
     * @param queryResults 各目标返回的查询结果
     * @param selectStatementContext 选择语句上下文
     * @param columnLabelIndexMap 结果列标签索引映射
     * @param database 数据库
     * @return 归并结果游标
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private MergedResult build(final List<QueryResult> queryResults, final SelectStatementContext selectStatementContext,
                               final Map<String, Integer> columnLabelIndexMap, final ShardingSphereDatabase database) throws SQLException {
        ShardingSphereSchema schema = selectStatementContext.getTablesContext().getSchemaName()
                .map(database::getSchema).orElseGet(() -> database.findDefaultSchema().orElse(null));
        if (isNeedProcessGroupBy(selectStatementContext)) {
            return getGroupByMergedResult(queryResults, selectStatementContext, columnLabelIndexMap, schema);
        }
        // 将 DISTINCT 的投影转换为分组项，复用跨分片消重逻辑。
        if (isNeedProcessDistinctRow(selectStatementContext)) {
            setGroupByForDistinctRow(selectStatementContext);
            return getGroupByMergedResult(queryResults, selectStatementContext, columnLabelIndexMap, schema);
        }
        if (isNeedProcessOrderBy(selectStatementContext)) {
            return new OrderByStreamMergedResult(queryResults, selectStatementContext, schema);
        }
        return new IteratorStreamMergedResult(queryResults);
    }
    
    /**
     * GROUP BY 项或聚合投影任意一项存在，就需要按组或聚合函数合并分片结果。没有显式 GROUP BY 的聚合查询也进入此分支.
     *
     * @param selectStatementContext 带投影和分组信息的 SELECT 上下文
     * @return 归并需要处理分组或聚合时为 true
     */
    private boolean isNeedProcessGroupBy(final SelectStatementContext selectStatementContext) {
        return !selectStatementContext.getGroupByContext().getItems().isEmpty() || !selectStatementContext.getProjectionsContext().getAggregationProjections().isEmpty();
    }
    
    /**
     * 读取投影上下文的整行 DISTINCT 标志，供归并器判断是否按行去重.
     *
     * @param selectStatementContext 带投影和分组信息的 SELECT 上下文
     * @return 查询要求整行去重时为 true
     */
    private boolean isNeedProcessDistinctRow(final SelectStatementContext selectStatementContext) {
        return selectStatementContext.getProjectionsContext().isDistinctRow();
    }
    
    /**
     * 处理 {@code setGroupByForDistinctRow} 时使用 {@link DatabaseTypeRegistry}、{@link OrderByItem}.
     *
     * @param selectStatementContext 选择语句上下文
     */
    private void setGroupByForDistinctRow(final SelectStatementContext selectStatementContext) {
        NullsOrderType nullsOrderType = new DatabaseTypeRegistry(selectStatementContext.getSqlStatement().getDatabaseType()).getDialectDatabaseMetaData().getDefaultNullsOrderType()
                .getResolvedOrderType(OrderDirection.ASC.name());
        for (int index = 1; index <= selectStatementContext.getProjectionsContext().getExpandProjections().size(); index++) {
            OrderByItem orderByItem = new OrderByItem(new IndexOrderByItemSegment(-1, -1, index, OrderDirection.ASC, nullsOrderType));
            orderByItem.setIndex(index);
            selectStatementContext.getGroupByContext().getItems().add(orderByItem);
        }
    }
    
    /**
     * 分组键与排序项一致时同组数据可顺序归集.否则按组在内存中保存中间状态.
     *
     * @param queryResults 各目标返回的查询结果
     * @param selectStatementContext 选择语句上下文
     * @param columnLabelIndexMap 结果列标签索引映射
     * @param schema Schema
     * @return 归并结果游标
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private MergedResult getGroupByMergedResult(final List<QueryResult> queryResults, final SelectStatementContext selectStatementContext,
                                                final Map<String, Integer> columnLabelIndexMap, final ShardingSphereSchema schema) throws SQLException {
        return selectStatementContext.isSameGroupByAndOrderByItems()
                ? new GroupByStreamMergedResult(columnLabelIndexMap, queryResults, selectStatementContext, schema)
                : new GroupByMemoryMergedResult(queryResults, selectStatementContext, schema);
    }
    
    /**
     * 最终按 {@code !selectStatementContext.getOrderByContext().getItems().isEmpty()} 判断.
     *
     * @param selectStatementContext 选择语句上下文
     * @return 条件满足时返回 true
     */
    private boolean isNeedProcessOrderBy(final SelectStatementContext selectStatementContext) {
        return !selectStatementContext.getOrderByContext().getItems().isEmpty();
    }
    
    /**
     * 多结果、有分页且方言提供对应构建器时，将逻辑分页窗口套在已归并的游标外层.
     *
     * @param queryResults 各目标返回的查询结果
     * @param selectStatementContext 选择语句上下文
     * @param mergedResult 归并后的结果游标
     * @return 归并结果游标
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private MergedResult decorate(final List<QueryResult> queryResults, final SelectStatementContext selectStatementContext, final MergedResult mergedResult) throws SQLException {
        PaginationContext paginationContext = selectStatementContext.getPaginationContext();
        if (!paginationContext.isHasPagination() || 1 == queryResults.size()) {
            return mergedResult;
        }
        Optional<PaginationDecoratorMergedResultBuilder> paginationDecoratorMergedResultBuilder = DatabaseTypedSPILoader.findService(PaginationDecoratorMergedResultBuilder.class, protocolType);
        return paginationDecoratorMergedResultBuilder.isPresent() ? paginationDecoratorMergedResultBuilder.get().build(mergedResult, paginationContext) : mergedResult;
    }
}

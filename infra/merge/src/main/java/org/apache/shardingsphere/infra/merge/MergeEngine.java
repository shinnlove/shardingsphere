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

package org.apache.shardingsphere.infra.merge;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.merge.engine.ResultProcessEngine;
import org.apache.shardingsphere.infra.merge.engine.decorator.ResultDecorator;
import org.apache.shardingsphere.infra.merge.engine.decorator.ResultDecoratorEngine;
import org.apache.shardingsphere.infra.merge.engine.decorator.impl.TransparentResultDecorator;
import org.apache.shardingsphere.infra.merge.engine.merger.ResultMerger;
import org.apache.shardingsphere.infra.merge.engine.merger.ResultMergerEngine;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.merge.result.impl.transparent.TransparentMergedResult;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;

import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 组织规则提供的结果归并与装饰。具体如何排序、分组或分页属于分片规则的 DQL 归并器。
 * Merge engine.
 */
@HighFrequencyInvocation
public final class MergeEngine {
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    /** 数据库.  */
    private final ShardingSphereDatabase database;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    @SuppressWarnings("rawtypes")
    private final Collection<ResultProcessEngine> engines;
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    /**
     * 由 {@code new LinkedList<>(ruleEngines.values())} 初始化 {@code engines}.
     *
     * @param metaData 元数据
     * @param database 数据库
     * @param props 配置属性
     * @param connectionContext 连接级上下文
     */
    public MergeEngine(final ShardingSphereMetaData metaData, final ShardingSphereDatabase database, final ConfigurationProperties props,
                       final ConnectionContext connectionContext) {
        this.metaData = metaData;
        this.database = database;
        this.props = props;
        Map<ShardingSphereRule, ResultProcessEngine> ruleEngines = OrderedSPILoader.getServices(ResultProcessEngine.class, database.getRuleMetaData().getRules());
        engines = new LinkedList<>(ruleEngines.values());
        this.connectionContext = connectionContext;
    }
    
    /**
     * 先让规则归并器处理查询结果。没有适用归并器时用首个物理结果创建透明游标，再依次应用结果装饰器.
     * Merge.
     *
     * @param queryResults 各目标返回的查询结果 (query results)
     * @param queryContext 本次查询的语句、实参及连接上下文 (SQL statement context)
     * @return 归并结果游标 (merged result)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public MergedResult merge(final List<QueryResult> queryResults, final QueryContext queryContext) throws SQLException {
        MergedResult mergedResult = executeMerge(queryResults, queryContext).orElseGet(() -> new TransparentMergedResult(queryResults.get(0)));
        return decorate(mergedResult, queryContext);
    }
    
    /**
     * 为 {@link #merge} 计算所需结果，返回路径使用 {@code Optional.empty()}.
     *
     * @param queryResults 各目标返回的查询结果
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return 匹配到的值，无匹配时为 Optional.empty()
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Optional<MergedResult> executeMerge(final List<QueryResult> queryResults, final QueryContext queryContext) throws SQLException {
        for (ResultProcessEngine each : engines) {
            if (each instanceof ResultMergerEngine) {
                Optional<ShardingSphereRule> rule = database.getRuleMetaData().findSingleRule(each.getTypeClass());
                if (rule.isPresent()) {
                    ResultMerger resultMerger =
                            ((ResultMergerEngine) each).newInstance(database.getName(), database.getProtocolType(), rule.get(), props, queryContext.getSqlStatementContext());
                    return Optional.of(resultMerger.merge(queryResults, queryContext.getSqlStatementContext(), database, connectionContext));
                }
            }
        }
        return Optional.empty();
    }
    
    /**
     * 依次让已选的结果装饰引擎包装当前结果，后一个接收前一个的输出。没有任何装饰引擎时返回输入的归并结果.
     *
     * @param mergedResult 已完成归并的结果游标
     * @param queryContext 携带语句、参数及连接信息的查询上下文
     * @return 装饰链处理后的查询结果
     * @throws SQLException 结果装饰器处理查询结果时发生数据库错误
     */
    @SuppressWarnings("rawtypes")
    private MergedResult decorate(final MergedResult mergedResult, final QueryContext queryContext) throws SQLException {
        MergedResult result = null;
        for (ResultProcessEngine each : engines) {
            if (each instanceof ResultDecoratorEngine) {
                ResultDecorator resultDecorator = getResultDecorator(queryContext.getSqlStatementContext(), each);
                result = null == result ? resultDecorator.decorate(mergedResult, queryContext) : resultDecorator.decorate(result, queryContext);
            }
        }
        return null == result ? mergedResult : result;
    }
    
    /**
     * 用当前数据库、属性和语句上下文向指定引擎请求装饰器。引擎不提供实例时，采用透明装饰器传递已有结果.
     *
     * @param sqlStatementContext 已绑定的 SQL 语句上下文
     * @param resultProcessEngine 当前候选结果处理引擎
     * @return 适用于本语句的结果装饰器
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private ResultDecorator getResultDecorator(final SQLStatementContext sqlStatementContext, final ResultProcessEngine resultProcessEngine) {
        return (ResultDecorator) ((ResultDecoratorEngine) resultProcessEngine).newInstance(metaData, database, props, sqlStatementContext).orElseGet(TransparentResultDecorator::new);
    }
}

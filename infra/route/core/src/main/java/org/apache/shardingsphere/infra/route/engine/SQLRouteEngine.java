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

package org.apache.shardingsphere.infra.route.engine;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.extractor.SQLStatementContextExtractor;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.exception.kernel.syntax.hint.DataSourceHintNotExistsException;
import org.apache.shardingsphere.infra.hint.HintManager;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.route.SQLRouter;
import org.apache.shardingsphere.infra.route.SQLRouter.Type;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.context.RouteMapper;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.infra.route.engine.tableless.router.TablelessSQLRouter;
import org.apache.shardingsphere.infra.route.lifecycle.DecorateSQLRouter;
import org.apache.shardingsphere.infra.route.lifecycle.EntranceSQLRouter;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * 按规则 SPI 顺序组织路由器。显式数据源 Hint 可以直接确定目标。常规路径先计算数据节点，再处理无表语句和数据源级路由。
 * SQL route engine.
 */
@HighFrequencyInvocation
public final class SQLRouteEngine {
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    /** 决定逻辑表到实际数据节点映射的有序路由器.  */
    @SuppressWarnings("rawtypes")
    private final Map<ShardingSphereRule, SQLRouter> dataNodeRouters;
    
    /** 节点计算之后执行的数据源级路由器.  */
    @SuppressWarnings("rawtypes")
    private final Map<ShardingSphereRule, SQLRouter> dataSourceRouters;
    
    /**
     * 由 {@code filterRouters(routers, Type.DATA_NODE)} 初始化 {@code dataNodeRouters}.
     *
     * @param rules 本次处理的规则集合
     * @param props 配置属性
     */
    @SuppressWarnings("rawtypes")
    public SQLRouteEngine(final Collection<ShardingSphereRule> rules, final ConfigurationProperties props) {
        this.props = props;
        Map<ShardingSphereRule, SQLRouter> routers = OrderedSPILoader.getServices(SQLRouter.class, rules);
        dataNodeRouters = filterRouters(routers, Type.DATA_NODE);
        dataSourceRouters = filterRouters(routers, Type.DATA_SOURCE);
    }
    
    @SuppressWarnings("rawtypes")
    private Map<ShardingSphereRule, SQLRouter> filterRouters(final Map<ShardingSphereRule, SQLRouter> routers, final Type type) {
        Map<ShardingSphereRule, SQLRouter> result = new LinkedHashMap<>();
        for (Entry<ShardingSphereRule, SQLRouter> entry : routers.entrySet()) {
            if (type == entry.getValue().getType()) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }
    
    /**
     * 计算本次请求的目标集合。入口路由器产生初始 RouteContext，装饰型路由器可以继续修改已有结果。
     * Route.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @param globalRuleMetaData 全局规则元数据 (global rule meta data)
     * @param database 数据库 (sharding sphere database)
     * @return 本次请求的路由映射 (route context)
     */
    public RouteContext route(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ShardingSphereDatabase database) {
        RouteContext result = new RouteContext();
        Optional<String> dataSourceName = findDataSourceByHint(queryContext.getHintValueContext(), database.getResourceMetaData().getStorageUnits());
        if (dataSourceName.isPresent()) {
            result.getRouteUnits().add(new RouteUnit(new RouteMapper(dataSourceName.get(), dataSourceName.get()), Collections.emptyList()));
            return result;
        }
        Collection<String> tableNames = SQLStatementContextExtractor.getTableNames(database, queryContext.getSqlStatementContext());
        // 先定实际表与节点，然后才轮到数据源级规则处理。
        result = route(queryContext, globalRuleMetaData, database, dataNodeRouters, tableNames, result);
        result = new TablelessSQLRouter().route(queryContext, globalRuleMetaData, database, tableNames, result);
        result = route(queryContext, globalRuleMetaData, database, dataSourceRouters, tableNames, result);
        if (result.getRouteUnits().isEmpty() && 1 == database.getResourceMetaData().getStorageUnits().size()) {
            String singleDataSourceName = database.getResourceMetaData().getStorageUnits().keySet().iterator().next();
            result.getRouteUnits().add(new RouteUnit(new RouteMapper(singleDataSourceName, singleDataSourceName), Collections.emptyList()));
        }
        return result;
    }
    
    /**
     * 计算本次请求的目标集合.入口路由器产生初始 RouteContext，装饰型路由器可以继续修改已有结果.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param globalRuleMetaData 全局规则元数据
     * @param database 数据库
     * @param routers routers
     * @param tableNames 表名集合
     * @param routeContext 本次请求的路由映射
     * @return 本次请求的路由映射
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private RouteContext route(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ShardingSphereDatabase database,
                               final Map<ShardingSphereRule, SQLRouter> routers, final Collection<String> tableNames, final RouteContext routeContext) {
        RouteContext result = routeContext;
        for (Entry<ShardingSphereRule, SQLRouter> entry : routers.entrySet()) {
            if (result.getRouteUnits().isEmpty() && entry.getValue() instanceof EntranceSQLRouter) {
                result = ((EntranceSQLRouter) entry.getValue()).createRouteContext(queryContext, globalRuleMetaData, database, entry.getKey(), tableNames, props);
            } else if (entry.getValue() instanceof DecorateSQLRouter) {
                ((DecorateSQLRouter) entry.getValue()).decorateRouteContext(result, queryContext, database, entry.getKey(), tableNames, props);
            }
        }
        return result;
    }
    
    /**
     * 先检查 HintManager 的显式数据源选择，再查 SQL 中的 Hint.指定了不存在的存储单元时在路由前报错.
     *
     * @param hintValueContext 从 SQL 提取的 Hint 信息
     * @param storageUnits 存储单元集合
     * @return 本次调用返回的 {@code Optional<String>}
     * @throws DataSourceHintNotExistsException 命中方法体中的异常分支
     */
    private Optional<String> findDataSourceByHint(final HintValueContext hintValueContext, final Map<String, StorageUnit> storageUnits) {
        Optional<String> result = HintManager.isInstantiated() && HintManager.getDataSourceName().isPresent() ? HintManager.getDataSourceName() : hintValueContext.findHintDataSourceName();
        if (result.isPresent() && !storageUnits.containsKey(result.get())) {
            throw new DataSourceHintNotExistsException(result.get());
        }
        return result;
    }
}

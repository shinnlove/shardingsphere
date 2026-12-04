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

package org.apache.shardingsphere.sharding.exception.algorithm;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.sharding.exception.ShardingSQLException;
import org.apache.shardingsphere.sharding.route.engine.condition.value.ShardingConditionValue;

import java.util.Collection;

/**
 * 在 数据分片 路径上报告 {@code MismatchedShardingDataSourceRouteInfo} 错误。可从
 * {@link org.apache.shardingsphere.sharding.route.engine.type.standard.ShardingStandardRouteEngine#routeDataSources} 的构造位置查看触发条件。
 * Mismatched sharding data source route info exception.
 */
public final class MismatchedShardingDataSourceRouteInfoException extends ShardingSQLException {
    
    private static final long serialVersionUID = -345707079477626285L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param routeDataSourceNames 路由数据源名称集合
     * @param actualDataSourceNames 实际数据源名称集合
     * @param shardingConditionValues 一组分片条件值集合
     */
    public MismatchedShardingDataSourceRouteInfoException(final Collection<String> routeDataSourceNames, final Collection<String> actualDataSourceNames,
                                                          final Collection<ShardingConditionValue> shardingConditionValues) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 55,
                "Some routed data sources do not belong to configured data sources. routed data sources '%s', configured data sources '%s', sharding condition values '%s'.",
                routeDataSourceNames, actualDataSourceNames, shardingConditionValues);
    }
}

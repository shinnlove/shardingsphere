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

/**
 * 在 数据分片 路径上报告 {@code NoShardingTableRouteFactor} 错误。可从 {@link org.apache.shardingsphere.sharding.route.engine.type.complex.ShardingCartesianRouteEngine#findRoutingTable}
 * 的构造位置查看触发条件。
 * No sharding table route factor exception.
 */
public final class NoShardingTableRouteFactorException extends ShardingSQLException {
    
    private static final long serialVersionUID = 4833188125634678065L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param dataSourceName 数据源名称
     * @param actualTable 实际表
     */
    public NoShardingTableRouteFactorException(final String dataSourceName, final String actualTable) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 57, "Can not find routing table factor, data source '%s', actual table '%s'.", dataSourceName, actualTable);
    }
}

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

package org.apache.shardingsphere.sharding.exception.connection;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.sharding.exception.ShardingSQLException;

import java.util.Collection;

/**
 * 在 数据分片 路径上报告 {@code ShardingDDLRoute} 错误。可从 {@link org.apache.shardingsphere.sharding.route.engine.checker.ddl.ShardingDropIndexRouteContextChecker#validateDropIndexRouteUnit}
 * 的构造位置查看触发条件。
 * Sharding DDL route exception.
 */
public final class ShardingDDLRouteException extends ShardingSQLException {
    
    private static final long serialVersionUID = 1611718269096645289L;
    
    /**
     * 以 {@code XOpenSQLState.GENERAL_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param operation operation
     * @param objectType 对象类型
     * @param objectNames 对象名称集合
     */
    public ShardingDDLRouteException(final String operation, final String objectType, final Collection<String> objectNames) {
        super(XOpenSQLState.GENERAL_ERROR, 40, "'%s %s' can not route correctly for %s '%s'.", operation, objectType, objectType, objectNames);
    }
}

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

package org.apache.shardingsphere.infra.route.postgresql;

import org.apache.shardingsphere.infra.route.engine.tableless.DialectDALStatementBroadcastRouteDecider;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dal.PostgreSQLLoadStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dal.PostgreSQLResetParameterStatement;

/**
 * 通过 {@link DialectDALStatementBroadcastRouteDecider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "PostgreSQL"}。
 * Dialect DAL statement broadcast route decider for PostgreSQL.
 */
public final class PostgreSQLDALStatementBroadcastRouteDecider implements DialectDALStatementBroadcastRouteDecider {
    
    /**
     * 此方法实现 {@link DialectDALStatementBroadcastRouteDecider#isDataSourceBroadcastRoute} 定义的契约.
     */
    @Override
    public boolean isDataSourceBroadcastRoute(final DALStatement sqlStatement) {
        return sqlStatement instanceof PostgreSQLResetParameterStatement || sqlStatement instanceof PostgreSQLLoadStatement;
    }
    
    /**
     * 此实现对 {@code isInstanceBroadcastRoute} 的判断固定为 {@code false}.
     *
     * @see DialectDALStatementBroadcastRouteDecider#isInstanceBroadcastRoute
     */
    @Override
    public boolean isInstanceBroadcastRoute(final DALStatement sqlStatement) {
        return false;
    }
    
    /**
     * 此实现对 {@code isDataSourceUnicastRoute} 的判断固定为 {@code false}.
     *
     * @see DialectDALStatementBroadcastRouteDecider#isDataSourceUnicastRoute
     */
    @Override
    public boolean isDataSourceUnicastRoute(final DALStatement sqlStatement) {
        return false;
    }
    
    /**
     * 适用的数据库方言为 {@code "PostgreSQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "PostgreSQL";
    }
}

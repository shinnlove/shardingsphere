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

package org.apache.shardingsphere.infra.route.mysql;

import org.apache.shardingsphere.infra.route.engine.tableless.DialectDALStatementBroadcastRouteDecider;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.AllowNotUseDatabaseSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;
import org.apache.shardingsphere.sql.parser.statement.mysql.dal.resource.MySQLAlterResourceGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.mysql.dal.resource.MySQLCreateResourceGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.mysql.dal.resource.MySQLDropResourceGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.mysql.dal.resource.MySQLSetResourceGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.mysql.dal.show.variable.MySQLShowVariablesStatement;

import java.util.Optional;

/**
 * 通过 {@link DialectDALStatementBroadcastRouteDecider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * Dialect DAL statement broadcast route decider for MySQL.
 */
public final class MySQLDALStatementBroadcastRouteDecider implements DialectDALStatementBroadcastRouteDecider {
    
    /**
     * 此实现对 {@code isDataSourceBroadcastRoute} 的判断固定为 {@code false}.
     *
     * @see DialectDALStatementBroadcastRouteDecider#isDataSourceBroadcastRoute
     */
    @Override
    public boolean isDataSourceBroadcastRoute(final DALStatement sqlStatement) {
        return false;
    }
    
    /**
     * 此方法实现 {@link DialectDALStatementBroadcastRouteDecider#isInstanceBroadcastRoute} 定义的契约.
     */
    @Override
    public boolean isInstanceBroadcastRoute(final DALStatement sqlStatement) {
        Optional<AllowNotUseDatabaseSQLStatementAttribute> attribute = sqlStatement.getAttributes().findAttribute(AllowNotUseDatabaseSQLStatementAttribute.class);
        return isResourceGroupStatement(sqlStatement) || attribute.isPresent() && attribute.get().isAllowNotUseDatabase();
    }
    
    private boolean isResourceGroupStatement(final DALStatement sqlStatement) {
        return sqlStatement instanceof MySQLCreateResourceGroupStatement || sqlStatement instanceof MySQLAlterResourceGroupStatement || sqlStatement instanceof MySQLDropResourceGroupStatement
                || sqlStatement instanceof MySQLSetResourceGroupStatement;
    }
    
    /**
     * 最终按 {@code sqlStatement instanceof MySQLShowVariablesStatement} 判断.
     *
     * @see DialectDALStatementBroadcastRouteDecider#isDataSourceUnicastRoute
     */
    @Override
    public boolean isDataSourceUnicastRoute(final DALStatement sqlStatement) {
        return sqlStatement instanceof MySQLShowVariablesStatement;
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}

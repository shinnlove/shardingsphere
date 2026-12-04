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

package org.apache.shardingsphere.infra.binder.opengauss;

import org.apache.shardingsphere.infra.binder.context.DialectCommonSQLStatementContextWarpProvider;
import org.apache.shardingsphere.infra.binder.postgresql.PostgreSQLSQLStatementContextWarpProvider;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

import java.util.Collection;

/**
 * 通过 {@link DialectCommonSQLStatementContextWarpProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * Common SQL Statement context warp provider for openGauss.
 */
public final class OpenGaussSQLStatementContextWarpProvider implements DialectCommonSQLStatementContextWarpProvider {
    
    private final PostgreSQLSQLStatementContextWarpProvider delegate = new PostgreSQLSQLStatementContextWarpProvider();
    
    /**
     * 取 {@code delegate.getNeedToWarpSQLStatementTypes} 的返回值作为本次调用结果.
     *
     * @see DialectCommonSQLStatementContextWarpProvider#getNeedToWarpSQLStatementTypes
     */
    @Override
    public Collection<Class<? extends SQLStatement>> getNeedToWarpSQLStatementTypes() {
        return delegate.getNeedToWarpSQLStatementTypes();
    }
    
    /**
     * 适用的数据库方言为 {@code "openGauss"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "openGauss";
    }
}

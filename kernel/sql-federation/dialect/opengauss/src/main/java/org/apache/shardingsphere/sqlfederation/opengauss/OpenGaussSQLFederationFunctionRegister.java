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

package org.apache.shardingsphere.sqlfederation.opengauss;

import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.schema.impl.ScalarFunctionImpl;
import org.apache.shardingsphere.sqlfederation.compiler.sql.function.DialectSQLFederationFunctionRegister;
import org.apache.shardingsphere.sqlfederation.compiler.sql.function.opengauss.impl.OpenGaussSystemFunction;
import org.apache.shardingsphere.sqlfederation.postgresql.PostgreSQLSQLFederationFunctionRegister;

import java.util.Collection;
import java.util.Collections;

/**
 * 通过 {@link DialectSQLFederationFunctionRegister} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * SQL federation function register for opengauss.
 */
public final class OpenGaussSQLFederationFunctionRegister implements DialectSQLFederationFunctionRegister {
    
    private final DialectSQLFederationFunctionRegister delegate = new PostgreSQLSQLFederationFunctionRegister();
    
    /**
     * 注册函数.
     *
     * @see DialectSQLFederationFunctionRegister#registerFunction
     */
    @Override
    public void registerFunction(final SchemaPlus schemaPlus, final String schemaName) {
        if ("pg_catalog".equalsIgnoreCase(schemaName)) {
            schemaPlus.add("gs_password_deadline", ScalarFunctionImpl.create(OpenGaussSystemFunction.class, "gsPasswordDeadline"));
            schemaPlus.add("intervaltonum", ScalarFunctionImpl.create(OpenGaussSystemFunction.class, "intervalToNum"));
            schemaPlus.add("gs_password_notifyTime", ScalarFunctionImpl.create(OpenGaussSystemFunction.class, "gsPasswordNotifyTime"));
            schemaPlus.add("version", ScalarFunctionImpl.create(OpenGaussSystemFunction.class, "version"));
            schemaPlus.add("opengauss_version", ScalarFunctionImpl.create(OpenGaussSystemFunction.class, "openGaussVersion"));
        }
        delegate.registerFunction(schemaPlus, schemaName);
    }
    
    /**
     * 取 {@code Collections.singleton} 的返回值作为本次调用结果.
     *
     * @see DialectSQLFederationFunctionRegister#getUnsupportedFunctionNames
     */
    @Override
    public Collection<String> getUnsupportedFunctionNames() {
        return Collections.singleton("NLSSORT");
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

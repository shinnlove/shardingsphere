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

package org.apache.shardingsphere.proxy.backend.opengauss.connector.jdbc;

import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.executor.DialectJDBCResultMetadataChecker;
import org.apache.shardingsphere.proxy.backend.postgresql.connector.jdbc.PostgreSQLJDBCResultMetadataChecker;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;

/**
 * 通过 {@link DialectJDBCResultMetadataChecker} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * JDBC result metadata checker for openGauss.
 */
public final class OpenGaussJDBCResultMetadataChecker implements DialectJDBCResultMetadataChecker {
    
    private final PostgreSQLJDBCResultMetadataChecker delegate = new PostgreSQLJDBCResultMetadataChecker();
    
    /**
     * 将调用交给 {@code delegate.check}.
     *
     * @see DialectJDBCResultMetadataChecker#check
     */
    @Override
    public void check(final Collection<ExecutionUnit> executionUnits, final Statement statement, final String sql) throws SQLException {
        delegate.check(executionUnits, statement, sql);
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

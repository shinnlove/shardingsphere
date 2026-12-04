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

package org.apache.shardingsphere.proxy.backend.opengauss.connector.jdbc.statement;

import org.apache.shardingsphere.proxy.backend.connector.jdbc.statement.StatementMemoryStrictlyFetchSizeSetter;
import org.apache.shardingsphere.proxy.backend.postgresql.connector.jdbc.statement.PostgreSQLStatementMemoryStrictlyFetchSizeSetter;

import java.sql.SQLException;
import java.sql.Statement;

/**
 * 通过 {@link StatementMemoryStrictlyFetchSizeSetter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * Statement memory strictly fetch size setter for openGauss.
 */
public final class OpenGaussStatementMemoryStrictlyFetchSizeSetter implements StatementMemoryStrictlyFetchSizeSetter {
    
    private final PostgreSQLStatementMemoryStrictlyFetchSizeSetter delegate = new PostgreSQLStatementMemoryStrictlyFetchSizeSetter();
    
    /**
     * 将调用交给 {@code delegate.setFetchSize}.
     *
     * @see StatementMemoryStrictlyFetchSizeSetter#setFetchSize
     */
    @Override
    public void setFetchSize(final Statement statement) throws SQLException {
        delegate.setFetchSize(statement);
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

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

package org.apache.shardingsphere.proxy.backend.opengauss.response.header.query;

import org.apache.shardingsphere.database.protocol.opengauss.type.OpenGaussColumnTypeOIDResolver;
import org.apache.shardingsphere.database.protocol.postgresql.type.ColumnTypeOIDResolver;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSetMetaData;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.proxy.backend.postgresql.response.header.query.PostgreSQLQueryHeaderBuilder;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryHeader;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryHeaderBuilder;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Collection;

/**
 * 通过 {@link QueryHeaderBuilder} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * Query header builder for openGauss.
 */
public final class OpenGaussQueryHeaderBuilder implements QueryHeaderBuilder {
    
    private final PostgreSQLQueryHeaderBuilder delegate = new PostgreSQLQueryHeaderBuilder();
    
    private final ColumnTypeOIDResolver columnTypeOIDResolver = new OpenGaussColumnTypeOIDResolver();
    
    /**
     * 取 {@code delegate.build} 的返回值作为本次调用结果.
     *
     * @see QueryHeaderBuilder#build
     */
    @Override
    public QueryHeader build(final ShardingSphereResultSetMetaData resultSetMetaData, final ShardingSphereDatabase database, final String columnName, final String columnLabel,
                             final int columnIndex) throws SQLException {
        return delegate.build(resultSetMetaData, database, columnName, columnLabel, columnIndex);
    }
    
    /**
     * 在此实现中调用 {@code getColumnType}.
     *
     * @see QueryHeaderBuilder#appendProtocolAttributes
     */
    @Override
    @HighFrequencyInvocation
    public void appendProtocolAttributes(final Collection<QueryHeader> queryHeaders, final ResultSet resultSet) throws SQLException {
        for (QueryHeader each : queryHeaders) {
            if (Types.STRUCT == each.getColumnType()) {
                columnTypeOIDResolver.findTypeOID(resultSet.getStatement().getConnection(), each.getColumnTypeName())
                        .ifPresent(typeOID -> each.getProtocolAttributes().put(PostgreSQLQueryHeaderBuilder.TYPE_OID, typeOID));
            }
        }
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

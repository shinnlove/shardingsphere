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

package org.apache.shardingsphere.proxy.backend.handler.tcl.xa.type;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.proxy.backend.connector.DatabaseProxyConnector;
import org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler;
import org.apache.shardingsphere.proxy.backend.response.data.QueryResponseRow;
import org.apache.shardingsphere.proxy.backend.response.header.ResponseHeader;

import java.sql.SQLException;

/**
 * 由 {@link org.apache.shardingsphere.proxy.backend.handler.tcl.xa.XATCLProxyBackendHandlerFactory#newInstance} 构造。调用方可通过 {@link ProxyBackendHandler} 的契约使用该实现。
 * XA recovery proxy backend handler.
 */
@RequiredArgsConstructor
public final class XARecoveryProxyBackendHandler implements ProxyBackendHandler {
    
    private final DatabaseProxyConnector databaseProxyConnector;
    
    /**
     * 取 {@code databaseProxyConnector.next} 的返回值作为本次调用结果.
     *
     * @see ProxyBackendHandler#next
     */
    @Override
    public boolean next() throws SQLException {
        return databaseProxyConnector.next();
    }
    
    /**
     * 取 {@code databaseProxyConnector.getRowData} 的返回值作为本次调用结果.
     *
     * @see ProxyBackendHandler#getRowData
     */
    @Override
    public QueryResponseRow getRowData() throws SQLException {
        return databaseProxyConnector.getRowData();
    }
    
    /**
     * 取 {@code databaseProxyConnector.execute} 的返回值作为本次调用结果.
     *
     * @see ProxyBackendHandler#execute
     */
    @Override
    public ResponseHeader execute() throws SQLException {
        return databaseProxyConnector.execute();
    }
}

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

package org.apache.shardingsphere.proxy.backend.handler.tcl.local.type;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler;
import org.apache.shardingsphere.proxy.backend.response.header.ResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.update.UpdateResponseHeader;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionAccessType;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SetTransactionStatement;
import org.apache.shardingsphere.transaction.exception.SwitchTypeInTransactionException;

/**
 * 由 {@link org.apache.shardingsphere.proxy.backend.handler.tcl.local.LocalTCLProxyBackendHandlerFactory#newInstance} 构造。调用方可通过 {@link ProxyBackendHandler} 的契约使用该实现。
 * Set transaction proxy backend handler.
 */
@RequiredArgsConstructor
public final class SetTransactionProxyBackendHandler implements ProxyBackendHandler {
    
    private final SetTransactionStatement sqlStatement;
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    /**
     * 在处理过程中构造 {@link UpdateResponseHeader}.
     *
     * @see ProxyBackendHandler#execute
     */
    @Override
    public ResponseHeader execute() {
        ShardingSpherePreconditions.checkState(sqlStatement.containsScope() || !connectionSession.getTransactionStatus().isInTransaction(), SwitchTypeInTransactionException::new);
        setReadOnly();
        setTransactionIsolationLevel();
        return new UpdateResponseHeader(sqlStatement);
    }
    
    private void setReadOnly() {
        if (sqlStatement.isDesiredAccessMode(TransactionAccessType.READ_ONLY)) {
            connectionSession.setReadOnly(true);
        } else if (sqlStatement.isDesiredAccessMode(TransactionAccessType.READ_WRITE)) {
            connectionSession.setReadOnly(false);
        }
    }
    
    /**
     * 满足 {@code !sqlStatement.getIsolationLevel().isPresent()}时提前结束本次处理.
     */
    private void setTransactionIsolationLevel() {
        if (!sqlStatement.getIsolationLevel().isPresent()) {
            return;
        }
        connectionSession.setIsolationLevel(sqlStatement.getIsolationLevel().get());
    }
}

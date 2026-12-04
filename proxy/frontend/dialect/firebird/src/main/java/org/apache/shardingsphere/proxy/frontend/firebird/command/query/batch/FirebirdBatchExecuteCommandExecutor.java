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

package org.apache.shardingsphere.proxy.frontend.firebird.command.query.batch;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidBatchHandleException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidTransactionHandleException;
import org.apache.shardingsphere.database.protocol.firebird.err.FirebirdStatusVector;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch.FirebirdBatchExecuteCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch.FirebirdBatchStatement;
import org.apache.shardingsphere.database.protocol.firebird.packet.generic.FirebirdBatchCompletionStateResponse;
import org.apache.shardingsphere.database.protocol.packet.DatabasePacket;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.frontend.command.executor.CommandExecutor;
import org.apache.shardingsphere.proxy.frontend.firebird.command.query.FirebirdServerPreparedStatement;
import org.apache.shardingsphere.proxy.frontend.firebird.command.query.transaction.FirebirdTransactionIdGenerator;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

/**
 * 由 {@link org.apache.shardingsphere.proxy.frontend.firebird.command.FirebirdCommandExecutorFactory#newInstance} 构造.调用方可通过 {@link CommandExecutor} 的契约使用该实现.
 */
@RequiredArgsConstructor
public final class FirebirdBatchExecuteCommandExecutor implements CommandExecutor {
    
    private final FirebirdBatchExecuteCommandPacket packet;
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    /**
     * 本方法包含 {@link InvalidBatchHandleException}、{@link FirebirdBatchCompletionStateResponse}、{@link FirebirdBatchedStatementsExecutor} 的构造逻辑.
     *
     * @see CommandExecutor#execute
     */
    @Override
    public Collection<DatabasePacket> execute() throws SQLException {
        FirebirdBatchStatementManager batchStatementManager = FirebirdBatchStatementManager.getInstance();
        FirebirdBatchStatement batchStatement = batchStatementManager.getBatchStatement(connectionSession.getConnectionId(), packet.getStatementHandle());
        ShardingSpherePreconditions.checkNotNull(batchStatement, () -> new InvalidBatchHandleException(packet.getStatementHandle()));
        validateTransactionHandle();
        if (batchStatement.getParameterValues().isEmpty()) {
            batchStatementManager.resetBatchStatement(batchStatement);
            return Collections.singleton(new FirebirdBatchCompletionStateResponse().setHandle(packet.getStatementHandle()).setRecordsCount(0).setUpdateCounts(new int[0]));
        }
        FirebirdServerPreparedStatement preparedStatement = connectionSession.getServerPreparedStatementRegistry().getPreparedStatement(batchStatement.getStatementHandle());
        FirebirdBatchedStatementsExecutor executor = new FirebirdBatchedStatementsExecutor(connectionSession, preparedStatement, batchStatement.getParameterValues(), batchStatement.isMultiError());
        FirebirdBatchCompletion completion = executor.executeBatch();
        batchStatementManager.resetBatchStatement(batchStatement);
        return Collections.singleton(createResponse(completion, batchStatement.isRecordCounts()));
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     */
    private void validateTransactionHandle() {
        ShardingSpherePreconditions.checkState(FirebirdTransactionIdGenerator.getInstance().isTransactionActive(connectionSession.getConnectionId(), packet.getTransactionHandle()),
                () -> new InvalidTransactionHandleException(packet.getTransactionHandle()));
    }
    
    /**
     * 创建响应.构造过程使用 {@link FirebirdBatchCompletionStateResponse}.
     *
     * @param completion completion
     * @param recordCounts record counts
     * @return 结果
     */
    private FirebirdBatchCompletionStateResponse createResponse(final FirebirdBatchCompletion completion, final boolean recordCounts) {
        FirebirdBatchCompletionStateResponse result = new FirebirdBatchCompletionStateResponse()
                .setHandle(packet.getStatementHandle())
                .setRecordsCount(completion.getRecordsCount())
                .setUpdateCounts(recordCounts ? completion.getUpdateCounts() : new int[0]);
        for (FirebirdBatchCompletion.Failure each : completion.getFailures()) {
            result.addDetailedError(each.getMessageIndex(), new FirebirdStatusVector(each.getCause()));
        }
        return result;
    }
}

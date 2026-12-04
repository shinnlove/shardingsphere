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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch;

import com.google.common.base.Suppliers;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 数据库线协议中的{@code FirebirdBatchRegistry}，保存{@code batchRegistry}。
 * Batch registry for Firebird.
 */
@NoArgsConstructor(access = AccessLevel.NONE)
public final class FirebirdBatchRegistry {
    
    private static final FirebirdBatchRegistry INSTANCE = new FirebirdBatchRegistry();
    
    private final Map<Integer, ConnectionBatches> batchRegistry = new ConcurrentHashMap<>();
    
    /**
     * 返回当前保存的 {@code INSTANCE}。
     * Get batch registry instance.
     *
     * @return batch registry instance
     */
    public static FirebirdBatchRegistry getInstance() {
        return INSTANCE;
    }
    
    /**
     * 将调用交给 {@code batchRegistry.put}。
     * Register connection.
     *
     * @param connectionId 连接标识 (connection ID)
     */
    public void registerConnection(final int connectionId) {
        batchRegistry.put(connectionId, new ConnectionBatches());
    }
    
    /**
     * 注册批量语句。
     * Register batch metadata.
     *
     * @param connectionId 连接标识 (connection ID)
     * @param statementId 语句标识 (statement ID)
     * @param batchStatement 批量语句 (batch statement)
     * @throws IllegalStateException if connection is not registered
     */
    public void registerBatchStatement(final int connectionId, final int statementId, final FirebirdBatchStatement batchStatement) {
        ConnectionBatches batches = batchRegistry.get(connectionId);
        ShardingSpherePreconditions.checkNotNull(batches, () -> new IllegalStateException("Connection [" + connectionId + "] is not registered."));
        batches.statements.put(statementId, batchStatement);
        batches.rejectedFormats.remove(statementId);
    }
    
    /**
     * 取得批量语句。
     * Get batch metadata.
     *
     * @param connectionId 连接标识 (connection ID)
     * @param statementId 语句标识 (statement ID)
     * @return batch statement or null if not found
     */
    public FirebirdBatchStatement getBatchStatement(final int connectionId, final int statementId) {
        ConnectionBatches batches = batchRegistry.get(connectionId);
        return null == batches ? null : batches.statements.get(statementId);
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalStateException} 说明失败原因。
     * Register framing metadata for a rejected batch without making it executable.
     *
     * <p>The connection and prepared statement must already exist. The BLR is copied before its receive buffer is released.</p>
     *
     * @param connectionId 连接标识 (registered connection ID)
     * @param statementId 语句标识 (prepared statement ID)
     * @param batchBlr batch BLR buffer
     * @throws IllegalStateException if connection is not registered
     */
    public void registerRejectedBatchFormat(final int connectionId, final int statementId, final ByteBuf batchBlr) {
        ConnectionBatches batches = batchRegistry.get(connectionId);
        ShardingSpherePreconditions.checkNotNull(batches, () -> new IllegalStateException("Connection [" + connectionId + "] is not registered."));
        byte[] snapshot = ByteBufUtil.getBytes(batchBlr);
        batches.rejectedFormats.put(statementId, Suppliers.memoize(() -> parseBatchFormat(snapshot)));
    }
    
    /**
     * 解析批量格式.
     *
     * @param batchBlr 字节数组
     * @return 结果集合，元素类型为 {@code FirebirdBatchColumnDescriptor}
     */
    private List<FirebirdBatchColumnDescriptor> parseBatchFormat(final byte[] batchBlr) {
        ByteBuf buffer = Unpooled.wrappedBuffer(batchBlr);
        try {
            return FirebirdParseBatchBlr.parseForFraming(buffer, batchBlr.length).getFields();
        } finally {
            buffer.release();
        }
    }
    
    /**
     * {@code batches}为空时返回 {@code null}。
     * Get the message format for framing, preferring an executable batch over a rejected batch.
     *
     * @param connectionId 连接标识 (connection ID)
     * @param statementId 语句标识 (statement ID)
     * @return message format, or {@code null} if no format is available
     */
    @HighFrequencyInvocation
    public List<FirebirdBatchColumnDescriptor> getMessageFormat(final int connectionId, final int statementId) {
        ConnectionBatches batches = batchRegistry.get(connectionId);
        if (null == batches) {
            return null;
        }
        FirebirdBatchStatement batchStatement = batches.statements.get(statementId);
        if (null != batchStatement) {
            return batchStatement.getColumnDescriptors();
        }
        Supplier<List<FirebirdBatchColumnDescriptor>> format = batches.rejectedFormats.get(statementId);
        return null == format ? null : format.get();
    }
    
    /**
     * Unregister batch metadata.
     *
     * @param connectionId connection ID
     * @param statementId statement ID
     */
    public void unregisterBatchStatement(final int connectionId, final int statementId) {
        ConnectionBatches batches = batchRegistry.get(connectionId);
        if (null != batches) {
            batches.statements.remove(statementId);
            batches.rejectedFormats.remove(statementId);
        }
    }
    
    /**
     * 将调用交给 {@code batchRegistry.remove}。
     * Unregister connection.
     *
     * @param connectionId 连接标识 (connection ID)
     */
    public void unregisterConnection(final int connectionId) {
        batchRegistry.remove(connectionId);
    }
    
    /**
     * 数据库线协议中的{@code ConnectionBatches}，保存{@code statements}、{@code rejectedFormats}.
     */
    private static final class ConnectionBatches {
        
        private final Map<Integer, FirebirdBatchStatement> statements = new ConcurrentHashMap<>();
        
        private final Map<Integer, Supplier<List<FirebirdBatchColumnDescriptor>>> rejectedFormats = new ConcurrentHashMap<>();
    }
}

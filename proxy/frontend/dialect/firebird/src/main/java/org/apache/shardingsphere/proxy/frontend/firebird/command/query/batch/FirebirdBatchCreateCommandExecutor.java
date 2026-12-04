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

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.exception.core.exception.protocol.DatabaseProtocolException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.BatchAlreadyOpenedException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.BatchParametersRequiredException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidBatchMessageFormatException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidBatchParameterVersionException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidBatchStatementTypeException;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidStatementHandleException;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch.FirebirdBatchCreateCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch.FirebirdBatchRegistry;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.batch.FirebirdParseBatchBlr;
import org.apache.shardingsphere.database.protocol.firebird.packet.generic.FirebirdGenericResponsePacket;
import org.apache.shardingsphere.database.protocol.packet.DatabasePacket;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.frontend.command.executor.CommandExecutor;
import org.apache.shardingsphere.proxy.frontend.firebird.command.query.FirebirdServerPreparedStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;

import java.util.Collection;
import java.util.Collections;

/**
 * 由 {@link org.apache.shardingsphere.proxy.frontend.firebird.command.FirebirdCommandExecutorFactory#newInstance} 构造。调用方可通过 {@link CommandExecutor} 的契约使用该实现。
 * Create Batch command executor for Firebird.
 */
@RequiredArgsConstructor
public final class FirebirdBatchCreateCommandExecutor implements CommandExecutor {
    
    private static final long DEFAULT_BUFFER_SIZE = 16L * 1024 * 1024;
    
    private static final long MAX_BUFFER_SIZE = 256L * 1024 * 1024;
    
    private static final int BATCH_VERSION_1 = 1;
    
    private static final int TAG_MULTIERROR = 1;
    
    private static final int TAG_RECORD_COUNTS = 2;
    
    private static final int TAG_BUFFER_BYTES_SIZE = 3;
    
    private static final int TAG_BLOB_POLICY = 4;
    
    private static final int WIDE_CLUMPLET_LENGTH_SIZE = 4;
    
    private static final int INTEGER_VALUE_LENGTH = 4;
    
    private final FirebirdBatchCreateCommandPacket packet;
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    /**
     * 处理 {@code execute} 时使用 {@link FirebirdGenericResponsePacket}.
     *
     * @see CommandExecutor#execute
     */
    @Override
    public Collection<DatabasePacket> execute() {
        int statementId = packet.getStatementHandle();
        FirebirdServerPreparedStatement preparedStatement = connectionSession.getServerPreparedStatementRegistry().getPreparedStatement(statementId);
        ShardingSpherePreconditions.checkNotNull(preparedStatement, () -> new InvalidStatementHandleException(statementId));
        int connectionId = connectionSession.getConnectionId();
        ShardingSpherePreconditions.checkState(null == FirebirdBatchStatementManager.getInstance().getBatchStatement(connectionId, statementId), () -> new BatchAlreadyOpenedException(statementId));
        if (preparedStatement.getSqlStatementContext().getSqlStatement() instanceof SelectStatement) {
            ByteBuf batchBlr = packet.getBatchBlr();
            validateMessageLength(FirebirdParseBatchBlr.parseForFraming(batchBlr, batchBlr.readableBytes()).getMessageLength());
            FirebirdBatchRegistry.getInstance().registerRejectedBatchFormat(connectionId, statementId, batchBlr);
            BatchParameters.validateWireParameters(packet.getBatchParametersBuffer());
            throw new InvalidBatchStatementTypeException();
        }
        ByteBuf batchBlr = packet.getBatchBlr();
        FirebirdParseBatchBlr messageFormat = FirebirdParseBatchBlr.parse(batchBlr, batchBlr.readableBytes());
        ShardingSpherePreconditions.checkNotEmpty(messageFormat.getFields(), () -> new BatchParametersRequiredException(statementId));
        validateMessageLength(messageFormat.getMessageLength());
        BatchParameters batchParameters = BatchParameters.parse(packet.getBatchParametersBuffer());
        FirebirdBatchStatementManager.getInstance().registerBatchStatement(
                connectionId, statementId, messageFormat.getFields(), batchParameters.getBufferSize(), batchParameters.isRecordCounts(), batchParameters.isMultiError());
        return Collections.singleton(new FirebirdGenericResponsePacket().setHandle(statementId));
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @param expectedMessageLength expected message length
     */
    private void validateMessageLength(final int expectedMessageLength) {
        ShardingSpherePreconditions.checkState(expectedMessageLength == packet.getBatchMessageLength(),
                () -> new InvalidBatchMessageFormatException(String.format("invalid message length: computed %d from BLR but client sent %d", expectedMessageLength, packet.getBatchMessageLength())));
    }
    
    /**
     * Proxy 前端协议中的{@code BatchParameters}，保存{@code version}、{@code bufferSize}、{@code recordCounts}.
     */
    @RequiredArgsConstructor
    @Getter
    static final class BatchParameters {
        
        private final int version;
        
        private final long bufferSize;
        
        private final boolean recordCounts;
        
        private final boolean multiError;
        
        /**
         * 可在本方法内定位到 {@link DatabaseProtocolException} 的构造表达式.
         *
         * @param batchParametersBuffer 批量参数列表缓冲区
         * @return {@code BatchParameters} 类型的结果
         * @throws DatabaseProtocolException 命中方法体中的异常分支
         */
        static BatchParameters parse(final ByteBuf batchParametersBuffer) {
            int version = validateVersion(batchParametersBuffer);
            if (!batchParametersBuffer.isReadable()) {
                return new BatchParameters(version, DEFAULT_BUFFER_SIZE, false, false);
            }
            ByteBuf reader = batchParametersBuffer.duplicate();
            reader.skipBytes(1);
            long bufferSize = DEFAULT_BUFFER_SIZE;
            boolean recordCounts = false;
            boolean multiError = false;
            while (reader.isReadable()) {
                ensureClumpletHeaderReadable(reader);
                int tag = reader.readUnsignedByte();
                int valueLength = reader.readIntLE();
                ensureClumpletValueReadable(reader, tag, valueLength);
                if (TAG_MULTIERROR == tag) {
                    multiError = 0 != readIntegerValue(reader, tag, valueLength);
                } else if (TAG_RECORD_COUNTS == tag) {
                    recordCounts = 0 != readIntegerValue(reader, tag, valueLength);
                } else if (TAG_BUFFER_BYTES_SIZE == tag) {
                    bufferSize = getBufferSize(readIntegerValue(reader, tag, valueLength));
                } else if (TAG_BLOB_POLICY == tag) {
                    // TODO Support BLOB policy after implementing the Firebird batch BLOB subprotocol.
                    throw new DatabaseProtocolException("BLOB policy is not supported in Firebird batch operations");
                } else {
                    reader.skipBytes(valueLength);
                }
            }
            return new BatchParameters(version, bufferSize, recordCounts, multiError);
        }
        
        /**
         * 校验版本.
         *
         * @param batchParamsBuffer batch params buffer
         * @return 结果
         */
        private static int validateVersion(final ByteBuf batchParamsBuffer) {
            int result = batchParamsBuffer.isReadable() ? batchParamsBuffer.getUnsignedByte(batchParamsBuffer.readerIndex()) : BATCH_VERSION_1;
            ShardingSpherePreconditions.checkState(BATCH_VERSION_1 == result, () -> new InvalidBatchParameterVersionException(result, BATCH_VERSION_1));
            return result;
        }
        
        /**
         * 取得缓冲区大小.
         *
         * @param requestedBufferSize requested buffer size
         * @return 缓冲区大小
         */
        private static long getBufferSize(final int requestedBufferSize) {
            long result = Integer.toUnsignedLong(requestedBufferSize);
            return 0L == result ? MAX_BUFFER_SIZE : Math.min(result, MAX_BUFFER_SIZE);
        }
        
        /**
         * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
         *
         * @param reader reader
         */
        private static void ensureClumpletHeaderReadable(final ByteBuf reader) {
            ShardingSpherePreconditions.checkState(reader.readableBytes() >= 1 + WIDE_CLUMPLET_LENGTH_SIZE, () -> new DatabaseProtocolException("Invalid batch parameters buffer"));
        }
        
        /**
         * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
         *
         * @param reader reader
         * @param tag tag
         * @param valueLength 值长度
         */
        private static void ensureClumpletValueReadable(final ByteBuf reader, final int tag, final int valueLength) {
            ShardingSpherePreconditions.checkState(valueLength >= 0 && valueLength <= reader.readableBytes(), () -> new DatabaseProtocolException("Invalid batch parameter length for tag %d: %d", tag,
                    valueLength));
        }
        
        /**
         * 读取整数值.
         *
         * @param reader reader
         * @param tag tag
         * @param valueLength 值长度
         * @return {@code int} 类型的结果
         */
        private static int readIntegerValue(final ByteBuf reader, final int tag, final int valueLength) {
            ShardingSpherePreconditions.checkState(INTEGER_VALUE_LENGTH == valueLength, () -> new DatabaseProtocolException("Invalid batch parameter integer length for tag %d: %d", tag, valueLength));
            return reader.readIntLE();
        }
        
        private static void validateWireParameters(final ByteBuf batchParamsBuffer) {
            validateVersion(batchParamsBuffer);
            validateWireParameter(batchParamsBuffer, TAG_RECORD_COUNTS);
            validateWireParameter(batchParamsBuffer, TAG_BLOB_POLICY);
        }
        
        /**
         * 满足 {@code !batchParamsBuffer.isReadable()}时提前结束本次处理.
         *
         * @param batchParamsBuffer batch params buffer
         * @param expectedTag expected tag
         */
        private static void validateWireParameter(final ByteBuf batchParamsBuffer, final int expectedTag) {
            if (!batchParamsBuffer.isReadable()) {
                return;
            }
            ByteBuf reader = batchParamsBuffer.duplicate();
            reader.skipBytes(1);
            while (reader.isReadable()) {
                ensureClumpletHeaderReadable(reader);
                int tag = reader.readUnsignedByte();
                int valueLength = reader.readIntLE();
                ensureClumpletValueReadable(reader, tag, valueLength);
                if (expectedTag == tag) {
                    ShardingSpherePreconditions.checkState(valueLength <= INTEGER_VALUE_LENGTH, () -> new DatabaseProtocolException("Invalid batch parameter integer length for tag %d: %d", tag,
                            valueLength));
                    return;
                }
                reader.skipBytes(valueLength);
            }
        }
    }
}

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

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import org.apache.shardingsphere.database.exception.firebird.exception.protocol.InvalidBatchHandleException;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.FirebirdBinaryColumnType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.execute.protocol.FirebirdBinaryProtocolValueFactory;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * 表示 {@code FirebirdBatchMessageCommand} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird batch message command packet.
 */
@Getter
public final class FirebirdBatchMessageCommandPacket extends FirebirdCommandPacket {
    
    private static final int FIXED_BATCH_MSG_HEADER_LENGTH = 12;
    
    private final int statementHandle;
    
    private final long messageCount;
    
    private final ByteBuf data;
    
    private final int dataLength;
    
    private final Charset charset;
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code statementHandle}.
     *
     * @param payload 协议负载
     */
    public FirebirdBatchMessageCommandPacket(final FirebirdPacketPayload payload) {
        payload.skipReserved(4);
        statementHandle = payload.readInt4();
        messageCount = payload.readInt4Unsigned();
        charset = payload.getCharset();
        data = payload.getByteBuf().readSlice(payload.getByteBuf().readableBytes());
        dataLength = data.readableBytes();
    }
    
    /**
     * 取得长度。
     * Get length of batch message packet by parsing every message.
     *
     * @param payload 协议负载 (Firebird packet payload)
     * @param connectionId 连接标识 (connection ID)
     * @return length of packet
     */
    public static int getLength(final FirebirdPacketPayload payload, final int connectionId) {
        if (payload.getByteBuf().readableBytes() < FIXED_BATCH_MSG_HEADER_LENGTH) {
            return -1;
        }
        int startReaderIndex = payload.getByteBuf().readerIndex();
        payload.skipReserved(4);
        int statementHandle = payload.readInt4();
        List<FirebirdBatchColumnDescriptor> messageFormat = FirebirdBatchRegistry.getInstance().getMessageFormat(connectionId, statementHandle);
        ShardingSpherePreconditions.checkNotNull(messageFormat, () -> new InvalidBatchHandleException(statementHandle));
        return parseBatchMessages(payload, startReaderIndex, payload.readInt4Unsigned(), messageFormat);
    }
    
    /**
     * 取得长度。
     * Get length of batch message packet by parsing every message with the supplied BLR column descriptors.
     *
     * @param payload 协议负载 (Firebird packet payload)
     * @param columnDescriptors BLR column descriptors
     * @return length of packet, or {@code -1} when the packet is incomplete
     */
    public static int getLength(final FirebirdPacketPayload payload, final List<FirebirdBatchColumnDescriptor> columnDescriptors) {
        if (payload.getByteBuf().readableBytes() < FIXED_BATCH_MSG_HEADER_LENGTH) {
            return -1;
        }
        int startReaderIndex = payload.getByteBuf().readerIndex();
        payload.skipReserved(8);
        return parseBatchMessages(payload, startReaderIndex, payload.readInt4Unsigned(), columnDescriptors);
    }
    
    /**
     * 解析批量消息集合.
     *
     * @param payload 协议负载
     * @param startReaderIndex start reader index
     * @param messageCount 消息数量
     * @param columnDescriptors column descriptors
     * @return {@code int} 类型的结果
     */
    private static int parseBatchMessages(final FirebirdPacketPayload payload, final int startReaderIndex, final long messageCount, final List<FirebirdBatchColumnDescriptor> columnDescriptors) {
        for (long each = 0; each < messageCount; each++) {
            int messageStartIndex = payload.getByteBuf().readerIndex();
            try {
                parseSingleMessage(payload, columnDescriptors);
                // CHECKSTYLE:OFF
            } catch (final IndexOutOfBoundsException ex) {
                // CHECKSTYLE:ON
                payload.getByteBuf().readerIndex(messageStartIndex);
                return -1;
            }
        }
        return payload.getByteBuf().readerIndex() - startReaderIndex;
    }
    
    /**
     * 读取参数值集合。
     * Read batch parameter values from packet data.
     *
     * @param columnDescriptors column descriptors
     * @return batch parameter values
     */
    public List<List<Object>> readParameterValues(final List<FirebirdBatchColumnDescriptor> columnDescriptors) {
        FirebirdPacketPayload payload = new FirebirdPacketPayload(data.duplicate(), charset);
        List<List<Object>> result = new ArrayList<>((int) Math.min(messageCount, Integer.MAX_VALUE));
        for (long each = 0; each < messageCount; each++) {
            result.add(parseSingleMessage(payload, columnDescriptors));
        }
        return result;
    }
    
    /**
     * 由 {@link #parseBatchMessages} 和 {@link #readParameterValues} 复用该处理步骤.
     *
     * @param payload 协议负载
     * @param columnDescriptors column descriptors
     * @return 结果
     */
    private static List<Object> parseSingleMessage(final FirebirdPacketPayload payload, final List<FirebirdBatchColumnDescriptor> columnDescriptors) {
        int messageStartIndex = payload.getByteBuf().readerIndex();
        List<Integer> nullBits = readNullBits(payload, columnDescriptors.size());
        List<Object> result = new ArrayList<>(columnDescriptors.size());
        for (int i = 0; i < columnDescriptors.size(); i++) {
            if (0 != ((nullBits.get(i / 8) >> i % 8) & 1)) {
                result.add(null);
                continue;
            }
            result.add(readValue(payload, columnDescriptors.get(i)));
        }
        payload.skipPadding(payload.getByteBuf().readerIndex() - messageStartIndex);
        return result;
    }
    
    /**
     * 上层入口见 {@link #parseSingleMessage}.
     *
     * @param payload 协议负载
     * @param columnCount 列数量
     * @return 结果
     */
    private static List<Integer> readNullBits(final FirebirdPacketPayload payload, final int columnCount) {
        int nullBitsLength = (columnCount + 7) / 8;
        List<Integer> result = new ArrayList<>(nullBitsLength);
        for (int i = 0; i < nullBitsLength; i++) {
            result.add(payload.readInt1Unsigned());
        }
        payload.skipPadding(nullBitsLength);
        return result;
    }
    
    /**
     * 读取值.
     *
     * @param payload 协议负载
     * @param descriptor 描述符
     * @return {@code Object} 类型的结果
     */
    private static Object readValue(final FirebirdPacketPayload payload, final FirebirdBatchColumnDescriptor descriptor) {
        if (FirebirdBinaryColumnType.TEXT == descriptor.getType() || FirebirdBinaryColumnType.LEGACY_TEXT == descriptor.getType()) {
            String result = payload.readBytes(descriptor.getLength()).toString(payload.getCharset());
            payload.skipPadding(descriptor.getLength());
            return result;
        }
        return FirebirdBinaryProtocolValueFactory.getBinaryProtocolValue(descriptor.getType()).read(payload);
    }
    
    /**
     * 此包的写方法为空，调用时不向协议负载追加字段.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
    }
}

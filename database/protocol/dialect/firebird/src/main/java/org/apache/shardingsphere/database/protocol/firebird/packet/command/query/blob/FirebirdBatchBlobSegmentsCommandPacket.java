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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.blob;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import org.apache.shardingsphere.database.exception.core.exception.protocol.DatabaseProtocolException;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 表示 {@code FirebirdBatchBlobSegmentsCommand} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird batch segments with blob command packet.
 *
 * <p>Similar to Put segment, but allows to send multiple segments.</p>
 */
@Getter
public final class FirebirdBatchBlobSegmentsCommandPacket extends FirebirdCommandPacket {
    
    private final int blobHandle;
    
    private final int segmentLength;
    
    private final Collection<byte[]> segments;
    
    /**
     * 由 {@code payload.readBlobHandle()} 初始化 {@code blobHandle}.
     *
     * @param payload 协议负载
     */
    public FirebirdBatchBlobSegmentsCommandPacket(final FirebirdPacketPayload payload) {
        payload.skipReserved(4);
        blobHandle = payload.readBlobHandle();
        segmentLength = payload.readInt4();
        segments = readSegments(payload.readBuffer());
    }
    
    /**
     * 读取片段集合.
     *
     * @param buffer 缓冲区
     * @return 结果
     */
    private Collection<byte[]> readSegments(final ByteBuf buffer) {
        Collection<byte[]> result = new LinkedList<>();
        while (buffer.isReadable()) {
            ShardingSpherePreconditions.checkState(buffer.readableBytes() >= Short.BYTES, () -> new DatabaseProtocolException("Truncated batch BLOB segment length"));
            int segmentLength = buffer.readUnsignedShortLE();
            ShardingSpherePreconditions.checkState(buffer.readableBytes() >= segmentLength, () -> new DatabaseProtocolException("Batch BLOB segment declares %d bytes, but only %d bytes remain",
                    segmentLength, buffer.readableBytes()));
            byte[] segmentData = new byte[segmentLength];
            buffer.readBytes(segmentData);
            result.add(segmentData);
        }
        return result;
    }
    
    /**
     * 此包的写方法为空，调用时不向协议负载追加字段.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
    }
    
    /**
     * 取得长度。
     * Get length of packet.
     *
     * @param payload 协议负载 (Firebird packet payload)
     * @return length of packet
     */
    public static int getLength(final FirebirdPacketPayload payload) {
        return 12 + payload.getBufferLength(12);
    }
}

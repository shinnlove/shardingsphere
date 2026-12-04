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

import io.netty.buffer.ByteBufUtil;
import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

/**
 * 表示 {@code FirebirdPutBlobSegmentCommand} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird put blob segment command packet.
 */
@Getter
public final class FirebirdPutBlobSegmentCommandPacket extends FirebirdCommandPacket {
    
    private final int blobHandle;
    
    private final int segmentLength;
    
    private final byte[] segment;
    
    /**
     * 由 {@code payload.readBlobHandle()} 初始化 {@code blobHandle}.
     *
     * @param payload 协议负载
     */
    public FirebirdPutBlobSegmentCommandPacket(final FirebirdPacketPayload payload) {
        payload.skipReserved(4);
        blobHandle = payload.readBlobHandle();
        segmentLength = payload.readInt4();
        segment = ByteBufUtil.getBytes(payload.readBuffer());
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

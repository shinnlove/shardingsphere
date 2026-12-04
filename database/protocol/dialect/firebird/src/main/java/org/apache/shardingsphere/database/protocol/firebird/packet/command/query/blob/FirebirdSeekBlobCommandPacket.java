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

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

/**
 * 表示 {@code FirebirdSeekBlobCommand} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird seek blob command packet.
 */
@Getter
public final class FirebirdSeekBlobCommandPacket extends FirebirdCommandPacket {
    
    private final int blobHandle;
    
    private final int seekMode;
    
    private final int offset;
    
    /**
     * 由 {@code payload.readBlobHandle()} 初始化 {@code blobHandle}.
     *
     * @param payload 协议负载
     */
    public FirebirdSeekBlobCommandPacket(final FirebirdPacketPayload payload) {
        payload.skipReserved(4);
        blobHandle = payload.readBlobHandle();
        seekMode = payload.readInt4();
        offset = payload.readInt4();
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
     * 返回固定值 {@code 16}。
     * Get length of packet.
     *
     * @return length of packet
     */
    public static int getLength() {
        return 16;
    }
}

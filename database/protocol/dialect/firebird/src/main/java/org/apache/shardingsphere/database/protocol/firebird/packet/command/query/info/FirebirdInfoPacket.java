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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.type.common.FirebirdCommonInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * 表示 {@code FirebirdInfo} 协议包。本类型的 {@link #write} 为空实现。
 * Information command packet for Firebird.
 */
@RequiredArgsConstructor
@Getter
public final class FirebirdInfoPacket extends FirebirdCommandPacket {
    
    private final int handle;
    
    private final int incarnation;
    
    private final List<FirebirdInfoPacketType> infoItems = new ArrayList<>();
    
    private final int maxLength;
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code handle}.
     *
     * @param payload 协议负载
     * @param valueOf 值的
     */
    public FirebirdInfoPacket(final FirebirdPacketPayload payload, final IntFunction<FirebirdInfoPacketType> valueOf) {
        payload.skipReserved(4);
        handle = payload.readInt4();
        incarnation = payload.readInt4();
        parseInfo(payload.readBuffer(), valueOf);
        maxLength = payload.readInt4();
    }
    
    /**
     * 解析信息.
     *
     * @param buffer 缓冲区
     * @param valueOf 值的
     */
    private void parseInfo(final ByteBuf buffer, final IntFunction<FirebirdInfoPacketType> valueOf) {
        while (buffer.isReadable()) {
            int code = buffer.readByte();
            FirebirdInfoPacketType type = valueOf.apply(code);
            infoItems.add(null == type ? FirebirdCommonInfoPacketType.valueOf(code) : type);
        }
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
     * @return Length of packet
     */
    public static int getLength(final FirebirdPacketPayload payload) {
        int length = 12;
        length += payload.getBufferLength(length);
        return length + 4;
    }
}

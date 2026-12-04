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

package org.apache.shardingsphere.database.protocol.firebird.packet.handshake;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.constant.buffer.FirebirdParameterBuffer;
import org.apache.shardingsphere.database.protocol.firebird.constant.buffer.type.FirebirdDatabaseParameterBufferType;
import org.apache.shardingsphere.database.protocol.firebird.packet.FirebirdPacket;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

/**
 * 表示 {@code FirebirdAttach} 协议包。本类型的 {@link #write} 为空实现。
 * Attach packet for Firebird.
 */
@Getter
public final class FirebirdAttachPacket extends FirebirdPacket {
    
    private final int id;
    
    private final String database;
    
    private final FirebirdParameterBuffer dpb = FirebirdDatabaseParameterBufferType.createBuffer();
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code id}.
     *
     * @param payload 协议负载
     */
    public FirebirdAttachPacket(final FirebirdPacketPayload payload) {
        id = payload.readInt4();
        database = payload.readString();
        dpb.parseBuffer(payload.readBuffer());
    }
    
    /**
     * 取 {@code dpb.getValue} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getEncoding() {
        return dpb.getValue(FirebirdDatabaseParameterBufferType.LC_CTYPE);
    }
    
    /**
     * 取 {@code dpb.getValue} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getAuthData() {
        return dpb.getValue(FirebirdDatabaseParameterBufferType.SPECIFIC_AUTH_DATA);
    }
    
    /**
     * 取 {@code dpb.getValue} 的返回值作为本次调用结果.
     *
     * @return 用户名
     */
    public String getUsername() {
        return dpb.getValue(FirebirdDatabaseParameterBufferType.USER_NAME);
    }
    
    /**
     * 取 {@code dpb.getValue} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getEncPassword() {
        return dpb.getValue(FirebirdDatabaseParameterBufferType.PASSWORD_ENC);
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
        int length = 8;
        length += payload.getBufferLength(length);
        return length + payload.getBufferLength(length);
    }
}

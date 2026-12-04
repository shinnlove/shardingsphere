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

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.constant.FirebirdArchType;
import org.apache.shardingsphere.database.protocol.firebird.constant.FirebirdAuthenticationMethod;
import org.apache.shardingsphere.database.protocol.firebird.constant.FirebirdUserDataType;
import org.apache.shardingsphere.database.protocol.firebird.constant.protocol.FirebirdProtocol;
import org.apache.shardingsphere.database.protocol.firebird.packet.FirebirdPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacketType;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * 表示 {@code FirebirdConnect} 协议包。本类型的 {@link #write} 为空实现。
 * Connect packet for Firebird.
 */
@Getter
public final class FirebirdConnectPacket extends FirebirdPacket {
    
    private static final int PROTOCOL_LENGTH = 20;
    
    private final FirebirdCommandPacketType opCode;
    
    private final int connectVersion;
    
    private final FirebirdArchType archType;
    
    private final String database;
    
    private final int protocolsCount;
    
    private final Map<FirebirdUserDataType, String> userInfoMap = new EnumMap<>(FirebirdUserDataType.class);
    
    private final List<FirebirdProtocol> userProtocols = new ArrayList<>();
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code connectVersion}.
     *
     * @param payload 协议负载
     */
    public FirebirdConnectPacket(final FirebirdPacketPayload payload) {
        opCode = FirebirdCommandPacketType.CONNECT;
        payload.skipReserved(4);
        connectVersion = payload.readInt4();
        archType = FirebirdArchType.valueOf(payload.readInt4());
        database = payload.readString();
        protocolsCount = payload.readInt4();
        parseUserInfo(payload.readBuffer());
        parseProtocols(payload.getByteBuf());
    }
    
    /**
     * 解析用户信息.
     *
     * @param userInfo 用户信息
     */
    private void parseUserInfo(final ByteBuf userInfo) {
        SortedMap<Integer, String> pendingData = new TreeMap<>();
        while (userInfo.isReadable()) {
            FirebirdUserDataType type = FirebirdUserDataType.valueOf(userInfo.readUnsignedByte());
            int length = userInfo.readUnsignedByte();
            ByteBuf data = userInfo.readSlice(length);
            if (type == FirebirdUserDataType.CNCT_SPECIFIC_DATA) {
                // specific data can be split into chunks and (I think) can be in payload in random order
                int step = data.readUnsignedByte();
                pendingData.put(step, data.toString(StandardCharsets.US_ASCII));
            } else {
                userInfoMap.put(type, data.toString(StandardCharsets.UTF_8));
            }
        }
        if (!pendingData.isEmpty()) {
            userInfoMap.put(FirebirdUserDataType.CNCT_SPECIFIC_DATA, String.join("", pendingData.values()));
        }
    }
    
    private void parseProtocols(final ByteBuf protocolBuf) {
        for (int i = 0; i < protocolsCount; i++) {
            userProtocols.add(new FirebirdProtocol(protocolBuf));
        }
    }
    
    /**
     * 取 {@code userInfoMap.get} 的返回值作为本次调用结果.
     *
     * @return 用户名
     */
    public String getUsername() {
        return userInfoMap.get(FirebirdUserDataType.CNCT_USER);
    }
    
    /**
     * 取 {@code userInfoMap.get} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getHost() {
        return userInfoMap.get(FirebirdUserDataType.CNCT_HOST);
    }
    
    /**
     * 取 {@code userInfoMap.get} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getLogin() {
        return userInfoMap.get(FirebirdUserDataType.CNCT_LOGIN);
    }
    
    /**
     * 取 {@code userInfoMap.get} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getAuthData() {
        return userInfoMap.get(FirebirdUserDataType.CNCT_SPECIFIC_DATA);
    }
    
    /**
     * 取 {@code userInfoMap.get} 的返回值作为本次调用结果.
     *
     * @return {@code String} 类型的结果
     */
    public String getPluginName() {
        return userInfoMap.get(FirebirdUserDataType.CNCT_PLUGIN_NAME);
    }
    
    public FirebirdAuthenticationMethod getPlugin() {
        return FirebirdAuthenticationMethod.valueOf(getPluginName().toUpperCase());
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
        int length = 16;
        length += payload.getBufferLength(length);
        int protocolsCount = payload.getByteBuf().getInt(length);
        length += 4;
        length += payload.getBufferLength(length);
        return length + protocolsCount * PROTOCOL_LENGTH;
    }
}

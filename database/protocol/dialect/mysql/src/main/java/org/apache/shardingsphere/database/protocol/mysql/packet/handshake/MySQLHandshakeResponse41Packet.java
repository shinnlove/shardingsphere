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

package org.apache.shardingsphere.database.protocol.mysql.packet.handshake;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLAuthenticationMethod;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLCapabilityFlag;
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.admin.MySQLComSetOptionPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;

import java.util.HashMap;
import java.util.Map;

/**
 * 表示 {@code MySQLHandshakeResponse41} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Handshake response above MySQL 4.1 packet protocol.
 * 
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_connection_phase_packets_protocol_handshake_response.html">HandshakeResponse41</a>
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class MySQLHandshakeResponse41Packet extends MySQLPacket {
    
    private final int maxPacketSize;
    
    private final int characterSet;
    
    private final String username;
    
    private byte[] authResponse;
    
    private int capabilityFlags;
    
    private String database;
    
    private String authPluginName;
    
    private int multiStatementsOption;
    
    private Map<String, String> connectionAttributes;
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code capabilityFlags}.
     *
     * @param payload 协议负载
     */
    public MySQLHandshakeResponse41Packet(final MySQLPacketPayload payload) {
        capabilityFlags = payload.readInt4();
        multiStatementsOption = readMultiStatementsOption(capabilityFlags);
        maxPacketSize = payload.readInt4();
        characterSet = payload.readInt1();
        payload.skipReserved(23);
        username = payload.readStringNul();
        authResponse = readAuthResponse(payload);
        database = readDatabase(payload);
        authPluginName = readAuthPluginName(payload);
        connectionAttributes = readConnectionAttributes(payload);
    }
    
    private int readMultiStatementsOption(final int capabilityFlags) {
        return 0 == (capabilityFlags & MySQLCapabilityFlag.CLIENT_MULTI_STATEMENTS.getValue()) ? MySQLComSetOptionPacket.MYSQL_OPTION_MULTI_STATEMENTS_OFF
                : MySQLComSetOptionPacket.MYSQL_OPTION_MULTI_STATEMENTS_ON;
    }
    
    private byte[] readAuthResponse(final MySQLPacketPayload payload) {
        if (0 != (capabilityFlags & MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH_LENENC_CLIENT_DATA.getValue())) {
            return payload.readStringLenencByBytes();
        }
        if (0 != (capabilityFlags & MySQLCapabilityFlag.CLIENT_SECURE_CONNECTION.getValue())) {
            int length = payload.readInt1();
            return payload.readStringFixByBytes(length);
        }
        return payload.readStringNulByBytes();
    }
    
    /**
     * 读取数据库.
     *
     * @param payload 协议负载
     * @return {@code String} 类型的结果
     */
    private String readDatabase(final MySQLPacketPayload payload) {
        return 0 == (capabilityFlags & MySQLCapabilityFlag.CLIENT_CONNECT_WITH_DB.getValue()) ? null : payload.readStringNul();
    }
    
    private String readAuthPluginName(final MySQLPacketPayload payload) {
        if (0 == (capabilityFlags & MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH.getValue())) {
            return null;
        }
        String result = payload.readStringNul();
        return result.isEmpty() && isKnownAuthPluginName(payload) ? payload.readStringNul() : result;
    }
    
    /**
     * 上层入口见 {@link #readAuthPluginName}.
     *
     * @param payload 协议负载
     * @return 条件满足时返回 true
     */
    private boolean isKnownAuthPluginName(final MySQLPacketPayload payload) {
        for (MySQLAuthenticationMethod each : MySQLAuthenticationMethod.values()) {
            if (isAuthPluginName(payload, each.getMethodName())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 最终按 {@code 0 == payload.getByteBuf().getByte(readerIndex + authPluginNameBytes.length)} 判断.
     *
     * @param payload 协议负载
     * @param authPluginName auth plugin name
     * @return 条件满足时返回 true
     */
    private boolean isAuthPluginName(final MySQLPacketPayload payload, final String authPluginName) {
        byte[] authPluginNameBytes = authPluginName.getBytes(payload.getCharset());
        if (payload.getByteBuf().readableBytes() <= authPluginNameBytes.length) {
            return false;
        }
        int readerIndex = payload.getByteBuf().readerIndex();
        for (int i = 0; i < authPluginNameBytes.length; i++) {
            if (authPluginNameBytes[i] != payload.getByteBuf().getByte(readerIndex + i)) {
                return false;
            }
        }
        return 0 == payload.getByteBuf().getByte(readerIndex + authPluginNameBytes.length);
    }
    
    /**
     * 读取连接属性集合.
     *
     * @param payload 协议负载
     * @return 结果
     */
    private Map<String, String> readConnectionAttributes(final MySQLPacketPayload payload) {
        if (0 == (capabilityFlags & MySQLCapabilityFlag.CLIENT_CONNECT_ATTRS.getValue()) || !payload.getByteBuf().isReadable()) {
            return new HashMap<>();
        }
        int attributeLength = (int) payload.readIntLenenc();
        if (attributeLength > payload.getByteBuf().readableBytes()) {
            return new HashMap<>();
        }
        Map<String, String> result = new HashMap<>();
        int endIndex = payload.getByteBuf().readerIndex() + attributeLength;
        while (payload.getByteBuf().readerIndex() < endIndex) {
            String key = new String(payload.readStringLenencByBytes(), payload.getCharset());
            String value = new String(payload.readStringLenencByBytes(), payload.getCharset());
            result.put(key, value);
        }
        return result;
    }
    
    /**
     * 设置数据库。
     * Set database.
     *
     * @param database 数据库 (database)
     */
    public void setDatabase(final String database) {
        this.database = database;
        capabilityFlags |= MySQLCapabilityFlag.CLIENT_CONNECT_WITH_DB.getValue();
    }
    
    /**
     * Set authentication plugin name.
     *
     * @param authenticationMethod authentication method of MySQL
     */
    public void setAuthPluginName(final MySQLAuthenticationMethod authenticationMethod) {
        authPluginName = authenticationMethod.getMethodName();
        capabilityFlags |= MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH.getValue();
    }
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final MySQLPacketPayload payload) {
        payload.writeInt4(capabilityFlags);
        payload.writeInt4(maxPacketSize);
        payload.writeInt1(characterSet);
        payload.writeReserved(23);
        payload.writeStringNul(username);
        writeAuthResponse(payload);
        writeDatabase(payload);
        writeAuthPluginName(payload);
    }
    
    private void writeAuthResponse(final MySQLPacketPayload payload) {
        if (0 != (capabilityFlags & MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH_LENENC_CLIENT_DATA.getValue())) {
            payload.writeStringLenenc(new String(authResponse));
        } else if (0 != (capabilityFlags & MySQLCapabilityFlag.CLIENT_SECURE_CONNECTION.getValue())) {
            payload.writeInt1(authResponse.length);
            payload.writeBytes(authResponse);
        } else {
            payload.writeStringNul(new String(authResponse));
        }
    }
    
    /**
     * 写入数据库.
     *
     * @param payload 协议负载
     */
    private void writeDatabase(final MySQLPacketPayload payload) {
        if (0 != (capabilityFlags & MySQLCapabilityFlag.CLIENT_CONNECT_WITH_DB.getValue())) {
            payload.writeStringNul(database);
        }
    }
    
    private void writeAuthPluginName(final MySQLPacketPayload payload) {
        if (0 != (capabilityFlags & MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH.getValue())) {
            payload.writeStringNul(authPluginName);
        }
    }
}

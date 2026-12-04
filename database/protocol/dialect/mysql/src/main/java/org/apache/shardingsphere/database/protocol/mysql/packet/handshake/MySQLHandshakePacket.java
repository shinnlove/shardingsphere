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

import com.google.common.base.Preconditions;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.protocol.constant.DatabaseProtocolServerInfo;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLAuthenticationMethod;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLCapabilityFlag;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLConstants;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLStatusFlag;
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

/**
 * 表示 {@code MySQLHandshake} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Handshake packet protocol for MySQL.
 *
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_connection_phase_packets_protocol_handshake_v10.html">Handshake</a>
 */
@Getter
public final class MySQLHandshakePacket extends MySQLPacket {
    
    private final int protocolVersion = MySQLConstants.PROTOCOL_VERSION;
    
    private final String serverVersion;
    
    private final int connectionId;
    
    private final int capabilityFlagsLower;
    
    private final int characterSet;
    
    private final MySQLStatusFlag statusFlag;
    
    private final MySQLAuthenticationPluginData authPluginData;
    
    private int capabilityFlagsUpper;
    
    private String authPluginName;
    
    /**
     * 由 {@code MySQLCapabilityFlag.calculateHandshakeCapabilityFlagsUpper()} 初始化 {@code capabilityFlagsUpper}.
     *
     * @param connectionId 连接标识
     * @param sslEnabled ssl enabled
     * @param authPluginData auth plugin data
     */
    public MySQLHandshakePacket(final int connectionId, final boolean sslEnabled, final MySQLAuthenticationPluginData authPluginData) {
        serverVersion = DatabaseProtocolServerInfo.getDefaultProtocolVersion(TypedSPILoader.getService(DatabaseType.class, "MySQL"));
        this.connectionId = connectionId;
        capabilityFlagsLower = MySQLCapabilityFlag.calculateHandshakeCapabilityFlagsLower() | (sslEnabled ? MySQLCapabilityFlag.CLIENT_SSL.getValue() : 0);
        characterSet = MySQLConstants.DEFAULT_CHARSET.getId();
        statusFlag = MySQLStatusFlag.SERVER_STATUS_AUTOCOMMIT;
        capabilityFlagsUpper = MySQLCapabilityFlag.calculateHandshakeCapabilityFlagsUpper();
        this.authPluginData = authPluginData;
        authPluginName = MySQLAuthenticationMethod.CACHING_SHA2_PASSWORD.getMethodName();
    }
    
    /**
     * 由 {@code payload.readStringNul()} 初始化 {@code serverVersion}.
     *
     * @param payload 协议负载
     */
    public MySQLHandshakePacket(final MySQLPacketPayload payload) {
        Preconditions.checkArgument(protocolVersion == payload.readInt1());
        serverVersion = payload.readStringNul();
        connectionId = payload.readInt4();
        HandshakePayload handshakePayload = new HandshakePayload(
                payload, payload.readStringNulByBytes(), payload.readInt2(), payload.readInt1(), MySQLStatusFlag.valueOf(payload.readInt2()), payload.readInt2());
        capabilityFlagsLower = handshakePayload.capabilityFlagsLower;
        characterSet = handshakePayload.characterSet;
        statusFlag = handshakePayload.statusFlag;
        capabilityFlagsUpper = handshakePayload.capabilityFlagsUpper;
        authPluginData = handshakePayload.authPluginData;
        authPluginName = handshakePayload.authPluginName;
    }
    
    /**
     * Set authentication plugin name.
     *
     * @param authenticationMethod MySQL authentication method
     */
    public void setAuthPluginName(final MySQLAuthenticationMethod authenticationMethod) {
        authPluginName = authenticationMethod.getMethodName();
        capabilityFlagsUpper |= MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH.getValue() >> 16;
    }
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final MySQLPacketPayload payload) {
        payload.writeInt1(protocolVersion);
        payload.writeStringNul(serverVersion);
        payload.writeInt4(connectionId);
        payload.writeStringNul(new String(authPluginData.getAuthenticationPluginDataPart1()));
        payload.writeInt2(capabilityFlagsLower);
        payload.writeInt1(characterSet);
        payload.writeInt2(statusFlag.getValue());
        payload.writeInt2(capabilityFlagsUpper);
        payload.writeInt1(isClientPluginAuth() ? authPluginData.getAuthenticationPluginData().length + 1 : 0);
        payload.writeReserved(10);
        writeAuthPluginDataPart2(payload);
        writeAuthPluginName(payload);
    }
    
    private void writeAuthPluginDataPart2(final MySQLPacketPayload payload) {
        if (isClientSecureConnection()) {
            payload.writeStringNul(new String(authPluginData.getAuthenticationPluginDataPart2()));
        }
    }
    
    private void writeAuthPluginName(final MySQLPacketPayload payload) {
        if (isClientPluginAuth()) {
            payload.writeStringNul(authPluginName);
        }
    }
    
    /**
     * 取 {@code isClientSecureConnection} 的返回值作为本次调用结果.
     *
     * @return 条件满足时返回 true
     */
    private boolean isClientSecureConnection() {
        return isClientSecureConnection(capabilityFlagsLower);
    }
    
    private static boolean isClientSecureConnection(final int capabilityFlagsLower) {
        return 0 != (capabilityFlagsLower & MySQLCapabilityFlag.CLIENT_SECURE_CONNECTION.getValue() & 0x00000ffff);
    }
    
    /**
     * 取 {@code isClientPluginAuth} 的返回值作为本次调用结果.
     *
     * @return 条件满足时返回 true
     */
    private boolean isClientPluginAuth() {
        return isClientPluginAuth(capabilityFlagsUpper);
    }
    
    /**
     * 判断是否满足 {@code isClientPluginAuth} 的条件，具体匹配项见本方法的分支.
     *
     * @param capabilityFlagsUpper capability flags upper
     * @return 条件满足时返回 true
     */
    private static boolean isClientPluginAuth(final int capabilityFlagsUpper) {
        return 0 != (capabilityFlagsUpper & MySQLCapabilityFlag.CLIENT_PLUGIN_AUTH.getValue() >> 16);
    }
    
    /**
     * 数据库线协议中的{@code HandshakePayload}，保存{@code capabilityFlagsLower}、{@code characterSet}、{@code statusFlag}.
     */
    private static final class HandshakePayload {
        
        private final int capabilityFlagsLower;
        
        private final int characterSet;
        
        private final MySQLStatusFlag statusFlag;
        
        private final int capabilityFlagsUpper;
        
        private final MySQLAuthenticationPluginData authPluginData;
        
        private final String authPluginName;
        
        /**
         * 由 {@code readAuthPluginName(payload, capabilityFlagsUpper)} 初始化 {@code authPluginName}.
         *
         * @param payload 协议负载
         * @param authPluginDataPart1 字节数组
         * @param capabilityFlagsLower capability flags lower
         * @param characterSet 字符集
         * @param statusFlag 状态标志
         * @param capabilityFlagsUpper capability flags upper
         */
        private HandshakePayload(final MySQLPacketPayload payload, final byte[] authPluginDataPart1, final int capabilityFlagsLower, final int characterSet, final MySQLStatusFlag statusFlag,
                                 final int capabilityFlagsUpper) {
            payload.readInt1();
            payload.skipReserved(10);
            this.capabilityFlagsLower = capabilityFlagsLower;
            this.characterSet = characterSet;
            this.statusFlag = statusFlag;
            this.capabilityFlagsUpper = capabilityFlagsUpper;
            authPluginData = new MySQLAuthenticationPluginData(authPluginDataPart1, readAuthPluginDataPart2(payload, capabilityFlagsLower));
            authPluginName = readAuthPluginName(payload, capabilityFlagsUpper);
        }
        
        /**
         * There are some different between implement of handshake initialization packet and document.
         * In source code of 5.7 version, authPluginDataPart2 should be at least 12 bytes,
         * and then follow a nul byte.
         * But in document, authPluginDataPart2 is at least 13 bytes, and not nul byte.
         * From test, the 13th byte is nul byte and should be excluded from authPluginDataPart2.
         *
         * @param payload MySQL packet payload
         * @param capabilityFlagsLower capability flags lower
         * @return auth plugin data part2
         */
        private static byte[] readAuthPluginDataPart2(final MySQLPacketPayload payload, final int capabilityFlagsLower) {
            return isClientSecureConnection(capabilityFlagsLower) ? payload.readStringNulByBytes() : new byte[0];
        }
        
        private static String readAuthPluginName(final MySQLPacketPayload payload, final int capabilityFlagsUpper) {
            return isClientPluginAuth(capabilityFlagsUpper) ? payload.readStringNul() : null;
        }
    }
}

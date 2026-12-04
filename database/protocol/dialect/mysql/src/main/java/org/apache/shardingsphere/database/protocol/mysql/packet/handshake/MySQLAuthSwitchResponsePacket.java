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
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;

/**
 * 表示 {@code MySQLAuthSwitchResponse} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * MySQL authentication switch response packet.
 *
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_connection_phase_packets_protocol_auth_switch_response.html">AuthSwitchResponse</a>
 */
@RequiredArgsConstructor
@Getter
public final class MySQLAuthSwitchResponsePacket extends MySQLPacket {
    
    private final byte[] authPluginResponse;
    
    /**
     * 由 {@code payload.readStringEOFByBytes()} 初始化 {@code authPluginResponse}.
     *
     * @param payload 协议负载
     */
    public MySQLAuthSwitchResponsePacket(final MySQLPacketPayload payload) {
        authPluginResponse = payload.readStringEOFByBytes();
    }
    
    /**
     * 将调用交给 {@code payload.writeBytes}.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final MySQLPacketPayload payload) {
        payload.writeBytes(authPluginResponse);
    }
}

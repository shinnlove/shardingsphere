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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.prepare;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.database.protocol.firebird.packet.FirebirdPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.FirebirdInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.type.common.FirebirdCommonInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.type.sql.FirebirdSQLInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.type.sql.FirebirdSQLInfoReturnValue;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示 {@code FirebirdPrepareStatementReturn} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Firebird prepare statement return data packet.
 */
@Getter
@Setter
public final class FirebirdPrepareStatementReturnPacket extends FirebirdPacket {
    
    private FirebirdSQLInfoReturnValue type;
    
    private final List<FirebirdReturnColumnPacket> describeSelect = new ArrayList<>();
    
    private final List<FirebirdReturnColumnPacket> describeBind = new ArrayList<>();
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
        writeInt(FirebirdSQLInfoPacketType.STMT_TYPE, type.getCode(), payload);
        writeCode(FirebirdSQLInfoPacketType.SELECT, payload);
        writeInt(FirebirdSQLInfoPacketType.DESCRIBE_VARS, describeSelect.size(), payload);
        for (FirebirdReturnColumnPacket column : describeSelect) {
            column.write(payload);
        }
        writeCode(FirebirdSQLInfoPacketType.BIND, payload);
        writeInt(FirebirdSQLInfoPacketType.DESCRIBE_VARS, describeBind.size(), payload);
        for (FirebirdReturnColumnPacket column : describeBind) {
            column.write(payload);
        }
        writeCode(FirebirdCommonInfoPacketType.END, payload);
    }
    
    /**
     * 将调用交给 {@code payload.writeInt1}.
     *
     * @param code 编码
     * @param payload 协议负载
     */
    static void writeCode(final FirebirdInfoPacketType code, final FirebirdPacketPayload payload) {
        payload.writeInt1(code.getCode());
    }
    
    /**
     * 上层入口见 {@link #write}.
     *
     * @param code 编码
     * @param value 值
     * @param payload 协议负载
     */
    static void writeInt(final FirebirdInfoPacketType code, final int value, final FirebirdPacketPayload payload) {
        payload.writeInt1(code.getCode());
        payload.writeInt2LE(4);
        payload.writeInt4LE(value);
    }
    
    /**
     * 写入字符串.
     *
     * @param code 编码
     * @param value 值
     * @param payload 协议负载
     */
    static void writeString(final FirebirdInfoPacketType code, final String value, final FirebirdPacketPayload payload) {
        payload.writeInt1(code.getCode());
        byte[] valueBytes = null == value ? new byte[0] : value.getBytes(payload.getCharset());
        payload.writeInt2LE(valueBytes.length);
        payload.writeBytes(valueBytes);
    }
}

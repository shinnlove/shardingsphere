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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.FirebirdBinaryColumnType;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.util.List;

/**
 * 表示 {@code FirebirdFetchStatement} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird allocate statement packet.
 */
@Getter
public final class FirebirdFetchStatementPacket extends FirebirdCommandPacket {
    
    private final int statementId;
    
    private final List<FirebirdBinaryColumnType> parameterTypes;
    
    private final int message;
    
    private final int fetchSize;
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code statementId}.
     *
     * @param payload 协议负载
     */
    public FirebirdFetchStatementPacket(final FirebirdPacketPayload payload) {
        payload.skipReserved(4);
        statementId = payload.readInt4();
        parameterTypes = FirebirdBlrRowMetadata.parseBLR(payload.readBuffer()).getColumnTypes();
        message = payload.readInt4();
        fetchSize = payload.readInt4();
    }
    
    /**
     * 取得长度。
     * Get length of packet.
     *
     * @param payload 协议负载 (Firebird packet payload)
     * @return Length of packet
     */
    public static int getLength(final FirebirdPacketPayload payload) {
        int length = 8;
        length += payload.getBufferLength(length);
        return length + 8;
    }
    
    /**
     * 此包的写方法为空，调用时不向协议负载追加字段.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
    }
}

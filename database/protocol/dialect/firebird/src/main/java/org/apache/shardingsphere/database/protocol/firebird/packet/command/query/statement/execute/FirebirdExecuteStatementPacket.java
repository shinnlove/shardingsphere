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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.execute;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.constant.protocol.FirebirdProtocolVersion;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacketType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.FirebirdBinaryColumnType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.FirebirdBlrRowMetadata;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.execute.protocol.FirebirdBinaryProtocolValueFactory;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示 {@code FirebirdExecuteStatement} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird execute statement packet.
 */
@Getter
public final class FirebirdExecuteStatementPacket extends FirebirdCommandPacket {
    
    private final FirebirdCommandPacketType type;
    
    private final int statementId;
    
    private final int transactionId;
    
    private final List<FirebirdBinaryColumnType> parameterTypes;
    
    private final int message;
    
    private final List<Object> parameterValues = new ArrayList<>();
    
    private final List<FirebirdBinaryColumnType> returnColumns = new ArrayList<>();
    
    private int outputMessageNumber;
    
    private long statementTimeout;
    
    private long cursorFlags;
    
    private long maxBlobSize;
    
    /**
     * 由 {@code FirebirdCommandPacketType.valueOf(payload.readInt4())} 初始化 {@code type}.
     *
     * @param payload 协议负载
     * @param protocolVersion 协议版本
     */
    public FirebirdExecuteStatementPacket(final FirebirdPacketPayload payload, final FirebirdProtocolVersion protocolVersion) {
        type = FirebirdCommandPacketType.valueOf(payload.readInt4());
        statementId = payload.readInt4();
        transactionId = payload.readInt4();
        parameterTypes = FirebirdBlrRowMetadata.parseBLR(payload.readBuffer()).getColumnTypes();
        message = payload.readInt4();
        int msgCount = payload.readInt4();
        List<Integer> nullBits = new ArrayList<>();
        if (msgCount > 0) {
            int length = (parameterTypes.size() + 7) / 8;
            for (int i = 0; i < length; i++) {
                nullBits.add(payload.readInt1());
            }
            payload.skipPadding(length);
        }
        for (int i = 0; i < parameterTypes.size(); i++) {
            if (0 == ((nullBits.get(i / 8) >> i % 8) & 1)) {
                parameterValues.add(FirebirdBinaryProtocolValueFactory.getBinaryProtocolValue(parameterTypes.get(i)).read(payload));
            } else {
                parameterValues.add(null);
            }
        }
        if (isStoredProcedure()) {
            returnColumns.addAll(FirebirdBlrRowMetadata.parseBLR(payload.readBuffer()).getColumnTypes());
            outputMessageNumber = payload.readInt4();
        }
        if (protocolVersion.getCode() >= FirebirdProtocolVersion.PROTOCOL_VERSION16.getCode()) {
            statementTimeout = payload.readInt4Unsigned();
        }
        if (protocolVersion.getCode() >= FirebirdProtocolVersion.PROTOCOL_VERSION18.getCode()) {
            cursorFlags = payload.readInt4Unsigned();
        }
        if (protocolVersion.getCode() >= FirebirdProtocolVersion.PROTOCOL_VERSION19.getCode()) {
            maxBlobSize = payload.readInt4Unsigned();
        }
    }
    
    /**
     * 最终按 {@code type == FirebirdCommandPacketType.EXECUTE2} 判断。
     * Returns true if, and only if, operation is a stored procedure.
     *
     * @return Whether the operation is a stored procedure
     */
    public boolean isStoredProcedure() {
        return type == FirebirdCommandPacketType.EXECUTE2;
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
     * @param protocolVersion 协议版本 (Firebird protocol version)
     * @return length of packet
     */
    public static int getLength(final FirebirdPacketPayload payload, final FirebirdProtocolVersion protocolVersion) {
        // because parameter type is send without length it is easier to just parse whole packet
        new FirebirdExecuteStatementPacket(payload, protocolVersion);
        int length = payload.getByteBuf().readerIndex();
        payload.getByteBuf().resetReaderIndex();
        return length;
    }
}

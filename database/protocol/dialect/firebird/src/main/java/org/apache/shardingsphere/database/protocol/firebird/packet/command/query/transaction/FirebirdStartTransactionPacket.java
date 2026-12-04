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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.transaction;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.constant.buffer.FirebirdParameterBuffer;
import org.apache.shardingsphere.database.protocol.firebird.constant.buffer.type.FirebirdTransactionParameterBufferType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacket;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionIsolationLevel;

/**
 * 表示 {@code FirebirdStartTransaction} 协议包。本类型的 {@link #write} 为空实现。
 * Firebird start transaction packet.
 */
@Getter
public final class FirebirdStartTransactionPacket extends FirebirdCommandPacket {
    
    private final int handle;
    
    private final FirebirdParameterBuffer tpb = FirebirdTransactionParameterBufferType.createBuffer();
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code handle}.
     *
     * @param payload 协议负载
     */
    public FirebirdStartTransactionPacket(final FirebirdPacketPayload payload) {
        payload.skipReserved(4);
        handle = payload.readInt4();
        tpb.parseBuffer(payload.readBuffer());
    }
    
    /**
     * 最终按 {@code null != tpb.getValue(FirebirdTransactionParameterBufferType.AUTOCOMMIT)} 判断。
     * Is auto commit.
     *
     * @return auto commit or not
     */
    public boolean isAutoCommit() {
        return null != tpb.getValue(FirebirdTransactionParameterBufferType.AUTOCOMMIT);
    }
    
    /**
     * 最终按 {@code null != tpb.getValue(FirebirdTransactionParameterBufferType.READ)} 判断。
     * Is read only.
     *
     * @return read only or not
     */
    public boolean isReadOnly() {
        return null != tpb.getValue(FirebirdTransactionParameterBufferType.READ);
    }
    
    /**
     * Get transaction isolation level based on the transaction parameter buffer.
     *
     * @return transaction isolation level
     */
    public TransactionIsolationLevel getIsolationLevel() {
        if (null != tpb.getValue(FirebirdTransactionParameterBufferType.READ_COMMITTED)) {
            return TransactionIsolationLevel.READ_COMMITTED;
        }
        if (null != tpb.getValue(FirebirdTransactionParameterBufferType.CONCURRENCY)) {
            return TransactionIsolationLevel.REPEATABLE_READ;
        }
        if (null != tpb.getValue(FirebirdTransactionParameterBufferType.CONSISTENCY)) {
            return TransactionIsolationLevel.SERIALIZABLE;
        }
        return TransactionIsolationLevel.REPEATABLE_READ;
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
        return 8 + payload.getBufferLength(8);
    }
}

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

package org.apache.shardingsphere.database.protocol.firebird.packet.generic;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.binary.BinaryCell;
import org.apache.shardingsphere.database.protocol.binary.BinaryRow;
import org.apache.shardingsphere.database.protocol.firebird.packet.FirebirdPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacketType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.execute.protocol.FirebirdBinaryProtocolValueFactory;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;
import org.firebirdsql.gds.ISCConstants;

/**
 * 表示 {@code FirebirdFetchResponse} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * SQL fetch packet for Firebird.
 */
@RequiredArgsConstructor
@Getter
public final class FirebirdFetchResponsePacket extends FirebirdPacket {
    
    private final int status;
    
    private final int count;
    
    private final BinaryRow row;
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
        payload.writeInt4(FirebirdCommandPacketType.FETCH_RESPONSE.getValue());
        payload.writeInt4(status);
        payload.writeInt4(count);
        writeRowData(payload, row);
    }
    
    /**
     * 数据行为空时提前结束本次处理.
     *
     * @param payload 协议负载
     * @param row 数据行
     */
    static void writeRowData(final FirebirdPacketPayload payload, final BinaryRow row) {
        if (null == row) {
            return;
        }
        int nullBitsStartIndex = payload.getByteBuf().writerIndex();
        int nullBits = (row.getCells().size() + 7) / 8;
        payload.getByteBuf().writeZero(nullBits);
        payload.writePadding(nullBits);
        int i = 0;
        for (BinaryCell cell : row.getCells()) {
            if (null != cell.getData()) {
                FirebirdBinaryProtocolValueFactory.getBinaryProtocolValue(cell.getColumnType()).write(payload, cell.getData());
            } else {
                int nullBitsIndex = nullBitsStartIndex + i / 8;
                payload.getByteBuf().setByte(nullBitsIndex, payload.getByteBuf().getByte(nullBitsIndex) | (1 << i % 8));
            }
            i++;
        }
    }
    
    /**
     * 创建 {@link FirebirdFetchResponsePacket} 作为返回值。
     * Get fetch row response packet.
     *
     * @param row 数据行 (binary row)
     * @return fetch response packet
     */
    public static FirebirdFetchResponsePacket getFetchRowPacket(final BinaryRow row) {
        return new FirebirdFetchResponsePacket(ISCConstants.FETCH_OK, 1, row);
    }
    
    /**
     * 创建 {@link FirebirdFetchResponsePacket} 作为返回值。
     * Get fetch no more rows response packet.
     *
     * @return fetch response packet
     */
    public static FirebirdFetchResponsePacket getFetchNoMoreRowsPacket() {
        return new FirebirdFetchResponsePacket(ISCConstants.FETCH_NO_MORE_ROWS, 0, null);
    }
    
    /**
     * 创建 {@link FirebirdFetchResponsePacket} 作为返回值。
     * Get fetch end response packet.
     *
     * @return fetch response packet
     */
    public static FirebirdFetchResponsePacket getFetchEndPacket() {
        return new FirebirdFetchResponsePacket(ISCConstants.FETCH_OK, 0, null);
    }
}

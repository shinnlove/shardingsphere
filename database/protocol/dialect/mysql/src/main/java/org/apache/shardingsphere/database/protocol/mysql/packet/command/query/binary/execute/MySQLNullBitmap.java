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

package org.apache.shardingsphere.database.protocol.mysql.packet.command.query.binary.execute;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;

/**
 * 由 {@link org.apache.shardingsphere.database.protocol.mysql.packet.binlog.row.MySQLBinlogRowsEventPacket#readRow} 构造。
 * Null bitmap for MySQL.
 *
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_binary_resultset.html#sect_protocol_binary_resultset_row_null_bitmap">NULL-Bitmap</a>
 */
public final class MySQLNullBitmap {
    
    private final int offset;
    
    @Getter
    private final int[] nullBitmap;
    
    /**
     * 初始化 {@code nullBitmap}，由 {@code int[calculateLength} 承担该对象内的相应职责.
     *
     * @param columnsNumbers columns numbers
     * @param offset 偏移量
     */
    public MySQLNullBitmap(final int columnsNumbers, final int offset) {
        this.offset = offset;
        nullBitmap = new int[calculateLength(columnsNumbers, offset)];
    }
    
    /**
     * 初始化 {@code nullBitmap}，由 {@code int[calculateLength} 承担该对象内的相应职责.
     *
     * @param columnNumbers column numbers
     * @param payload 协议负载
     */
    public MySQLNullBitmap(final int columnNumbers, final MySQLPacketPayload payload) {
        offset = 0;
        nullBitmap = new int[calculateLength(columnNumbers, 0)];
        fillBitmap(payload);
    }
    
    private void fillBitmap(final MySQLPacketPayload payload) {
        for (int i = 0; i < nullBitmap.length; i++) {
            nullBitmap[i] = payload.readInt1();
        }
    }
    
    private int calculateLength(final int columnsNumbers, final int offset) {
        return (columnsNumbers + offset + 7) / 8;
    }
    
    /**
     * 最终按 {@code (nullBitmap[getBytePosition(index)] & (1 << getBitPosition(index))) != 0} 判断。
     * Judge parameter is null or not null.
     *
     * @param index 下标 (column index)
     * @return parameter is null or not null
     */
    public boolean isNullParameter(final int index) {
        return (nullBitmap[getBytePosition(index)] & (1 << getBitPosition(index))) != 0;
    }
    
    /**
     * Set null bit.
     *
     * @param index column index
     */
    public void setNullBit(final int index) {
        nullBitmap[getBytePosition(index)] |= 1 << getBitPosition(index);
    }
    
    /**
     * 由 {@link #isNullParameter} 和 {@link #setNullBit} 复用该处理步骤.
     *
     * @param index 下标
     * @return {@code int} 类型的结果
     */
    private int getBytePosition(final int index) {
        return (index + offset) / 8;
    }
    
    /**
     * 由 {@link #isNullParameter} 和 {@link #setNullBit} 复用该处理步骤.
     *
     * @param index 下标
     * @return {@code int} 类型的结果
     */
    private int getBitPosition(final int index) {
        return (index + offset) % 8;
    }
}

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

package org.apache.shardingsphere.database.protocol.postgresql.packet.command.query.extended.bind.protocol;

import lombok.SneakyThrows;
import org.apache.shardingsphere.database.protocol.postgresql.payload.PostgreSQLPacketPayload;
import org.postgresql.jdbc.TimestampUtils;
import org.postgresql.util.PSQLException;

import java.sql.Date;

/**
 * 由 {@link PostgreSQLBinaryProtocolValueFactory#setDateBinaryProtocolValue} 构造。调用方可通过 {@link PostgreSQLBinaryProtocolValue} 的契约使用该实现。
 * Binary protocol value for date for PostgreSQL.
 */
public final class PostgreSQLDateBinaryProtocolValue implements PostgreSQLBinaryProtocolValue {
    
    /**
     * 返回固定值 {@code 4}.
     *
     * @see PostgreSQLBinaryProtocolValue#getColumnLength
     */
    @Override
    public int getColumnLength(final PostgreSQLPacketPayload payload, final Object value) {
        return 4;
    }
    
    /**
     * 从协议负载解码当前值.
     *
     * @see PostgreSQLBinaryProtocolValue#read
     */
    @SneakyThrows(PSQLException.class)
    @Override
    public Object read(final PostgreSQLPacketPayload payload, final int parameterValueLength) {
        byte[] binaryDate = new byte[4];
        payload.getByteBuf().readBytes(binaryDate);
        return new TimestampUtils(false, null).toDateBin(null, binaryDate);
    }
    
    /**
     * 将单个值 value 按当前协议数据类型的二进制表示写入 payload.
     *
     * @see PostgreSQLBinaryProtocolValue#write
     */
    @SneakyThrows(PSQLException.class)
    @Override
    public void write(final PostgreSQLPacketPayload payload, final Object value) {
        byte[] binaryDate = new byte[4];
        new TimestampUtils(false, null).toBinDate(null, binaryDate, (Date) value);
        payload.writeBytes(binaryDate);
    }
}

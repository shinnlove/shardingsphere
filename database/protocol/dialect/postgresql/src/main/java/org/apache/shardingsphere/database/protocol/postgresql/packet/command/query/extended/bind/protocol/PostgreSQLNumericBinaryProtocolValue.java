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

import org.apache.shardingsphere.database.protocol.postgresql.payload.PostgreSQLPacketPayload;
import org.postgresql.util.ByteConverter;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/**
 * 由 {@link PostgreSQLBinaryProtocolValueFactory#setNumericBinaryProtocolValue} 构造。调用方可通过 {@link PostgreSQLBinaryProtocolValue} 的契约使用该实现。
 * Binary protocol value for numeric for PostgreSQL.
 */
public final class PostgreSQLNumericBinaryProtocolValue implements PostgreSQLBinaryProtocolValue {
    
    /**
     * 取得列长度.
     *
     * @see PostgreSQLBinaryProtocolValue#getColumnLength
     */
    @Override
    public int getColumnLength(final PostgreSQLPacketPayload payload, final Object value) {
        return value instanceof BigDecimal ? ByteConverter.numeric((BigDecimal) value).length : value.toString().getBytes(StandardCharsets.UTF_8).length;
    }
    
    /**
     * 从协议负载解码当前值.
     *
     * @see PostgreSQLBinaryProtocolValue#read
     */
    @Override
    public Object read(final PostgreSQLPacketPayload payload, final int parameterValueLength) {
        byte[] bytes = new byte[parameterValueLength];
        payload.getByteBuf().readBytes(bytes);
        return ByteConverter.numeric(bytes);
    }
    
    /**
     * 将调用交给 {@code payload.writeBytes}.
     *
     * @see PostgreSQLBinaryProtocolValue#write
     */
    @Override
    public void write(final PostgreSQLPacketPayload payload, final Object value) {
        payload.writeBytes(value instanceof BigDecimal ? ByteConverter.numeric((BigDecimal) value) : value.toString().getBytes(StandardCharsets.UTF_8));
    }
}

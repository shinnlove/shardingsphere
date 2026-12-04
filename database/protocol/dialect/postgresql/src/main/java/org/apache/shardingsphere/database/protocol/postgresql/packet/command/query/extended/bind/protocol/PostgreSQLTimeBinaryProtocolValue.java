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

import org.apache.shardingsphere.database.protocol.postgresql.packet.command.query.extended.bind.protocol.util.PostgreSQLBinaryTimestampUtils;
import org.apache.shardingsphere.database.protocol.postgresql.payload.PostgreSQLPacketPayload;

import java.sql.Timestamp;

/**
 * 由 {@link PostgreSQLBinaryProtocolValueFactory#setTimeBinaryProtocolValue} 构造。调用方可通过 {@link PostgreSQLBinaryProtocolValue} 的契约使用该实现。
 * Binary protocol value for time for PostgreSQL.
 */
public final class PostgreSQLTimeBinaryProtocolValue implements PostgreSQLBinaryProtocolValue {
    
    /**
     * 返回固定值 {@code 8}.
     *
     * @see PostgreSQLBinaryProtocolValue#getColumnLength
     */
    @Override
    public int getColumnLength(final PostgreSQLPacketPayload payload, final Object value) {
        return 8;
    }
    
    /**
     * 取 {@code payload.readInt8} 的返回值作为本次调用结果.
     *
     * @see PostgreSQLBinaryProtocolValue#read
     */
    @Override
    public Object read(final PostgreSQLPacketPayload payload, final int parameterValueLength) {
        return payload.readInt8();
    }
    
    /**
     * 将调用交给 {@code payload.writeInt8}.
     *
     * @see PostgreSQLBinaryProtocolValue#write
     */
    @Override
    public void write(final PostgreSQLPacketPayload payload, final Object value) {
        payload.writeInt8(PostgreSQLBinaryTimestampUtils.toPostgreSQLTime((Timestamp) value));
    }
}

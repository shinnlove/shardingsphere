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

package org.apache.shardingsphere.database.protocol.mysql.packet.command.query.binary.execute.protocol;

import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;

import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * 由 {@link MySQLBinaryProtocolValueFactory#setTimeBinaryProtocolValue} 构造。调用方可通过 {@link MySQLBinaryProtocolValue} 的契约使用该实现。
 * Binary protocol value for time for MySQL.
 */
public final class MySQLTimeBinaryProtocolValue implements MySQLBinaryProtocolValue {
    
    /**
     * 从协议负载解码当前值.
     *
     * @see MySQLBinaryProtocolValue#read
     */
    @Override
    public Object read(final MySQLPacketPayload payload, final boolean unsigned) throws SQLException {
        int length = payload.readInt1();
        switch (length) {
            case 0:
                return new Timestamp(0L);
            case 8:
                return getTimestamp(payload);
            case 12:
                Timestamp result = getTimestamp(payload);
                result.setNanos(payload.readInt4() * 1000);
                return result;
            default:
                throw new SQLFeatureNotSupportedException(String.format("Wrong length `%d` of MYSQL_TYPE_DATE", length));
        }
    }
    
    /**
     * 取得时间戳.
     *
     * @param payload 协议负载
     * @return 时间戳
     */
    private Timestamp getTimestamp(final MySQLPacketPayload payload) {
        payload.readInt1();
        payload.readInt4();
        Timestamp result = Timestamp.valueOf(LocalDateTime.of(0, 1, 1, payload.readInt1(), payload.readInt1(), payload.readInt1()));
        result.setNanos(0);
        return result;
    }
    
    /**
     * 将单个值 value 按当前协议数据类型的二进制表示写入 payload.
     *
     * @see MySQLBinaryProtocolValue#write
     */
    @Override
    @HighFrequencyInvocation
    public void write(final MySQLPacketPayload payload, final Object value) {
        // TODO Support negative and greater-than-or-equal-to-24-hour MySQL TIME durations.
        LocalTime time = value instanceof LocalTime ? (LocalTime) value : LocalDateTime.ofInstant(Instant.ofEpochMilli(((Time) value).getTime()), ZoneId.systemDefault()).toLocalTime();
        int hours = time.getHour();
        int minutes = time.getMinute();
        int seconds = time.getSecond();
        int nanos = time.getNano();
        boolean isTimeAbsent = 0 == hours && 0 == minutes && 0 == seconds;
        boolean isNanosAbsent = 0 == nanos;
        if (isTimeAbsent && isNanosAbsent) {
            payload.writeInt1(0);
            return;
        }
        if (isNanosAbsent) {
            payload.writeInt1(8);
            writeTime(payload, hours, minutes, seconds);
            return;
        }
        payload.writeInt1(12);
        writeTime(payload, hours, minutes, seconds);
        writeNanos(payload, nanos);
    }
    
    /**
     * 写入时间.
     *
     * @param payload 协议负载
     * @param hourOfDay hour of day
     * @param minutes minutes
     * @param seconds seconds
     */
    private void writeTime(final MySQLPacketPayload payload, final int hourOfDay, final int minutes, final int seconds) {
        payload.writeInt1(0);
        payload.writeInt4(0);
        payload.writeInt1(hourOfDay);
        payload.writeInt1(minutes);
        payload.writeInt1(seconds);
    }
    
    /**
     * 将调用交给 {@code payload.writeInt4}.
     *
     * @param payload 协议负载
     * @param nanos nanos
     */
    private void writeNanos(final MySQLPacketPayload payload, final int nanos) {
        payload.writeInt4(nanos / 1000);
    }
}

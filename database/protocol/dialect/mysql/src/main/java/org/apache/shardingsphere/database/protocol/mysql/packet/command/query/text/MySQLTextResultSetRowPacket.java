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

package org.apache.shardingsphere.database.protocol.mysql.packet.command.query.text;

import com.google.common.io.ByteStreams;
import com.google.common.io.CharStreams;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.generic.UnknownSQLException;
import org.apache.shardingsphere.infra.util.datetime.DateTimeFormatterFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;

/**
 * 表示 {@code MySQLTextResultSetRow} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Text result set row packet for MySQL.
 *
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_com_query_response_text_resultset_row.html">Text Resultset Row</a>
 */
@RequiredArgsConstructor
@Getter
public final class MySQLTextResultSetRowPacket extends MySQLPacket {
    
    private static final int NULL = 0xfb;
    
    private final Collection<Object> data;
    
    /**
     * 由 {@code new ArrayList<>(columnCount)} 初始化 {@code data}.
     *
     * @param payload 协议负载
     * @param columnCount 列数量
     */
    public MySQLTextResultSetRowPacket(final MySQLPacketPayload payload, final int columnCount) {
        data = new ArrayList<>(columnCount);
        for (int i = 0; i < columnCount; i++) {
            data.add(payload.readStringLenenc());
        }
    }
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final MySQLPacketPayload payload) {
        for (Object each : data) {
            if (null == each) {
                payload.writeInt1(NULL);
                continue;
            }
            writeDataIntoPayload(payload, each);
        }
    }
    
    private void writeDataIntoPayload(final MySQLPacketPayload payload, final Object data) {
        if (data instanceof byte[]) {
            payload.writeBytesLenenc((byte[]) data);
        } else if (data instanceof Timestamp && 0 == ((Timestamp) data).getNanos()) {
            payload.writeStringLenenc(data.toString().split("\\.")[0]);
        } else if (data instanceof BigDecimal) {
            payload.writeStringLenenc(((BigDecimal) data).toPlainString());
        } else if (data instanceof Boolean) {
            payload.writeBytesLenenc((boolean) data ? new byte[]{1} : new byte[]{0});
        } else if (data instanceof LocalDateTime) {
            payload.writeStringLenenc(formatLocalDateTime((LocalDateTime) data));
        } else if (data instanceof LocalTime) {
            payload.writeStringLenenc(formatLocalTime((LocalTime) data));
        } else if (data instanceof Time) {
            payload.writeStringLenenc(formatTime((Time) data));
        } else if (data instanceof Blob) {
            payload.writeBytesLenenc(readBlob((Blob) data));
        } else if (data instanceof Clob) {
            payload.writeStringLenenc(readClob((Clob) data));
        } else {
            payload.writeStringLenenc(data.toString());
        }
    }
    
    /**
     * 异常分支抛出 {@code UnknownSQLException}.
     *
     * @param value 值
     * @return {@code byte[]} 类型的结果
     * @throws UnknownSQLException 命中方法体中的异常分支
     */
    private byte[] readBlob(final Blob value) {
        try (InputStream inputStream = value.getBinaryStream()) {
            return ByteStreams.toByteArray(inputStream);
        } catch (final IOException | SQLException ex) {
            throw new UnknownSQLException(ex);
        }
    }
    
    /**
     * 异常分支抛出 {@code UnknownSQLException}.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     * @throws UnknownSQLException 命中方法体中的异常分支
     */
    private String readClob(final Clob value) {
        try (Reader reader = value.getCharacterStream()) {
            return CharStreams.toString(reader);
        } catch (final IOException | SQLException ex) {
            throw new UnknownSQLException(ex);
        }
    }
    
    /**
     * 为 {@link #writeDataIntoPayload} 计算所需结果，返回路径使用 {@code result.toString()}.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    @HighFrequencyInvocation
    private String formatLocalDateTime(final LocalDateTime value) {
        int year = value.getYear();
        if (year > 0 && year <= 9999) {
            return formatLocalDateTimeWithAsciiDigits(value);
        }
        int nanos = value.getNano();
        if (0 == nanos) {
            return DateTimeFormatterFactory.getDatetimeFormatter().format(value);
        }
        StringBuilder result = new StringBuilder(DateTimeFormatterFactory.getDatetimeFormatter().format(value)).append('.');
        String microsecondsText = String.format(Locale.ROOT, "%06d", nanos / 1000);
        int endIndex = microsecondsText.length();
        while (endIndex > 0 && '0' == microsecondsText.charAt(endIndex - 1)) {
            endIndex--;
        }
        if (0 == endIndex) {
            return result.substring(0, result.length() - 1);
        }
        result.append(microsecondsText, 0, endIndex);
        return result.toString();
    }
    
    /**
     * 为 {@link #formatLocalDateTime} 计算所需结果，返回路径使用 {@code new String(result, 0, length)}.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private String formatLocalDateTimeWithAsciiDigits(final LocalDateTime value) {
        char[] result = "0000-00-00 00:00:00.000000".toCharArray();
        writeDigits(result, 0, 4, value.getYear());
        writeDigits(result, 5, 2, value.getMonthValue());
        writeDigits(result, 8, 2, value.getDayOfMonth());
        writeDigits(result, 11, 2, value.getHour());
        writeDigits(result, 14, 2, value.getMinute());
        writeDigits(result, 17, 2, value.getSecond());
        int microseconds = value.getNano() / 1000;
        int length = 19;
        if (0 != microseconds) {
            writeDigits(result, 20, 6, microseconds);
            length = result.length;
            while ('0' == result[length - 1]) {
                length--;
            }
        }
        return new String(result, 0, length);
    }
    
    /**
     * 上层入口见 {@link #formatLocalDateTimeWithAsciiDigits}.
     *
     * @param target 目标
     * @param offset 偏移量
     * @param length 长度
     * @param value 值
     */
    private void writeDigits(final char[] target, final int offset, final int length, final int value) {
        int remaining = value;
        for (int i = offset + length - 1; i >= offset; i--) {
            target[i] = (char) ('0' + remaining % 10);
            remaining /= 10;
        }
    }
    
    /**
     * 为 {@link #writeDataIntoPayload} 计算所需结果，返回路径使用 {@code result.toString()}.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private String formatLocalTime(final LocalTime value) {
        int nanos = value.getNano();
        if (0 == nanos) {
            return DateTimeFormatterFactory.getTimeFormatter().format(value);
        }
        StringBuilder result = new StringBuilder(DateTimeFormatterFactory.getTimeFormatter().format(value)).append('.');
        String microsecondsText = String.format("%06d", nanos / 1000);
        int endIndex = microsecondsText.length();
        while (endIndex > 0 && '0' == microsecondsText.charAt(endIndex - 1)) {
            endIndex--;
        }
        if (0 == endIndex) {
            return result.substring(0, result.length() - 1);
        }
        result.append(microsecondsText, 0, endIndex);
        return result.toString();
    }
    
    /**
     * 为 {@link #writeDataIntoPayload} 计算所需结果，返回路径使用 {@code result.append(millisecondsText, 0, endIndex).toString()}.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private String formatTime(final Time value) {
        int milliseconds = (int) Math.floorMod(value.getTime(), 1000L);
        if (0 == milliseconds) {
            return value.toString();
        }
        StringBuilder result = new StringBuilder(value.toString()).append('.');
        String millisecondsText = String.format("%03d", milliseconds);
        int endIndex = millisecondsText.length();
        while (endIndex > 0 && '0' == millisecondsText.charAt(endIndex - 1)) {
            endIndex--;
        }
        return result.append(millisecondsText, 0, endIndex).toString();
    }
}

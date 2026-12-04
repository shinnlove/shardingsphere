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

package org.apache.shardingsphere.database.protocol.mysql.packet.binlog;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;

/**
 * 数据库线协议中的{@code MySQLBinlogEventHeader}，保存时间戳、{@code eventType}、{@code serverId}。
 * MySQL binlog event header.
 *
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_replication_binlog_event.html#sect_protocol_replication_binlog_event_header">Binlog Event header</a>
 */
@RequiredArgsConstructor
@Getter
@ToString
public final class MySQLBinlogEventHeader extends MySQLPacket {
    
    /**
     * MySQL binlog event header length is 19 in binlog version 3 and 4.
     */
    public static final int MYSQL_BINLOG_EVENT_HEADER_LENGTH = 19;
    
    private final int timestamp;
    
    private final int eventType;
    
    private final int serverId;
    
    /**
     * Size of the event (header, post-header, body).
     */
    private final int eventSize;
    
    private final int logPos;
    
    private final int flags;
    
    private final int checksumLength;
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code timestamp}.
     *
     * @param payload 协议负载
     * @param checksumLength checksum length
     */
    public MySQLBinlogEventHeader(final MySQLPacketPayload payload, final int checksumLength) {
        timestamp = payload.readInt4();
        eventType = payload.readInt1();
        serverId = payload.readInt4();
        eventSize = payload.readInt4();
        logPos = payload.readInt4();
        flags = payload.readInt2();
        this.checksumLength = checksumLength;
    }
    
    /**
     * 将当前协议结构的内容写入 payload.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final MySQLPacketPayload payload) {
        payload.writeInt4(timestamp);
        payload.writeInt1(eventType);
        payload.writeInt4(serverId);
        payload.writeInt4(eventSize);
        payload.writeInt4(logPos);
        payload.writeInt2(flags);
    }
}

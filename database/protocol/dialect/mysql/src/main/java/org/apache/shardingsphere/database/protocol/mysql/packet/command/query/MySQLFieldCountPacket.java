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

package org.apache.shardingsphere.database.protocol.mysql.packet.command.query;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;

/**
 * 表示 {@code MySQLFieldCount} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * COM_QUERY response field count packet for MySQL.
 */
@RequiredArgsConstructor
@Getter
public final class MySQLFieldCountPacket extends MySQLPacket {
    
    private final int columnCount;
    
    /**
     * 由传入的协议负载构造 {@code MySQLFieldCountPacket} 实例.
     *
     * @param payload 协议负载
     */
    public MySQLFieldCountPacket(final MySQLPacketPayload payload) {
        this(payload.readInt1());
    }
    
    /**
     * 将调用交给 {@code payload.writeIntLenenc}.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final MySQLPacketPayload payload) {
        payload.writeIntLenenc(columnCount);
    }
}

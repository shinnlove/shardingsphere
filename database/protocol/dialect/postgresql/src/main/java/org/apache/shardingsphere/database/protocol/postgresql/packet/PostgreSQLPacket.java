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

package org.apache.shardingsphere.database.protocol.postgresql.packet;

import org.apache.shardingsphere.database.protocol.packet.DatabasePacket;
import org.apache.shardingsphere.database.protocol.payload.PacketPayload;
import org.apache.shardingsphere.database.protocol.postgresql.payload.PostgreSQLPacketPayload;

/**
 * 表示 {@code PostgreSQL} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Database packet for PostgreSQL.
 */
public abstract class PostgreSQLPacket implements DatabasePacket {
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see DatabasePacket#write
     */
    @Override
    public void write(final PacketPayload payload) {
        write((PostgreSQLPacketPayload) payload);
    }
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @param payload 协议负载
     */
    protected abstract void write(PostgreSQLPacketPayload payload);
}

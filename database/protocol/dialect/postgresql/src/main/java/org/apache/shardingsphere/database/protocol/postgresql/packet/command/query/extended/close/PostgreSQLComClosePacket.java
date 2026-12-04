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

package org.apache.shardingsphere.database.protocol.postgresql.packet.command.query.extended.close;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.exception.core.exception.protocol.DatabaseProtocolException;
import org.apache.shardingsphere.database.protocol.postgresql.packet.command.PostgreSQLCommandPacket;
import org.apache.shardingsphere.database.protocol.postgresql.packet.command.PostgreSQLCommandPacketType;
import org.apache.shardingsphere.database.protocol.postgresql.packet.identifier.PostgreSQLIdentifierTag;
import org.apache.shardingsphere.database.protocol.postgresql.payload.PostgreSQLPacketPayload;

/**
 * 表示 {@code PostgreSQLComClose} 协议包。本类型的 {@link #write} 为空实现。
 * Command close packet for PostgreSQL.
 */
@Getter
public final class PostgreSQLComClosePacket extends PostgreSQLCommandPacket {
    
    private final Type type;
    
    private final String name;
    
    /**
     * 由 {@code Type.valueOf((char) payload.readInt1())} 初始化 {@code type}.
     *
     * @param payload 协议负载
     */
    public PostgreSQLComClosePacket(final PostgreSQLPacketPayload payload) {
        payload.readInt4();
        type = Type.valueOf((char) payload.readInt1());
        name = payload.readStringNul();
    }
    
    /**
     * 此包的写方法为空，调用时不向协议负载追加字段.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final PostgreSQLPacketPayload payload) {
    }
    
    /**
     * 取得标识符.
     *
     * @see org.apache.shardingsphere.database.protocol.postgresql.packet.identifier.PostgreSQLIdentifierPacket#getIdentifier
     */
    @Override
    public PostgreSQLIdentifierTag getIdentifier() {
        return PostgreSQLCommandPacketType.CLOSE_COMMAND;
    }
    
    /**
     * 枚举 数据库线协议中的{@code Type} 取值.
     */
    @RequiredArgsConstructor
    public enum Type {
        
        PREPARED_STATEMENT('S'),
        
        PORTAL('P');
        
        private final char value;
        
        /**
         * 校验失败的分支使用 {@code DatabaseProtocolException} 说明失败原因。
         * Value of type.
         *
         * @param type 类型 (type char)
         * @return type
         * @throws DatabaseProtocolException database protocol exception
         */
        public static Type valueOf(final char type) {
            for (Type each : values()) {
                if (type == each.value) {
                    return each;
                }
            }
            throw new DatabaseProtocolException("Close type must be 'S' or 'P'. Got '%c'.", type);
        }
    }
}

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

/**
 * 定义 数据库线协议中的扩展契约。本模块的子类型见 {@link PostgreSQLBoolBinaryProtocolValue}。
 * Binary protocol value for PostgreSQL.
 */
public interface PostgreSQLBinaryProtocolValue {
    
    /**
     * 取得列长度。
     * Get column length.
     *
     * @param payload 协议负载 (payload operation for PostgreSQL packet)
     * @param value 值 (value of column)
     * @return column length
     */
    int getColumnLength(PostgreSQLPacketPayload payload, Object value);
    
    /**
     * 从协议负载解码当前值。
     * Read binary protocol value.
     *
     * @param payload 协议负载 (payload operation for PostgreSQL packet)
     * @param parameterValueLength 参数值长度 (parameter value length)
     * @return binary value result
     */
    Object read(PostgreSQLPacketPayload payload, int parameterValueLength);
    
    /**
     * 将单个值 value 按当前协议数据类型的二进制表示写入 payload。
     * Write binary protocol value.
     *
     * @param payload 协议负载 (payload operation for PostgreSQL packet)
     * @param value 值 (value to be written)
     */
    void write(PostgreSQLPacketPayload payload, Object value);
}

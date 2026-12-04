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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.statement.execute.protocol;

import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

/**
 * 由 {@link FirebirdBinaryProtocolValueFactory#setStringBinaryProtocolValue} 构造。调用方可通过 {@link FirebirdBinaryProtocolValue} 的契约使用该实现。
 * Binary protocol value for string for Firebird.
 */
public final class FirebirdStringBinaryProtocolValue implements FirebirdBinaryProtocolValue {
    
    /**
     * 取 {@code payload.readString} 的返回值作为本次调用结果.
     *
     * @see FirebirdBinaryProtocolValue#read
     */
    @Override
    public Object read(final FirebirdPacketPayload payload) {
        return payload.readString();
    }
    
    /**
     * 将单个值 value 按当前协议数据类型的二进制表示写入 payload.
     *
     * @see FirebirdBinaryProtocolValue#write
     */
    @Override
    public void write(final FirebirdPacketPayload payload, final Object value) {
        if (value instanceof byte[]) {
            payload.writeBuffer((byte[]) value);
        } else {
            payload.writeString(null == value ? "" : value.toString());
        }
    }
    
    /**
     * 取得长度.
     *
     * @see FirebirdBinaryProtocolValue#getLength
     */
    @Override
    public int getLength(final FirebirdPacketPayload payload) {
        return payload.getBufferLength(payload.getByteBuf().readerIndex());
    }
}

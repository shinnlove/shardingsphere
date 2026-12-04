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

import io.netty.buffer.ByteBufUtil;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

/**
 * 扩展 {@link FirebirdBinaryProtocolValue}，提供 {@code FirebirdByteBinaryProtocolValue} 的专用实现。
 * Binary protocol value for byte lenenc for Firebird.
 */
public final class FirebirdByteBinaryProtocolValue implements FirebirdBinaryProtocolValue {
    
    /**
     * 从协议负载解码当前值.
     *
     * @see FirebirdBinaryProtocolValue#read
     */
    @Override
    public Object read(final FirebirdPacketPayload payload) {
        return ByteBufUtil.getBytes(payload.readBuffer());
    }
    
    /**
     * 将单个值 value 按当前协议数据类型的二进制表示写入 payload.
     *
     * @see FirebirdBinaryProtocolValue#write
     */
    @Override
    public void write(final FirebirdPacketPayload payload, final Object value) {
        if (value instanceof String) {
            payload.writeString((String) value);
        } else {
            payload.writeBuffer((byte[]) value);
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

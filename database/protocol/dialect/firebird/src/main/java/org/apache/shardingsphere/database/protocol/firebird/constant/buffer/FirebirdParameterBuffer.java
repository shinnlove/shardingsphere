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

package org.apache.shardingsphere.database.protocol.firebird.constant.buffer;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.exception.core.exception.protocol.DatabaseProtocolException;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 由 {@link org.apache.shardingsphere.database.protocol.firebird.constant.buffer.type.FirebirdBlobParameterBufferType#createBuffer} 构造。
 * Firebird parameter buffer.
 */
@RequiredArgsConstructor
public final class FirebirdParameterBuffer {
    
    @Getter
    private int version;
    
    private final Map<FirebirdParameterBufferType, Object> parameterBuffer = new HashMap<>();
    
    private final Function<Integer, FirebirdParameterBufferType> valueOf;
    
    private final Function<Integer, Boolean> isTraditionalType;
    
    /**
     * 解析缓冲区。
     * Parse parameter buffer from the given {@link ByteBuf}.
     *
     * @param buffer 缓冲区 (byte buffer containing parameter data)
     */
    public void parseBuffer(final ByteBuf buffer) {
        version = buffer.readUnsignedByte();
        while (buffer.isReadable()) {
            FirebirdParameterBufferType type = valueOf.apply((int) buffer.readUnsignedByte());
            parameterBuffer.put(type, parseValue(buffer, type));
        }
    }
    
    /**
     * 按参数块声明的格式解码整数、布尔值或字符串，未知格式触发协议异常.
     *
     * @param parameterBuffer 参数缓冲区
     * @param type 类型
     * @return {@code Object} 类型的结果
     * @throws DatabaseProtocolException 命中方法体中的异常分支
     */
    private Object parseValue(final ByteBuf parameterBuffer, final FirebirdParameterBufferType type) {
        boolean traditionalStyle = isTraditionalType.apply(version);
        switch (type.getFormat()) {
            case INT:
                parameterBuffer.skipBytes(traditionalStyle ? 1 : 4);
                return parameterBuffer.readIntLE();
            case SIZED_INT:
                return readSizedIntValue(parameterBuffer, traditionalStyle ? parameterBuffer.readUnsignedByte() : parameterBuffer.readIntLE());
            case BOOLEAN:
                return true;
            case STRING:
                int length = traditionalStyle ? parameterBuffer.readByte() : parameterBuffer.readIntLE();
                return parameterBuffer.readSlice(length).toString(StandardCharsets.UTF_8);
            default:
                throw new DatabaseProtocolException("Unsupported format type %s", type.getFormat().name());
        }
    }
    
    /**
     * 上层入口见 {@link #parseValue}.
     *
     * @param parameterBuffer 参数缓冲区
     * @param length 长度
     * @return 结果
     */
    @HighFrequencyInvocation
    private int readSizedIntValue(final ByteBuf parameterBuffer, final int length) {
        int result = 0;
        for (int i = 0; i < length; i++) {
            result |= parameterBuffer.readUnsignedByte() << (i * Byte.SIZE);
        }
        return result;
    }
    
    /**
     * 取得值。
     * Get property value.
     *
     * @param key 键 (property key)
     * @param <T> class type of return value
     * @return property value or null
     */
    @SuppressWarnings("unchecked")
    public <T> T getValue(final FirebirdParameterBufferType key) {
        return (T) parameterBuffer.get(key);
    }
}

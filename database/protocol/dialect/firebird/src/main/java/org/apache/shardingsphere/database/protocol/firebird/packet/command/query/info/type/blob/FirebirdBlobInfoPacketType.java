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

package org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.type.blob;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.FirebirdInfoPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.FirebirdInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.util.HashMap;
import java.util.Map;

/**
 * 枚举 数据库线协议中的{@code FirebirdBlobInfoPacketType} 取值。
 * Firebird blob info packet type.
 */
@RequiredArgsConstructor
@Getter
public enum FirebirdBlobInfoPacketType implements FirebirdInfoPacketType {
    
    NUM_SEGMENTS(4),
    MAX_SEGMENT(5),
    TOTAL_LENGTH(6),
    TYPE(7);
    
    private static final Map<Integer, FirebirdBlobInfoPacketType> FIREBIRD_BLOB_INFO_TYPE_CACHE = new HashMap<>();
    
    private final int code;
    
    static {
        for (FirebirdBlobInfoPacketType each : values()) {
            FIREBIRD_BLOB_INFO_TYPE_CACHE.put(each.code, each);
        }
    }
    
    /**
     * 取 {@code FIREBIRD_BLOB_INFO_TYPE_CACHE.get} 的返回值作为本次调用结果。
     * Value of.
     *
     * @param code 编码 (blob info type code)
     * @return Firebird blob info packet type
     */
    public static FirebirdBlobInfoPacketType valueOf(final int code) {
        return FIREBIRD_BLOB_INFO_TYPE_CACHE.get(code);
    }
    
    /**
     * 创建 {@link FirebirdInfoPacket} 作为返回值。
     * Creates info packet of this type.
     *
     * @param payload 协议负载 (Firebird packet payload)
     * @return Firebird blob info packet
     */
    public static FirebirdInfoPacket createPacket(final FirebirdPacketPayload payload) {
        return new FirebirdInfoPacket(payload, FirebirdBlobInfoPacketType::valueOf);
    }
    
    /**
     * 此实现对 {@code isCommon} 的判断固定为 {@code false}.
     *
     * @see FirebirdInfoPacketType#isCommon
     */
    @Override
    public boolean isCommon() {
        return false;
    }
}

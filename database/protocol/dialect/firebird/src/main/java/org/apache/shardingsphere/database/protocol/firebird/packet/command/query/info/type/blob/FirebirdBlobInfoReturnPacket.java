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
import org.apache.shardingsphere.database.exception.core.exception.protocol.DatabaseProtocolException;
import org.apache.shardingsphere.database.protocol.firebird.packet.FirebirdPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.FirebirdInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.query.info.type.common.FirebirdCommonInfoPacketType;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.util.List;

/**
 * 表示 {@code FirebirdBlobInfoReturn} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Blob info return data packet for Firebird.
 */
@RequiredArgsConstructor
@Getter
public final class FirebirdBlobInfoReturnPacket extends FirebirdPacket {
    
    private static final int BLOB_TYPE_SEGMENTED = 0;
    
    private static final int BLOB_TYPE_STREAM = 1;
    
    private final List<FirebirdInfoPacketType> infoItems;
    
    private final int blobLength;
    
    private final boolean streamBlob;
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
        for (FirebirdInfoPacketType type : infoItems) {
            if (FirebirdCommonInfoPacketType.END == type) {
                continue;
            }
            if (type.isCommon()) {
                FirebirdCommonInfoPacketType.parseCommonInfo(payload, (FirebirdCommonInfoPacketType) type);
            } else {
                parseBlobInfo(payload, (FirebirdBlobInfoPacketType) type);
            }
        }
        FirebirdCommonInfoPacketType.parseCommonInfo(payload, FirebirdCommonInfoPacketType.END);
    }
    
    /**
     * 异常分支抛出 {@code DatabaseProtocolException}.
     *
     * @param payload 协议负载
     * @param type 类型
     * @throws DatabaseProtocolException 命中方法体中的异常分支
     */
    private void parseBlobInfo(final FirebirdPacketPayload payload, final FirebirdBlobInfoPacketType type) {
        switch (type) {
            case NUM_SEGMENTS:
                writeIntValue(payload, type, getSegmentCount());
                return;
            case MAX_SEGMENT:
            case TOTAL_LENGTH:
                writeIntValue(payload, type, blobLength);
                return;
            case TYPE:
                writeIntValue(payload, type, streamBlob ? BLOB_TYPE_STREAM : BLOB_TYPE_SEGMENTED);
                return;
            default:
                throw new DatabaseProtocolException("Unknown blob information request type %d", type.getCode());
        }
    }
    
    /**
     * 上层入口见 {@link #parseBlobInfo}.
     *
     * @param payload 协议负载
     * @param type 类型
     * @param value 值
     */
    private void writeIntValue(final FirebirdPacketPayload payload, final FirebirdBlobInfoPacketType type, final int value) {
        payload.writeInt1(type.getCode());
        payload.writeInt2LE(4);
        payload.writeInt4LE(value);
    }
    
    /**
     * 取得片段数量.
     *
     * @return 片段数量
     */
    private int getSegmentCount() {
        return 0 == blobLength ? 0 : 1;
    }
}

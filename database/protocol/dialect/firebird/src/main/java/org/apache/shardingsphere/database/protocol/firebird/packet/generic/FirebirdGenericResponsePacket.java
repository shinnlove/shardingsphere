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

package org.apache.shardingsphere.database.protocol.firebird.packet.generic;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.firebird.err.FirebirdStatusVector;
import org.apache.shardingsphere.database.protocol.firebird.packet.FirebirdPacket;
import org.apache.shardingsphere.database.protocol.firebird.packet.command.FirebirdCommandPacketType;
import org.apache.shardingsphere.database.protocol.firebird.payload.FirebirdPacketPayload;

import java.sql.SQLException;

/**
 * 表示 {@code FirebirdGenericResponse} 协议包。写出时的字段顺序可从 {@link #write} 核对。
 * Generic response data packet for Firebird.
 */
@Getter
public final class FirebirdGenericResponsePacket extends FirebirdPacket {
    
    private int handle;
    
    private long id;
    
    private FirebirdPacket data;
    
    private FirebirdStatusVector statusVector;
    
    private boolean writeZeroStatementId;
    
    /**
     * 创建 {@link FirebirdGenericResponsePacket} 作为返回值。
     * Get generic response packet.
     *
     * @return generic response packet
     */
    public static FirebirdGenericResponsePacket getPacket() {
        return new FirebirdGenericResponsePacket();
    }
    
    /**
     * Set handle value.
     *
     * @param objectHandle handle value to set
     * @return this instance with updated handle
     */
    public FirebirdGenericResponsePacket setHandle(final int objectHandle) {
        handle = objectHandle;
        return this;
    }
    
    /**
     * 设置标识。
     * Set ID value.
     *
     * @param objectId 对象标识 (ID value to set)
     * @return this instance with updated ID
     */
    public FirebirdGenericResponsePacket setId(final int objectId) {
        id = objectId;
        return this;
    }
    
    /**
     * 设置标识。
     * Set ID value.
     *
     * @param objectId 对象标识 (ID value to set)
     * @return this instance with updated ID
     */
    public FirebirdGenericResponsePacket setId(final long objectId) {
        id = objectId;
        return this;
    }
    
    /**
     * 设置数据。
     * Set return data packet.
     *
     * @param packet 协议包 (data packet to set)
     * @return this instance with updated data
     */
    public FirebirdGenericResponsePacket setData(final FirebirdPacket packet) {
        data = packet;
        return this;
    }
    
    /**
     * 处理 {@code setErrorStatusVector} 时使用 {@link FirebirdStatusVector}。
     * Set error status vector based on the given SQL exception.
     *
     * @param ex SQL exception
     * @return this instance with updated status vector
     */
    public FirebirdGenericResponsePacket setErrorStatusVector(final SQLException ex) {
        statusVector = new FirebirdStatusVector(ex);
        return this;
    }
    
    /**
     * 取得错误编码。
     * Extract error code from status vector.
     *
     * @return error code
     */
    public int getErrorCode() {
        return null == statusVector ? -1 : statusVector.getGdsCode();
    }
    
    /**
     * 取得错误消息。
     * Extract error message from status vector.
     *
     * @return error message
     */
    public String getErrorMessage() {
        return null == statusVector ? "" : statusVector.getErrorMessage();
    }
    
    /**
     * Set flag to write zero statement id (handle) once.
     *
     * @param writeZeroStatementId whether to write zero statement id
     * @return this instance with updated flag
     */
    public FirebirdGenericResponsePacket setWriteZeroStatementId(final boolean writeZeroStatementId) {
        this.writeZeroStatementId = writeZeroStatementId;
        return this;
    }
    
    /**
     * 按协议字段顺序将当前包编码到输出负载.
     *
     * @see org.apache.shardingsphere.database.protocol.packet.DatabasePacket#write
     */
    @Override
    protected void write(final FirebirdPacketPayload payload) {
        payload.writeInt4(FirebirdCommandPacketType.RESPONSE.getValue());
        // TODO Replace temporary handle zeroing with proper statement handle management (e.g. statement cache).
        payload.writeInt4(writeZeroStatementId ? 0 : handle);
        writeZeroStatementId = false;
        payload.writeInt8(id);
        if (null != data) {
            payload.getByteBuf().writeZero(4);
            int index = payload.getByteBuf().readableBytes();
            data.write(payload);
            int length = payload.getByteBuf().readableBytes() - index;
            payload.getByteBuf().setInt(index - 4, length);
            payload.writePadding(length);
        } else {
            payload.writeInt4(0);
        }
        if (null != statusVector) {
            statusVector.write(payload);
        } else {
            payload.getByteBuf().writeZero(4);
        }
    }
}

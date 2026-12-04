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

package org.apache.shardingsphere.database.protocol.postgresql.payload;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.payload.PacketPayload;

import java.nio.charset.Charset;

/**
 * 由 {@link org.apache.shardingsphere.database.protocol.postgresql.codec.PostgreSQLPacketCodecEngine#createPacketPayload} 构造。调用方可通过 {@link PacketPayload} 的契约使用该实现。
 * Payload operation for PostgreSQL packet data types.
 *
 * @see <a href="https://www.postgresql.org/docs/current/protocol-message-types.html">Message Data Types</a>
 */
@RequiredArgsConstructor
@Getter
public final class PostgreSQLPacketPayload implements PacketPayload {
    
    private final ByteBuf byteBuf;
    
    private final Charset charset;
    
    /**
     * 取 {@code byteBuf.readUnsignedByte} 的返回值作为本次调用结果。
     * Read 1 byte fixed length integer from byte buffers.
     *
     * @return 1 byte fixed length integer
     */
    public int readInt1() {
        return byteBuf.readUnsignedByte();
    }
    
    /**
     * 将调用交给 {@code byteBuf.writeByte}。
     * Write 1 byte fixed length integer to byte buffers.
     *
     * @param value 值 (1 byte fixed length integer)
     */
    public void writeInt1(final int value) {
        byteBuf.writeByte(value);
    }
    
    /**
     * 取 {@code byteBuf.readUnsignedShort} 的返回值作为本次调用结果。
     * Read 2 byte fixed length integer from byte buffers.
     *
     * @return 2 byte fixed length integer
     */
    public int readInt2() {
        return byteBuf.readUnsignedShort();
    }
    
    /**
     * 将调用交给 {@code byteBuf.writeShort}。
     * Write 2 byte fixed length integer to byte buffers.
     *
     * @param value 值 (2 byte fixed length integer)
     */
    public void writeInt2(final int value) {
        byteBuf.writeShort(value);
    }
    
    /**
     * 取 {@code byteBuf.readInt} 的返回值作为本次调用结果。
     * Read 4 byte fixed length integer from byte buffers.
     *
     * @return 4 byte fixed length integer
     */
    public int readInt4() {
        return byteBuf.readInt();
    }
    
    /**
     * 将调用交给 {@code byteBuf.writeInt}。
     * Write 4 byte fixed length integer to byte buffers.
     *
     * @param value 值 (4 byte fixed length integer)
     */
    public void writeInt4(final int value) {
        byteBuf.writeInt(value);
    }
    
    /**
     * 取 {@code byteBuf.readLong} 的返回值作为本次调用结果。
     * Read 8 byte fixed length integer from byte buffers.
     *
     * @return 8 byte fixed length integer
     */
    public long readInt8() {
        return byteBuf.readLong();
    }
    
    /**
     * 将调用交给 {@code byteBuf.writeLong}。
     * Write 8 byte fixed length integer to byte buffers.
     *
     * @param value 值 (8 byte fixed length integer)
     */
    public void writeInt8(final long value) {
        byteBuf.writeLong(value);
    }
    
    /**
     * 将调用交给 {@code byteBuf.writeBytes}。
     * Write variable length bytes to byte buffers.
     *
     * @param value 值 (fixed length bytes)
     */
    public void writeBytes(final byte[] value) {
        byteBuf.writeBytes(value);
    }
    
    /**
     * Bytes before zero.
     *
     * @return the number of bytes before zero
     */
    public int bytesBeforeZero() {
        return byteBuf.bytesBefore((byte) 0);
    }
    
    /**
     * Read null terminated string from byte buffers.
     *
     * @return null terminated string
     */
    public String readStringNul() {
        String result = byteBuf.readCharSequence(byteBuf.bytesBefore((byte) 0), charset).toString();
        byteBuf.skipBytes(1);
        return result;
    }
    
    /**
     * Write null terminated string to byte buffers.
     *
     * @param value null terminated string
     */
    public void writeStringNul(final String value) {
        byteBuf.writeBytes(value.getBytes(charset));
        byteBuf.writeByte(0);
    }
    
    /**
     * 将调用交给 {@code byteBuf.writeBytes}。
     * Write rest of packet string to byte buffers.
     *
     * @param value 值 (rest of packet string)
     */
    public void writeStringEOF(final String value) {
        byteBuf.writeBytes(value.getBytes(charset));
    }
    
    /**
     * 将调用交给 {@code byteBuf.skipBytes}。
     * Skip reserved from byte buffers.
     *
     * @param length 长度 (length of reserved)
     */
    public void skipReserved(final int length) {
        byteBuf.skipBytes(length);
    }
    
    /**
     * Check if there has complete packet in ByteBuf.
     * PostgreSQL Message: (byte1) message type + (int4) length + (length - 4) payload
     *
     * @return has complete packet
     */
    public boolean hasCompletePacket() {
        return byteBuf.readableBytes() >= 5 && byteBuf.readableBytes() - 1 >= byteBuf.getInt(byteBuf.readerIndex() + 1);
    }
}

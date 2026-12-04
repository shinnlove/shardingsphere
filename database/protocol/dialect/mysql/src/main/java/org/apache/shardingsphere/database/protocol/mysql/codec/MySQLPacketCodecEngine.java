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

package org.apache.shardingsphere.database.protocol.mysql.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.CompositeByteBuf;
import io.netty.channel.ChannelHandlerContext;
import org.apache.shardingsphere.database.protocol.codec.DatabasePacketCodecEngine;
import org.apache.shardingsphere.database.protocol.constant.CommonConstants;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLConstants;
import org.apache.shardingsphere.database.protocol.mysql.packet.generic.MySQLErrPacket;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;
import org.apache.shardingsphere.database.protocol.packet.DatabasePacket;
import org.apache.shardingsphere.infra.exception.generic.UnknownSQLException;

import java.nio.charset.Charset;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据库线协议中的{@code MySQLPacketCodecEngine}，保存{@code pendingMessages}。
 * Database packet codec for MySQL.
 */
public final class MySQLPacketCodecEngine implements DatabasePacketCodecEngine {
    
    private static final int MAX_PACKET_LENGTH = 0xFFFFFF;
    
    private static final int PAYLOAD_LENGTH = 3;
    
    private static final int SEQUENCE_LENGTH = 1;
    
    private final List<ByteBuf> pendingMessages = new LinkedList<>();
    
    /**
     * 此方法实现 {@link DatabasePacketCodecEngine#isValidHeader} 定义的契约.
     */
    @Override
    public boolean isValidHeader(final int readableBytes) {
        return readableBytes >= PAYLOAD_LENGTH + SEQUENCE_LENGTH;
    }
    
    /**
     * 此方法实现 {@link DatabasePacketCodecEngine#decode} 定义的契约.
     */
    @Override
    public void decode(final ChannelHandlerContext context, final ByteBuf in, final List<Object> out) {
        int payloadLength = in.markReaderIndex().readUnsignedMediumLE();
        int remainPayloadLength = SEQUENCE_LENGTH + payloadLength;
        if (in.readableBytes() < remainPayloadLength) {
            in.resetReaderIndex();
            return;
        }
        ByteBuf message = in.readRetainedSlice(remainPayloadLength);
        if (MAX_PACKET_LENGTH == payloadLength) {
            pendingMessages.add(message.skipBytes(SEQUENCE_LENGTH));
        } else if (pendingMessages.isEmpty()) {
            out.add(message);
        } else {
            aggregateMessages(context, message, out);
        }
    }
    
    /**
     * 对 {@code pendingMessages} 执行清空已有条目操作.
     *
     * @param context 上下文
     * @param lastMessage last message
     * @param out out
     */
    private void aggregateMessages(final ChannelHandlerContext context, final ByteBuf lastMessage, final List<Object> out) {
        CompositeByteBuf result = context.alloc().compositeBuffer(SEQUENCE_LENGTH + pendingMessages.size() + 1);
        result.addComponent(true, lastMessage.readSlice(SEQUENCE_LENGTH));
        Iterator<ByteBuf> pendingMessagesIterator = pendingMessages.iterator();
        do {
            result.addComponent(true, pendingMessagesIterator.next());
        } while (pendingMessagesIterator.hasNext());
        if (lastMessage.readableBytes() > 0) {
            result.addComponent(true, lastMessage);
        }
        out.add(result);
        pendingMessages.clear();
    }
    
    /**
     * 处理 {@code encode} 时使用 {@link MySQLPacketPayload}、{@link MySQLErrPacket}.
     *
     * @see DatabasePacketCodecEngine#encode
     */
    @Override
    public void encode(final ChannelHandlerContext context, final DatabasePacket message, final ByteBuf out) {
        MySQLPacketPayload payload = new MySQLPacketPayload(prepareMessageHeader(out).markWriterIndex(), getResultCharset(context));
        try {
            message.write(payload);
            // CHECKSTYLE:OFF
        } catch (final RuntimeException ex) {
            // CHECKSTYLE:ON
            out.resetWriterIndex();
            new MySQLErrPacket(new UnknownSQLException(ex).toSQLException()).write(payload);
        } finally {
            if (out.readableBytes() - PAYLOAD_LENGTH - SEQUENCE_LENGTH < MAX_PACKET_LENGTH) {
                updateMessageHeader(out, context.channel().attr(MySQLConstants.SEQUENCE_ID_ATTRIBUTE_KEY).get().getAndIncrement());
            } else {
                writeMultiPackets(context, out);
            }
        }
    }
    
    /**
     * 取得结果字符集.
     *
     * @param context 上下文
     * @return 结果字符集
     */
    private Charset getResultCharset(final ChannelHandlerContext context) {
        Charset result = context.channel().attr(MySQLConstants.RESULT_CHARSET_ATTRIBUTE_KEY).get();
        return null == result ? context.channel().attr(CommonConstants.CHARSET_ATTRIBUTE_KEY).get() : result;
    }
    
    /**
     * 取 {@code out.writeInt} 的返回值作为本次调用结果.
     *
     * @param out out
     * @return {@code ByteBuf} 类型的结果
     */
    private ByteBuf prepareMessageHeader(final ByteBuf out) {
        return out.writeInt(0);
    }
    
    /**
     * 更新消息头部.
     *
     * @param byteBuf byte buf
     * @param sequenceId 序列标识
     */
    private void updateMessageHeader(final ByteBuf byteBuf, final int sequenceId) {
        byteBuf.setMediumLE(0, byteBuf.readableBytes() - PAYLOAD_LENGTH - SEQUENCE_LENGTH);
        byteBuf.setByte(3, sequenceId);
    }
    
    /**
     * 上层入口见 {@link #encode}.
     *
     * @param context 上下文
     * @param byteBuf byte buf
     */
    private void writeMultiPackets(final ChannelHandlerContext context, final ByteBuf byteBuf) {
        int packetCount = byteBuf.skipBytes(PAYLOAD_LENGTH + SEQUENCE_LENGTH).readableBytes() / MAX_PACKET_LENGTH + 1;
        CompositeByteBuf result = context.alloc().compositeBuffer(packetCount * 2);
        AtomicInteger sequenceId = context.channel().attr(MySQLConstants.SEQUENCE_ID_ATTRIBUTE_KEY).get();
        for (int i = 0; i < packetCount; i++) {
            ByteBuf header = context.alloc().ioBuffer(4, 4);
            int packetLength = Math.min(byteBuf.readableBytes(), MAX_PACKET_LENGTH);
            header.writeMediumLE(packetLength);
            header.writeByte(sequenceId.getAndIncrement());
            result.addComponent(true, header);
            if (packetLength > 0) {
                result.addComponent(true, byteBuf.readRetainedSlice(packetLength));
            }
        }
        context.write(result);
    }
    
    /**
     * 创建 {@link MySQLPacketPayload} 作为返回值.
     *
     * @see DatabasePacketCodecEngine#createPacketPayload
     */
    @Override
    public MySQLPacketPayload createPacketPayload(final ByteBuf message, final Charset charset) {
        return new MySQLPacketPayload(message, charset);
    }
}

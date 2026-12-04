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

package org.apache.shardingsphere.proxy.frontend.mysql.command.query.text.query;

import lombok.Getter;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLBinaryColumnType;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLConstants;
import org.apache.shardingsphere.database.protocol.mysql.packet.MySQLPacket;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.query.text.MySQLTextResultSetRowPacket;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.query.text.query.MySQLComQueryPacket;
import org.apache.shardingsphere.database.protocol.packet.DatabasePacket;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandler;
import org.apache.shardingsphere.proxy.backend.mysql.response.header.query.MySQLQueryHeaderBuilder;
import org.apache.shardingsphere.proxy.backend.response.data.QueryResponseCell;
import org.apache.shardingsphere.proxy.backend.response.header.ResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryHeader;
import org.apache.shardingsphere.proxy.backend.response.header.query.QueryResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.update.MultiStatementsUpdateResponseHeader;
import org.apache.shardingsphere.proxy.backend.response.header.update.UpdateResponseHeader;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.frontend.command.executor.QueryCommandExecutor;
import org.apache.shardingsphere.proxy.frontend.command.executor.ResponseType;
import org.apache.shardingsphere.proxy.frontend.mysql.command.ServerStatusFlagCalculator;
import org.apache.shardingsphere.proxy.frontend.mysql.command.query.builder.ResponsePacketBuilder;

import java.sql.SQLException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * MySQL 文本协议 COM_QUERY 的前端入口。调用后端处理器得到查询或更新响应头，再按协议需要逐行编码结果。
 * COM_QUERY command packet executor for MySQL.
 */
public final class MySQLComQueryPacketExecutor implements QueryCommandExecutor {
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    private final ProxyBackendHandler proxyBackendHandler;
    
    private final int characterSet;
    
    private List<QueryHeader> queryHeaders;
    
    private ZoneId timestampTimeZone;
    
    @Getter
    private volatile ResponseType responseType;
    
    public MySQLComQueryPacketExecutor(final MySQLComQueryPacket packet, final ConnectionSession connectionSession) throws SQLException {
        this.connectionSession = connectionSession;
        proxyBackendHandler = MySQLComQueryBackendHandlerFactory.newInstance(packet, connectionSession);
        characterSet = connectionSession.getAttributeMap().attr(MySQLConstants.CHARACTER_SET_ATTRIBUTE_KEY).get().getId();
    }
    
    /**
     * 此方法实现 {@link org.apache.shardingsphere.proxy.frontend.command.executor.CommandExecutor#execute} 定义的契约.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public Collection<DatabasePacket> execute() throws SQLException {
        ResponseHeader responseHeader = proxyBackendHandler.execute();
        if (responseHeader instanceof QueryResponseHeader) {
            return processQuery((QueryResponseHeader) responseHeader);
        }
        responseType = ResponseType.UPDATE;
        if (responseHeader instanceof MultiStatementsUpdateResponseHeader) {
            return processMultiStatementsUpdate((MultiStatementsUpdateResponseHeader) responseHeader);
        }
        return processUpdate((UpdateResponseHeader) responseHeader);
    }
    
    /**
     * 上层入口见 {@link #execute}.
     *
     * @param queryResponseHeader 查询响应头
     * @return 结果集合，元素类型为 {@code DatabasePacket}
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @HighFrequencyInvocation
    private Collection<DatabasePacket> processQuery(final QueryResponseHeader queryResponseHeader) throws SQLException {
        queryHeaders = queryResponseHeader.getQueryHeaders();
        timestampTimeZone = ResponsePacketBuilder.getTimestampTimeZone(queryResponseHeader, connectionSession);
        responseType = ResponseType.QUERY;
        return ResponsePacketBuilder.buildQueryResponsePackets(queryResponseHeader, characterSet, ServerStatusFlagCalculator.calculateFor(connectionSession, true));
    }
    
    private Collection<DatabasePacket> processUpdate(final UpdateResponseHeader updateResponseHeader) {
        return ResponsePacketBuilder.buildUpdateResponsePackets(updateResponseHeader, ServerStatusFlagCalculator.calculateFor(connectionSession, true));
    }
    
    /**
     * 上层入口见 {@link #execute}.
     *
     * @param responseHeader 响应头
     * @return 结果
     */
    private Collection<DatabasePacket> processMultiStatementsUpdate(final MultiStatementsUpdateResponseHeader responseHeader) {
        Collection<DatabasePacket> result = new LinkedList<>();
        int index = 0;
        for (UpdateResponseHeader each : responseHeader.getUpdateResponseHeaders()) {
            boolean lastPacket = ++index == responseHeader.getUpdateResponseHeaders().size();
            result.addAll(ResponsePacketBuilder.buildUpdateResponsePackets(each, ServerStatusFlagCalculator.calculateFor(connectionSession, lastPacket)));
        }
        return result;
    }
    
    /**
     * 取 {@code proxyBackendHandler.next} 的返回值作为本次调用结果.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see QueryCommandExecutor#next
     */
    @Override
    public boolean next() throws SQLException {
        return proxyBackendHandler.next();
    }
    
    /**
     * 取得查询行协议包.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see QueryCommandExecutor#getQueryRowPacket
     */
    @Override
    @HighFrequencyInvocation
    public MySQLPacket getQueryRowPacket() throws SQLException {
        Collection<QueryResponseCell> cells = proxyBackendHandler.getRowData().getCells();
        Collection<Object> data = new ArrayList<>(cells.size());
        int columnIndex = 0;
        for (QueryResponseCell each : cells) {
            QueryHeader queryHeader = queryHeaders.get(columnIndex++);
            Object value = null == timestampTimeZone ? each.getData() : ResponsePacketBuilder.convertQueryValue(each.getData(), queryHeader, timestampTimeZone);
            boolean yearColumn = MySQLBinaryColumnType.YEAR == queryHeader.getProtocolAttributes().get(MySQLQueryHeaderBuilder.COLUMN_TYPE);
            data.add(yearColumn && Integer.valueOf(0).equals(value) ? "0000" : value);
        }
        return new MySQLTextResultSetRowPacket(data);
    }
    
    /**
     * 将调用交给 {@code proxyBackendHandler.close}.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.proxy.frontend.command.executor.CommandExecutor#close
     */
    @Override
    public void close() throws SQLException {
        proxyBackendHandler.close();
    }
}

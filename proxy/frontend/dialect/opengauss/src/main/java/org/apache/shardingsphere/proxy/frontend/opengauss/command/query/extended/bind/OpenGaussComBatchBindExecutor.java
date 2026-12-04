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

package org.apache.shardingsphere.proxy.frontend.opengauss.command.query.extended.bind;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.protocol.opengauss.packet.command.bind.OpenGaussComBatchBindPacket;
import org.apache.shardingsphere.database.protocol.packet.DatabasePacket;
import org.apache.shardingsphere.database.protocol.postgresql.packet.command.query.extended.bind.PostgreSQLBindCompletePacket;
import org.apache.shardingsphere.database.protocol.postgresql.packet.generic.PostgreSQLCommandCompletePacket;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.frontend.command.executor.CommandExecutor;
import org.apache.shardingsphere.proxy.frontend.postgresql.command.query.PostgreSQLCommand;
import org.apache.shardingsphere.proxy.frontend.postgresql.command.query.extended.PostgreSQLBatchedStatementsExecutor;
import org.apache.shardingsphere.proxy.frontend.postgresql.command.query.extended.PostgreSQLPreparedStatementParameterTypeResolver;
import org.apache.shardingsphere.proxy.frontend.postgresql.command.query.extended.PostgreSQLServerPreparedStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 由 {@link org.apache.shardingsphere.proxy.frontend.opengauss.command.OpenGaussCommandExecutorFactory#getCommandExecutor} 构造。调用方可通过 {@link CommandExecutor} 的契约使用该实现。
 * Command batch bind executor for openGauss.
 */
@RequiredArgsConstructor
public final class OpenGaussComBatchBindExecutor implements CommandExecutor {
    
    private final OpenGaussComBatchBindPacket packet;
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    /**
     * 可在本方法内定位到 {@link PostgreSQLBatchedStatementsExecutor} 的构造表达式.
     *
     * @see CommandExecutor#execute
     */
    @Override
    public Collection<DatabasePacket> execute() throws SQLException {
        connectionSession.getDatabaseConnectionManager().handleAutoCommit();
        PostgreSQLServerPreparedStatement preparedStatement = connectionSession.getServerPreparedStatementRegistry().getPreparedStatement(packet.getStatementId());
        List<List<Object>> parameterSets = packet.readParameterSets(preparedStatement.getParameterTypes());
        List<Object> sampleParameters = parameterSets.isEmpty() ? Collections.emptyList() : parameterSets.iterator().next();
        PostgreSQLPreparedStatementParameterTypeResolver.resolveParameterTypes(connectionSession, preparedStatement, sampleParameters);
        int updateCount = new PostgreSQLBatchedStatementsExecutor(connectionSession, preparedStatement, parameterSets).executeBatch();
        return Arrays.asList(PostgreSQLBindCompletePacket.getInstance(), createCommandComplete(preparedStatement.getSqlStatementContext().getSqlStatement(), updateCount));
    }
    
    /**
     * 处理 {@code createCommandComplete} 时使用 {@link PostgreSQLCommandCompletePacket}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param updateCount 更新数量
     * @return {@code PostgreSQLCommandCompletePacket} 类型的结果
     */
    private PostgreSQLCommandCompletePacket createCommandComplete(final SQLStatement sqlStatement, final int updateCount) {
        String sqlCommand = PostgreSQLCommand.valueOf(sqlStatement.getClass()).map(PostgreSQLCommand::getTag).orElse("");
        return new PostgreSQLCommandCompletePacket(sqlCommand, updateCount);
    }
}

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

package org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.builder;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.ExecutorJDBCStatementManager;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.StatementOption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 通过 {@link org.apache.shardingsphere.infra.executor.sql.prepare.driver.SQLExecutionUnitBuilder} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code JDBCDriverType.PREPARED_STATEMENT}。
 * JDBC prepared statement execution unit builder.
 */
public final class PreparedStatementExecutionUnitBuilder implements JDBCExecutionUnitBuilder {
    
    /**
     * 在处理过程中构造 {@link JDBCExecutionUnit}.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.prepare.driver.SQLExecutionUnitBuilder#build
     */
    @Override
    public JDBCExecutionUnit build(final ExecutionUnit executionUnit, final ExecutorJDBCStatementManager statementManager, final Connection connection,
                                   final int connectionOffset, final ConnectionMode connectionMode, final StatementOption option, final DatabaseType databaseType) throws SQLException {
        PreparedStatement preparedStatement = createPreparedStatement(executionUnit, statementManager, connection, connectionOffset, connectionMode, option, databaseType);
        return new JDBCExecutionUnit(executionUnit, connectionMode, preparedStatement);
    }
    
    /**
     * 创建预编译语句.
     *
     * @param executionUnit 目标数据源及其物理 SQL 单元
     * @param statementManager statement manager
     * @param connection 数据库连接
     * @param connectionOffset 连接偏移量
     * @param connectionMode 连接模式
     * @param option 选项
     * @param databaseType 数据库方言类型
     * @return 预编译语句
     * @throws SQLException 处理过程中抛出此异常
     */
    private PreparedStatement createPreparedStatement(final ExecutionUnit executionUnit, final ExecutorJDBCStatementManager statementManager, final Connection connection,
                                                      final int connectionOffset, final ConnectionMode connectionMode, final StatementOption option,
                                                      final DatabaseType databaseType) throws SQLException {
        return (PreparedStatement) statementManager.createStorageResource(executionUnit, connection, connectionOffset, connectionMode, option, databaseType);
    }
    
    /**
     * 此实现的类型标识为 {@code JDBCDriverType.PREPARED_STATEMENT}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public JDBCDriverType getType() {
        return JDBCDriverType.PREPARED_STATEMENT;
    }
}

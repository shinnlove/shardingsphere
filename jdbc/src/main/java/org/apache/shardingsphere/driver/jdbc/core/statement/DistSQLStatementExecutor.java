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

package org.apache.shardingsphere.driver.jdbc.core.statement;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.distsql.handler.context.DistSQLConnectionContext;
import org.apache.shardingsphere.distsql.handler.engine.query.DistSQLQueryExecuteEngine;
import org.apache.shardingsphere.distsql.handler.engine.update.DistSQLUpdateExecuteEngine;
import org.apache.shardingsphere.distsql.statement.DistSQLStatement;
import org.apache.shardingsphere.distsql.statement.type.ral.RALStatement;
import org.apache.shardingsphere.distsql.statement.type.ral.queryable.QueryableRALStatement;
import org.apache.shardingsphere.distsql.statement.type.rdl.RDLStatement;
import org.apache.shardingsphere.distsql.statement.type.rql.RQLStatement;
import org.apache.shardingsphere.distsql.statement.type.rul.RULStatement;
import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.DistSQLResultSet;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.session.query.QueryContext;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * JDBC 驱动中的{@code DistSQLStatementExecutor}，保存数据库连接、{@code statementManager}、语句。
 * Executes DistSQL from JDBC statements.
 */
@RequiredArgsConstructor
final class DistSQLStatementExecutor {
    
    private final ShardingSphereConnection connection;
    
    private final StatementManager statementManager;
    
    private final Statement statement;
    
    /**
     * 可在本方法内定位到 {@link DistSQLQueryExecuteEngine} 的构造表达式.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return JDBC 结果集
     * @throws SQLException 处理过程中抛出此异常
     */
    ResultSet executeQuery(final QueryContext queryContext) throws SQLException {
        DistSQLStatement sqlStatement = (DistSQLStatement) queryContext.getSqlStatementContext().getSqlStatement();
        checkTransaction(sqlStatement);
        ShardingSpherePreconditions.checkState(isQuery(sqlStatement), () -> new SQLException("DistSQL does not return a result set."));
        DistSQLQueryExecuteEngine engine = new DistSQLQueryExecuteEngine(sqlStatement, connection.getCurrentDatabaseName(), connection.getContextManager(), createConnectionContext(queryContext));
        engine.executeQuery();
        return DistSQLResultSet.create(engine.getColumnNames(), engine.getRows(), statement);
    }
    
    /**
     * 可在本方法内定位到 {@link DistSQLUpdateExecuteEngine} 的构造表达式.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @throws SQLException 处理过程中抛出此异常
     */
    void executeUpdate(final QueryContext queryContext) throws SQLException {
        DistSQLStatement sqlStatement = (DistSQLStatement) queryContext.getSqlStatementContext().getSqlStatement();
        checkTransaction(sqlStatement);
        ShardingSpherePreconditions.checkState(isUpdate(sqlStatement), () -> new SQLException("DistSQL returns a result set."));
        new DistSQLUpdateExecuteEngine(sqlStatement, connection.getCurrentDatabaseName(), connection.getContextManager(), createConnectionContext(queryContext)).executeUpdate();
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return 查询
     */
    boolean isQuery(final QueryContext queryContext) {
        DistSQLStatement sqlStatement = (DistSQLStatement) queryContext.getSqlStatementContext().getSqlStatement();
        checkTransaction(sqlStatement);
        ShardingSpherePreconditions.checkState(isQuery(sqlStatement) || isUpdate(sqlStatement), () -> new UnsupportedSQLOperationException(sqlStatement.getClass().getName()));
        return isQuery(sqlStatement);
    }
    
    /**
     * 判断是否满足 {@code isQuery} 的条件，具体匹配项见本方法的分支.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 查询
     */
    private boolean isQuery(final DistSQLStatement sqlStatement) {
        return sqlStatement instanceof RQLStatement || sqlStatement instanceof RULStatement || sqlStatement instanceof QueryableRALStatement;
    }
    
    private boolean isUpdate(final DistSQLStatement sqlStatement) {
        return sqlStatement instanceof RDLStatement || sqlStatement instanceof RALStatement && !(sqlStatement instanceof QueryableRALStatement);
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void checkTransaction(final DistSQLStatement sqlStatement) {
        ShardingSpherePreconditions.checkState(!connection.getDatabaseConnectionManager().getConnectionContext().getTransactionContext().isInTransaction()
                || isQuery(sqlStatement), () -> new UnsupportedSQLOperationException("Non-query DistSQL is not supported within a transaction"));
    }
    
    /**
     * 创建连接上下文.构造过程使用 {@link DistSQLConnectionContext}.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return 结果
     */
    private DistSQLConnectionContext createConnectionContext(final QueryContext queryContext) {
        DistSQLConnectionContext result = new DistSQLConnectionContext(queryContext, connection.getDatabaseConnectionManager().getConnectionSize(),
                connection.getContextManager().getDatabase(connection.getCurrentDatabaseName()).getProtocolType(), connection.getDatabaseConnectionManager(), statementManager);
        result.setProcessId(connection.getProcessId());
        return result;
    }
}

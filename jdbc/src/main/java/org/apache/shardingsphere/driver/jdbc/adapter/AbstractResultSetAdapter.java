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

package org.apache.shardingsphere.driver.jdbc.adapter;

import com.google.common.base.Preconditions;
import lombok.Getter;
import org.apache.shardingsphere.driver.jdbc.adapter.executor.ForceExecuteTemplate;
import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSetMetaData;
import org.apache.shardingsphere.driver.jdbc.core.statement.ShardingSpherePreparedStatement;
import org.apache.shardingsphere.driver.jdbc.core.statement.ShardingSphereStatement;
import org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationResultSet;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.util.List;

/**
 * JDBC 驱动中的{@code AbstractResultSetAdapter}，保存{@code resultSets}、语句、已绑定的语句上下文。
 * Adapter for {@code ResultSet}.
 */
public abstract class AbstractResultSetAdapter extends AbstractUnsupportedOperationResultSet {
    
    private final List<ResultSet> resultSets;
    
    @Getter
    private final Statement statement;
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    private final ForceExecuteTemplate<ResultSet> forceExecuteTemplate;
    
    private boolean closed;
    
    /**
     * 初始化 {@code forceExecuteTemplate}，由 {@code ForceExecuteTemplate<>} 承担该对象内的相应职责.
     *
     * @param resultSets result sets
     * @param statement 语句
     * @param sqlStatementContext 已绑定的语句上下文
     */
    protected AbstractResultSetAdapter(final List<ResultSet> resultSets, final Statement statement, final SQLStatementContext sqlStatementContext) {
        Preconditions.checkArgument(!resultSets.isEmpty());
        this.resultSets = resultSets;
        this.statement = statement;
        this.sqlStatementContext = sqlStatementContext;
        forceExecuteTemplate = new ForceExecuteTemplate<>();
    }
    
    /**
     * 创建 {@link ShardingSphereResultSetMetaData} 作为返回值.
     */
    @Override
    public final ResultSetMetaData getMetaData() throws SQLException {
        return new ShardingSphereResultSetMetaData(resultSets.get(0).getMetaData(), getDatabase(), sqlStatementContext);
    }
    
    /**
     * 取得数据库.
     *
     * @return 逻辑数据库
     */
    private ShardingSphereDatabase getDatabase() {
        ShardingSphereConnection connection = statement instanceof ShardingSpherePreparedStatement
                ? ((ShardingSpherePreparedStatement) statement).getConnection()
                : ((ShardingSphereStatement) statement).getConnection();
        return connection.getContextManager().getMetaDataContexts().getMetaData().getDatabase(connection.getCurrentDatabaseName());
    }
    
    /**
     * 查找列.
     */
    @Override
    public final int findColumn(final String columnLabel) throws SQLException {
        return resultSets.get(0).findColumn(columnLabel);
    }
    
    /**
     * 将调用交给 {@code forceExecuteTemplate.execute}.
     */
    @Override
    public final void setFetchDirection(final int direction) throws SQLException {
        forceExecuteTemplate.execute(resultSets, resultSet -> resultSet.setFetchDirection(direction));
    }
    
    /**
     * 从 {@code resultSets.get(0).getFetchDirection()} 取得结果.
     */
    @Override
    public final int getFetchDirection() throws SQLException {
        return resultSets.get(0).getFetchDirection();
    }
    
    /**
     * 将调用交给 {@code forceExecuteTemplate.execute}.
     */
    @Override
    public final void setFetchSize(final int rows) throws SQLException {
        forceExecuteTemplate.execute(resultSets, resultSet -> resultSet.setFetchSize(rows));
    }
    
    /**
     * 从 {@code resultSets.get(0).getFetchSize()} 取得结果.
     */
    @Override
    public final int getFetchSize() throws SQLException {
        return resultSets.get(0).getFetchSize();
    }
    
    /**
     * 以 {@code resultSets.get(0).getType()} 作为对外的类型标识.
     */
    @Override
    public final int getType() throws SQLException {
        return resultSets.get(0).getType();
    }
    
    /**
     * 从 {@code resultSets.get(0).getConcurrency()} 取得结果.
     */
    @Override
    public final int getConcurrency() throws SQLException {
        return resultSets.get(0).getConcurrency();
    }
    
    /**
     * 从 {@code resultSets.get(0).getWarnings()} 取得结果.
     */
    @Override
    public final SQLWarning getWarnings() throws SQLException {
        return resultSets.get(0).getWarnings();
    }
    
    /**
     * 将调用交给 {@code forceExecuteTemplate.execute}.
     */
    @Override
    public final void clearWarnings() throws SQLException {
        forceExecuteTemplate.execute(resultSets, ResultSet::clearWarnings);
    }
    
    /**
     * 返回当前保存的 {@code closed}.
     */
    @Override
    public final boolean isClosed() {
        return closed;
    }
    
    @Override
    public final void close() throws SQLException {
        closed = true;
        forceExecuteTemplate.execute(resultSets, ResultSet::close);
    }
}

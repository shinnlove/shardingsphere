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

package org.apache.shardingsphere.driver.state.circuit.statement;

import lombok.AccessLevel;
import lombok.Getter;
import org.apache.shardingsphere.driver.jdbc.core.statement.StatementManager;
import org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationPreparedStatement;
import org.apache.shardingsphere.driver.state.circuit.connection.CircuitBreakerConnection;
import org.apache.shardingsphere.driver.state.circuit.resultset.CircuitBreakerResultSet;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ParameterMetaData;
import java.sql.ResultSet;
import java.sql.SQLXML;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;

/**
 * JDBC 驱动中的{@code CircuitBreakerPreparedStatement}，保存{@code statementManager}。
 * Circuit breaker preparedStatement.
 */
public final class CircuitBreakerPreparedStatement extends AbstractUnsupportedOperationPreparedStatement {
    
    @Getter(AccessLevel.PROTECTED)
    private final StatementManager statementManager = new StatementManager();
    
    @Override
    public void setNull(final int parameterIndex, final int sqlType) {
    }
    
    @Override
    public void setNull(final int parameterIndex, final int sqlType, final String typeName) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setBoolean(final int parameterIndex, final boolean x) {
    }
    
    @Override
    public void setByte(final int parameterIndex, final byte x) {
    }
    
    @Override
    public void setShort(final int parameterIndex, final short x) {
    }
    
    @Override
    public void setInt(final int parameterIndex, final int x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setLong(final int parameterIndex, final long x) {
    }
    
    @Override
    public void setFloat(final int parameterIndex, final float x) {
    }
    
    @Override
    public void setDouble(final int parameterIndex, final double x) {
    }
    
    @Override
    public void setBigDecimal(final int parameterIndex, final BigDecimal x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setString(final int parameterIndex, final String x) {
    }
    
    @Override
    public void setBytes(final int parameterIndex, final byte[] x) {
    }
    
    @Override
    public void setDate(final int parameterIndex, final Date x) {
    }
    
    @Override
    public void setDate(final int parameterIndex, final Date x, final Calendar cal) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setTime(final int parameterIndex, final Time x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setTime(final int parameterIndex, final Time x, final Calendar cal) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setTimestamp(final int parameterIndex, final Timestamp x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setTimestamp(final int parameterIndex, final Timestamp x, final Calendar cal) {
    }
    
    @Override
    public void setAsciiStream(final int parameterIndex, final InputStream x, final int length) {
    }
    
    @Override
    public void setAsciiStream(final int parameterIndex, final InputStream x) {
    }
    
    @Override
    public void setAsciiStream(final int parameterIndex, final InputStream x, final long length) {
    }
    
    @Override
    public void setUnicodeStream(final int parameterIndex, final InputStream x, final int length) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setBinaryStream(final int parameterIndex, final InputStream x, final int length) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setBinaryStream(final int parameterIndex, final InputStream x, final long length) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setBinaryStream(final int parameterIndex, final InputStream x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void clearParameters() {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setObject(final int parameterIndex, final Object x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setObject(final int parameterIndex, final Object x, final int targetSqlType) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setObject(final int parameterIndex, final Object x, final int targetSqlType, final int scaleOrLength) {
    }
    
    @Override
    public boolean execute() {
        return false;
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void clearBatch() {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void addBatch() {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setCharacterStream(final int parameterIndex, final Reader reader, final int length) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setCharacterStream(final int parameterIndex, final Reader reader, final long length) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setCharacterStream(final int parameterIndex, final Reader reader) {
    }
    
    @Override
    public void setBlob(final int parameterIndex, final Blob x) {
    }
    
    @Override
    public void setBlob(final int parameterIndex, final InputStream inputStream, final long length) {
    }
    
    @Override
    public void setBlob(final int parameterIndex, final InputStream inputStream) {
    }
    
    @Override
    public void setClob(final int parameterIndex, final Clob x) {
    }
    
    @Override
    public void setClob(final int parameterIndex, final Reader reader, final long length) {
    }
    
    @Override
    public void setClob(final int parameterIndex, final Reader reader) {
    }
    
    @Override
    public void setArray(final int parameterIndex, final Array x) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setURL(final int parameterIndex, final URL x) {
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ParameterMetaData getParameterMetaData() {
        return null;
    }
    
    @Override
    public void setSQLXML(final int parameterIndex, final SQLXML xmlObject) {
    }
    
    @Override
    public int[] executeBatch() {
        return new int[]{-1};
    }
    
    /**
     * 创建 {@link CircuitBreakerConnection} 作为返回值.
     */
    @Override
    public Connection getConnection() {
        return new CircuitBreakerConnection();
    }
    
    /**
     * 创建 {@link CircuitBreakerResultSet} 作为返回值.
     */
    @Override
    public ResultSet getGeneratedKeys() {
        return new CircuitBreakerResultSet();
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getResultSetHoldability() {
        return 0;
    }
    
    /**
     * 创建 {@link CircuitBreakerResultSet} 作为返回值.
     */
    @Override
    public ResultSet getResultSet() {
        return new CircuitBreakerResultSet();
    }
    
    /**
     * 取得JDBC 结果集并发模式.
     */
    @Override
    public int getResultSetConcurrency() {
        return ResultSet.CONCUR_READ_ONLY;
    }
    
    /**
     * 取得结果集类型.
     */
    @Override
    public int getResultSetType() {
        return ResultSet.TYPE_FORWARD_ONLY;
    }
    
    /**
     * 此实现对 {@code isAccumulate} 的判断固定为 {@code false}.
     *
     * @see org.apache.shardingsphere.driver.jdbc.adapter.AbstractStatementAdapter#isAccumulate
     */
    @Override
    protected boolean isAccumulate() {
        return false;
    }
    
    /**
     * 取 {@code Collections.emptyList} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.driver.jdbc.adapter.AbstractStatementAdapter#getRoutedStatements
     */
    @Override
    protected Collection<? extends Statement> getRoutedStatements() {
        return Collections.emptyList();
    }
    
    /**
     * 创建 {@link CircuitBreakerResultSet} 作为返回值.
     */
    @Override
    public ResultSet executeQuery() {
        return new CircuitBreakerResultSet();
    }
    
    /**
     * 此实现返回固定数值 {@code -1}.
     */
    @Override
    public int executeUpdate() {
        return -1;
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    protected void closeExecutor() {
    }
}

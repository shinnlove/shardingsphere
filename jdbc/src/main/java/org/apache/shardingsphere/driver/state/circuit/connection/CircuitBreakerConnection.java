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

package org.apache.shardingsphere.driver.state.circuit.connection;

import org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationConnection;
import org.apache.shardingsphere.driver.state.circuit.metadata.CircuitBreakerDatabaseMetaData;
import org.apache.shardingsphere.driver.state.circuit.statement.CircuitBreakerPreparedStatement;
import org.apache.shardingsphere.driver.state.circuit.statement.CircuitBreakerStatement;

import java.sql.Array;
import java.sql.Clob;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.SQLWarning;
import java.sql.Savepoint;
import java.sql.Statement;

/**
 * 由 {@link org.apache.shardingsphere.driver.state.circuit.CircuitBreakDriverState#getConnection} 构造。调用方可通过 {@link AbstractUnsupportedOperationConnection} 的契约使用该实现。
 * Circuit breaker connection.
 */
public final class CircuitBreakerConnection extends AbstractUnsupportedOperationConnection {
    
    /**
     * 创建 {@link CircuitBreakerDatabaseMetaData} 作为返回值.
     */
    @Override
    public DatabaseMetaData getMetaData() {
        return new CircuitBreakerDatabaseMetaData();
    }
    
    @Override
    public void setReadOnly(final boolean readOnly) {
    }
    
    /**
     * 此实现对 {@code isReadOnly} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isReadOnly() {
        return false;
    }
    
    @Override
    public void setCatalog(final String catalog) {
    }
    
    /**
     * 返回固定值 {@code ""}.
     */
    @Override
    public String getCatalog() {
        return "";
    }
    
    /**
     * 本适配器的 setSchema 为空操作，调用后不会切换模式.
     */
    @Override
    public void setSchema(final String schema) {
    }
    
    /**
     * 返回固定值 {@code ""}.
     */
    @Override
    public String getSchema() {
        return "";
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void setTransactionIsolation(final int level) {
    }
    
    /**
     * 取得事务隔离级别.
     */
    @Override
    public int getTransactionIsolation() {
        return TRANSACTION_NONE;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public SQLWarning getWarnings() {
        return null;
    }
    
    @Override
    public void clearWarnings() {
    }
    
    @Override
    public void setAutoCommit(final boolean autoCommit) {
    }
    
    @Override
    public boolean getAutoCommit() {
        return false;
    }
    
    @Override
    public void commit() {
    }
    
    @Override
    public void rollback() {
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public void rollback(final Savepoint savepoint) throws SQLException {
        throw new SQLFeatureNotSupportedException("rollback savepoint");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public Savepoint setSavepoint() throws SQLException {
        throw new SQLFeatureNotSupportedException("setSavepoint");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public Savepoint setSavepoint(final String name) throws SQLException {
        throw new SQLFeatureNotSupportedException("setSavepoint name");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public void releaseSavepoint(final Savepoint savepoint) throws SQLException {
        throw new SQLFeatureNotSupportedException("releaseSavepoint");
    }
    
    @Override
    public void setHoldability(final int holdability) {
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getHoldability() {
        return 0;
    }
    
    /**
     * 创建 {@link CircuitBreakerPreparedStatement} 作为返回值.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql) {
        return new CircuitBreakerPreparedStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerPreparedStatement} 作为返回值.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int resultSetType, final int resultSetConcurrency) {
        return new CircuitBreakerPreparedStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerPreparedStatement} 作为返回值.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) {
        return new CircuitBreakerPreparedStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerPreparedStatement} 作为返回值.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int autoGeneratedKeys) {
        return new CircuitBreakerPreparedStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerPreparedStatement} 作为返回值.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int[] columnIndexes) {
        return new CircuitBreakerPreparedStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerPreparedStatement} 作为返回值.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final String[] columnNames) {
        return new CircuitBreakerPreparedStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerStatement} 作为返回值.
     */
    @Override
    public Statement createStatement() {
        return new CircuitBreakerStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerStatement} 作为返回值.
     */
    @Override
    public Statement createStatement(final int resultSetType, final int resultSetConcurrency) {
        return new CircuitBreakerStatement();
    }
    
    /**
     * 创建 {@link CircuitBreakerStatement} 作为返回值.
     */
    @Override
    public Statement createStatement(final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) {
        return new CircuitBreakerStatement();
    }
    
    /**
     * 此实现对 {@code isValid} 的判断固定为 {@code true}.
     */
    @Override
    public boolean isValid(final int timeout) {
        return true;
    }
    
    /**
     * 此实现直接返回 null.
     *
     * @see AbstractUnsupportedOperationConnection#createClob
     */
    @Override
    public Clob createClob() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     *
     * @see AbstractUnsupportedOperationConnection#createArrayOf
     */
    @Override
    public Array createArrayOf(final String typeName, final Object[] elements) {
        return null;
    }
    
    /**
     * 此实现对 {@code isClosed} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isClosed() {
        return false;
    }
    
    @Override
    public void close() {
    }
}

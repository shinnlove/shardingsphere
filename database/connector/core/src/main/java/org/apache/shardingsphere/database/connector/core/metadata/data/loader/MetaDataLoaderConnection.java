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

package org.apache.shardingsphere.database.connector.core.metadata.data.loader;

import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;

import java.sql.Array;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.NClob;
import java.sql.PreparedStatement;
import java.sql.SQLClientInfoException;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Struct;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.core.metadata.data.loader.type.TableMetaDataLoader#loadTableMetaData} 构造。
 * Meta data loader connection.
 */
public final class MetaDataLoaderConnection implements Connection {
    
    private final Connection connection;
    
    private final DialectDatabaseMetaData dialectDatabaseMetaData;
    
    /**
     * 初始化 {@code dialectDatabaseMetaData}，由 {@code DatabaseTypeRegistry} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param connection 数据库连接
     */
    public MetaDataLoaderConnection(final DatabaseType databaseType, final Connection connection) {
        this.connection = connection;
        dialectDatabaseMetaData = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData();
    }
    
    /**
     * 实现中调用 {@code getCatalog}.
     */
    @SuppressWarnings("ReturnOfNull")
    @Override
    public String getCatalog() {
        try {
            return connection.getCatalog();
        } catch (final SQLException ignored) {
            return null;
        }
    }
    
    /**
     * 将调用交给 {@code connection.setCatalog}.
     */
    @Override
    public void setCatalog(final String catalog) throws SQLException {
        connection.setCatalog(catalog);
    }
    
    /**
     * 取得Schema.
     */
    @Override
    public String getSchema() {
        return dialectDatabaseMetaData.getSchemaOption().getSchema(connection);
    }
    
    /**
     * 将调用交给 {@code connection.setSchema}.
     */
    @Override
    public void setSchema(final String schema) throws SQLException {
        connection.setSchema(schema);
    }
    
    /**
     * 取 {@code connection.createStatement} 的返回值作为本次调用结果.
     */
    @Override
    public Statement createStatement() throws SQLException {
        return connection.createStatement();
    }
    
    /**
     * 取 {@code connection.createStatement} 的返回值作为本次调用结果.
     */
    @Override
    public Statement createStatement(final int resultSetType, final int resultSetConcurrency) throws SQLException {
        return connection.createStatement(resultSetType, resultSetConcurrency);
    }
    
    /**
     * 取 {@code connection.createStatement} 的返回值作为本次调用结果.
     */
    @Override
    public Statement createStatement(final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) throws SQLException {
        return connection.createStatement(resultSetType, resultSetConcurrency, resultSetHoldability);
    }
    
    /**
     * 取 {@code connection.prepareStatement} 的返回值作为本次调用结果.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql) throws SQLException {
        return connection.prepareStatement(sql);
    }
    
    /**
     * 取 {@code connection.prepareStatement} 的返回值作为本次调用结果.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int resultSetType, final int resultSetConcurrency) throws SQLException {
        return connection.prepareStatement(sql, resultSetType, resultSetConcurrency);
    }
    
    /**
     * 委托给 {@code connection.prepareStatement} 并返回其结果.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) throws SQLException {
        return connection.prepareStatement(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
    }
    
    /**
     * 取 {@code connection.prepareStatement} 的返回值作为本次调用结果.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int autoGeneratedKeys) throws SQLException {
        return connection.prepareStatement(sql, autoGeneratedKeys);
    }
    
    /**
     * 取 {@code connection.prepareStatement} 的返回值作为本次调用结果.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int[] columnIndexes) throws SQLException {
        return connection.prepareStatement(sql, columnIndexes);
    }
    
    /**
     * 取 {@code connection.prepareStatement} 的返回值作为本次调用结果.
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final String[] columnNames) throws SQLException {
        return connection.prepareStatement(sql, columnNames);
    }
    
    /**
     * 取 {@code connection.prepareCall} 的返回值作为本次调用结果.
     */
    @Override
    public CallableStatement prepareCall(final String sql) throws SQLException {
        return connection.prepareCall(sql);
    }
    
    /**
     * 取 {@code connection.prepareCall} 的返回值作为本次调用结果.
     */
    @Override
    public CallableStatement prepareCall(final String sql, final int resultSetType, final int resultSetConcurrency) throws SQLException {
        return connection.prepareCall(sql, resultSetType, resultSetConcurrency);
    }
    
    /**
     * 委托给 {@code connection.prepareCall} 并返回其结果.
     */
    @Override
    public CallableStatement prepareCall(final String sql, final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) throws SQLException {
        return connection.prepareCall(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
    }
    
    /**
     * 取 {@code connection.nativeSQL} 的返回值作为本次调用结果.
     */
    @Override
    public String nativeSQL(final String sql) throws SQLException {
        return connection.nativeSQL(sql);
    }
    
    /**
     * 将调用交给 {@code connection.setAutoCommit}.
     */
    @Override
    public void setAutoCommit(final boolean autoCommit) throws SQLException {
        connection.setAutoCommit(autoCommit);
    }
    
    /**
     * 取 {@code connection.getAutoCommit} 的返回值作为本次调用结果.
     */
    @Override
    public boolean getAutoCommit() throws SQLException {
        return connection.getAutoCommit();
    }
    
    /**
     * 将调用交给 {@code connection.commit}.
     */
    @Override
    public void commit() throws SQLException {
        connection.commit();
    }
    
    /**
     * 将调用交给 {@code connection.rollback}.
     */
    @Override
    public void rollback() throws SQLException {
        connection.rollback();
    }
    
    /**
     * 将调用交给 {@code connection.rollback}.
     */
    @Override
    public void rollback(final Savepoint savepoint) throws SQLException {
        connection.rollback(savepoint);
    }
    
    /**
     * 取 {@code connection.setSavepoint} 的返回值作为本次调用结果.
     */
    @Override
    public Savepoint setSavepoint() throws SQLException {
        return connection.setSavepoint();
    }
    
    /**
     * 取 {@code connection.setSavepoint} 的返回值作为本次调用结果.
     */
    @Override
    public Savepoint setSavepoint(final String name) throws SQLException {
        return connection.setSavepoint(name);
    }
    
    /**
     * 将调用交给 {@code connection.releaseSavepoint}.
     */
    @Override
    public void releaseSavepoint(final Savepoint savepoint) throws SQLException {
        connection.releaseSavepoint(savepoint);
    }
    
    /**
     * 将调用交给 {@code connection.close}.
     */
    @Override
    public void close() throws SQLException {
        connection.close();
    }
    
    /**
     * 取 {@code connection.isClosed} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isClosed() throws SQLException {
        return connection.isClosed();
    }
    
    /**
     * 取 {@code connection.getMetaData} 的返回值作为本次调用结果.
     */
    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        return connection.getMetaData();
    }
    
    /**
     * 将调用交给 {@code connection.setReadOnly}.
     */
    @Override
    public void setReadOnly(final boolean readOnly) throws SQLException {
        connection.setReadOnly(readOnly);
    }
    
    /**
     * 取 {@code connection.isReadOnly} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isReadOnly() throws SQLException {
        return connection.isReadOnly();
    }
    
    /**
     * 将调用交给 {@code connection.setTransactionIsolation}.
     */
    @Override
    public void setTransactionIsolation(final int level) throws SQLException {
        connection.setTransactionIsolation(level);
    }
    
    /**
     * 取 {@code connection.getTransactionIsolation} 的返回值作为本次调用结果.
     */
    @Override
    public int getTransactionIsolation() throws SQLException {
        return connection.getTransactionIsolation();
    }
    
    /**
     * 取 {@code connection.getWarnings} 的返回值作为本次调用结果.
     */
    @Override
    public SQLWarning getWarnings() throws SQLException {
        return connection.getWarnings();
    }
    
    /**
     * 将调用交给 {@code connection.clearWarnings}.
     */
    @Override
    public void clearWarnings() throws SQLException {
        connection.clearWarnings();
    }
    
    /**
     * 取 {@code connection.getTypeMap} 的返回值作为本次调用结果.
     */
    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        return connection.getTypeMap();
    }
    
    /**
     * 将调用交给 {@code connection.setTypeMap}.
     */
    @Override
    public void setTypeMap(final Map<String, Class<?>> map) throws SQLException {
        connection.setTypeMap(map);
    }
    
    /**
     * 将调用交给 {@code connection.setHoldability}.
     */
    @Override
    public void setHoldability(final int holdability) throws SQLException {
        connection.setHoldability(holdability);
    }
    
    /**
     * 取 {@code connection.getHoldability} 的返回值作为本次调用结果.
     */
    @Override
    public int getHoldability() throws SQLException {
        return connection.getHoldability();
    }
    
    /**
     * 取 {@code connection.createBlob} 的返回值作为本次调用结果.
     */
    @Override
    public Blob createBlob() throws SQLException {
        return connection.createBlob();
    }
    
    /**
     * 取 {@code connection.createClob} 的返回值作为本次调用结果.
     */
    @Override
    public Clob createClob() throws SQLException {
        return connection.createClob();
    }
    
    /**
     * 取 {@code connection.createNClob} 的返回值作为本次调用结果.
     */
    @Override
    public NClob createNClob() throws SQLException {
        return connection.createNClob();
    }
    
    /**
     * 取 {@code connection.createSQLXML} 的返回值作为本次调用结果.
     */
    @Override
    public SQLXML createSQLXML() throws SQLException {
        return connection.createSQLXML();
    }
    
    /**
     * 取 {@code connection.createArrayOf} 的返回值作为本次调用结果.
     */
    @Override
    public Array createArrayOf(final String typeName, final Object[] elements) throws SQLException {
        return connection.createArrayOf(typeName, elements);
    }
    
    /**
     * 取 {@code connection.createStruct} 的返回值作为本次调用结果.
     */
    @Override
    public Struct createStruct(final String typeName, final Object[] attributes) throws SQLException {
        return connection.createStruct(typeName, attributes);
    }
    
    /**
     * 取 {@code connection.isValid} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isValid(final int timeout) throws SQLException {
        return connection.isValid(timeout);
    }
    
    /**
     * 将调用交给 {@code connection.setClientInfo}.
     */
    @Override
    public void setClientInfo(final String name, final String value) throws SQLClientInfoException {
        connection.setClientInfo(name, value);
    }
    
    /**
     * 将调用交给 {@code connection.setClientInfo}.
     */
    @Override
    public void setClientInfo(final Properties props) throws SQLClientInfoException {
        connection.setClientInfo(props);
    }
    
    /**
     * 取 {@code connection.getClientInfo} 的返回值作为本次调用结果.
     */
    @Override
    public String getClientInfo(final String name) throws SQLException {
        return connection.getClientInfo(name);
    }
    
    /**
     * 取 {@code connection.getClientInfo} 的返回值作为本次调用结果.
     */
    @Override
    public Properties getClientInfo() throws SQLException {
        return connection.getClientInfo();
    }
    
    /**
     * 将调用交给 {@code connection.abort}.
     */
    @Override
    public void abort(final Executor executor) throws SQLException {
        connection.abort(executor);
    }
    
    /**
     * 将调用交给 {@code connection.setNetworkTimeout}.
     */
    @Override
    public void setNetworkTimeout(final Executor executor, final int milliseconds) throws SQLException {
        connection.setNetworkTimeout(executor, milliseconds);
    }
    
    /**
     * 取 {@code connection.getNetworkTimeout} 的返回值作为本次调用结果.
     */
    @Override
    public int getNetworkTimeout() throws SQLException {
        return connection.getNetworkTimeout();
    }
    
    /**
     * 取 {@code connection.unwrap} 的返回值作为本次调用结果.
     */
    @Override
    public <T> T unwrap(final Class<T> iface) throws SQLException {
        return connection.unwrap(iface);
    }
    
    /**
     * 取 {@code connection.isWrapperFor} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isWrapperFor(final Class<?> iface) throws SQLException {
        return connection.isWrapperFor(iface);
    }
}

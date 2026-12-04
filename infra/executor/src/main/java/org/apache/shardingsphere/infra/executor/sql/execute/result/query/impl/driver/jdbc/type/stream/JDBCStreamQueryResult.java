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

package org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.stream;

import lombok.AccessLevel;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.resultset.DialectResultSetMapper;
import org.apache.shardingsphere.database.connector.core.resultset.ResultSetTimeValueReader;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.kernel.data.UnsupportedDataTypeConversionException;
import org.apache.shardingsphere.infra.exception.kernel.data.UnsupportedStreamCharsetConversionException;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.metadata.JDBCQueryResultMetaData;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.type.stream.AbstractStreamQueryResult;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLXML;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Optional;

/**
 * 物理 SQL 执行中的{@code JDBCStreamQueryResult}，保存JDBC 结果集、{@code containsJDBCResultSet}、{@code timeValueReader}。
 * JDBC query result for stream loading.
 */
@Getter
public final class JDBCStreamQueryResult extends AbstractStreamQueryResult {
    
    private final ResultSet resultSet;
    
    private final boolean containsJDBCResultSet;
    
    /**
     * Custom TIME reader, or {@code null} for native JDBC reading.
     */
    @Getter(AccessLevel.NONE)
    private ResultSetTimeValueReader timeValueReader;
    
    public JDBCStreamQueryResult(final ResultSet resultSet) throws SQLException {
        this(resultSet, false);
    }
    
    public JDBCStreamQueryResult(final ResultSet resultSet, final boolean containsJDBCResultSet) throws SQLException {
        super(new JDBCQueryResultMetaData(resultSet.getMetaData()));
        this.resultSet = resultSet;
        this.containsJDBCResultSet = containsJDBCResultSet;
    }
    
    public JDBCStreamQueryResult(final ResultSet resultSet, final DatabaseType storageType) throws SQLException {
        this(resultSet, storageType, false);
    }
    
    @HighFrequencyInvocation
    public JDBCStreamQueryResult(final ResultSet resultSet, final DatabaseType storageType, final boolean containsJDBCResultSet) throws SQLException {
        this(resultSet, containsJDBCResultSet);
        timeValueReader = DatabaseTypedSPILoader.findService(DialectResultSetMapper.class, storageType).flatMap(DialectResultSetMapper::createTimeValueReader).orElse(null);
    }
    
    /**
     * 取 {@code resultSet.next} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#next
     */
    @Override
    public boolean next() throws SQLException {
        return resultSet.next();
    }
    
    /**
     * 取得值.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#getValue
     */
    @Override
    @HighFrequencyInvocation
    public Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        if (boolean.class == type) {
            return resultSet.getBoolean(columnIndex);
        }
        if (byte.class == type) {
            return resultSet.getByte(columnIndex);
        }
        if (short.class == type) {
            return resultSet.getShort(columnIndex);
        }
        if (int.class == type) {
            return resultSet.getInt(columnIndex);
        }
        if (long.class == type) {
            return resultSet.getLong(columnIndex);
        }
        if (float.class == type) {
            return resultSet.getFloat(columnIndex);
        }
        if (double.class == type) {
            return resultSet.getDouble(columnIndex);
        }
        if (String.class == type) {
            return resultSet.getString(columnIndex);
        }
        if (BigDecimal.class == type) {
            return resultSet.getBigDecimal(columnIndex);
        }
        if (byte[].class == type) {
            return resultSet.getBytes(columnIndex);
        }
        if (Date.class == type) {
            return resultSet.getDate(columnIndex);
        }
        if (Time.class == type) {
            return resultSet.getTime(columnIndex);
        }
        if (LocalTime.class == type) {
            return resultSet.getObject(columnIndex, LocalTime.class);
        }
        if (Timestamp.class == type) {
            return resultSet.getTimestamp(columnIndex);
        }
        if (Blob.class == type) {
            return resultSet.getBlob(columnIndex);
        }
        if (Clob.class == type) {
            return resultSet.getClob(columnIndex);
        }
        if (SQLXML.class == type) {
            return resultSet.getSQLXML(columnIndex);
        }
        if (Array.class == type) {
            return resultSet.getArray(columnIndex);
        }
        if (ZonedDateTime.class == type) {
            return resultSet.getObject(columnIndex, type);
        }
        return getObjectValue(columnIndex, type);
    }
    
    /**
     * 取得对象值。
     * Read an object value, retaining {@code null} for SQL {@code NULL}.
     *
     * @param columnIndex 列下标 (column index)
     * @param type 类型 (expected value type)
     * @return object value, or {@code null} for SQL {@code NULL}
     * @throws SQLException SQL exception
     */
    private Object getObjectValue(final int columnIndex, final Class<?> type) throws SQLException {
        if (Object.class == type && null != timeValueReader && Types.TIME == getMetaData().getColumnType(columnIndex)) {
            return timeValueReader.read(resultSet, columnIndex);
        }
        return resultSet.getObject(columnIndex);
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedDataTypeConversionException} 说明失败原因.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#getCalendarValue
     */
    @Override
    public Object getCalendarValue(final int columnIndex, final Class<?> type, @SuppressWarnings("UseOfObsoleteDateTimeApi") final Calendar calendar) throws SQLException {
        if (Date.class == type) {
            return resultSet.getDate(columnIndex, calendar);
        }
        if (Time.class == type) {
            return resultSet.getTime(columnIndex, calendar);
        }
        if (Timestamp.class == type) {
            return resultSet.getTimestamp(columnIndex, calendar);
        }
        throw new UnsupportedDataTypeConversionException(type, calendar).toSQLException();
    }
    
    /**
     * 异常分支抛出 {@code UnsupportedStreamCharsetConversionException}.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#getInputStream
     */
    @SuppressWarnings("deprecation")
    @Override
    public InputStream getInputStream(final int columnIndex, final String type) throws SQLException {
        switch (type) {
            case "Ascii":
                return resultSet.getAsciiStream(columnIndex);
            case "Unicode":
                return resultSet.getUnicodeStream(columnIndex);
            case "Binary":
                return resultSet.getBinaryStream(columnIndex);
            default:
                throw new UnsupportedStreamCharsetConversionException(type).toSQLException();
        }
    }
    
    /**
     * 取 {@code resultSet.getCharacterStream} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#getCharacterStream
     */
    @Override
    public Reader getCharacterStream(final int columnIndex) throws SQLException {
        return resultSet.getCharacterStream(columnIndex);
    }
    
    /**
     * 取 {@code resultSet.wasNull} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#wasNull
     */
    @Override
    public boolean wasNull() throws SQLException {
        return resultSet.wasNull();
    }
    
    /**
     * 取得JDBCJDBC 结果集.
     *
     * @see org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult#getJDBCResultSet
     */
    @Override
    public Optional<ResultSet> getJDBCResultSet() {
        return containsJDBCResultSet ? Optional.of(resultSet) : Optional.empty();
    }
    
    /**
     * 将调用交给 {@code resultSet.close}.
     */
    @Override
    public void close() throws SQLException {
        resultSet.close();
    }
}

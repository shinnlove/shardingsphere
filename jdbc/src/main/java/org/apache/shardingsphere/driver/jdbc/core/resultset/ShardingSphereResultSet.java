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

package org.apache.shardingsphere.driver.jdbc.core.resultset;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.driver.jdbc.adapter.AbstractResultSetAdapter;
import org.apache.shardingsphere.driver.jdbc.core.statement.ShardingSpherePreparedStatement;
import org.apache.shardingsphere.driver.jdbc.core.statement.ShardingSphereStatement;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.util.ResultSetUtils;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.SQLXML;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

/**
 * 由 {@link ShardingSphereResultSetFactory#newInstance} 构造。调用方可通过 {@link AbstractResultSetAdapter} 的契约使用该实现。
 * ShardingSphere result set.
 */
@HighFrequencyInvocation
public final class ShardingSphereResultSet extends AbstractResultSetAdapter {
    
    private static final String ASCII = "Ascii";
    
    private static final String UNICODE = "Unicode";
    
    private static final String BINARY = "Binary";
    
    private final MergedResult mergeResultSet;
    
    private final DialectResultSetValueConverter dialectResultSetValueConverter;
    
    @Getter
    private final Map<String, Integer> columnLabelAndIndexMap;
    
    private final ResultSetMetaData resultSetMetaData;
    
    public ShardingSphereResultSet(final List<ResultSet> resultSets, final MergedResult mergeResultSet, final Statement statement, final SQLStatementContext sqlStatementContext) throws SQLException {
        this(resultSets, mergeResultSet, statement, sqlStatementContext, null);
    }
    
    /**
     * 由 {@code getDialectResultSetValueConverter(protocolType)} 初始化 {@code dialectResultSetValueConverter}。
     * Read JDBC metadata during construction and build the column-label mapping when none is supplied.
     *
     * @param resultSets result sets
     * @param mergeResultSet 合并JDBC 结果集 (merged result set)
     * @param statement 语句 (statement)
     * @param sqlStatementContext 已绑定的语句上下文 (SQL statement context)
     * @param columnLabelAndIndexMap 结果列标签与下标的映射 column label and index map, or {@code null} to build it from JDBC metadata
     * @throws SQLException if JDBC metadata cannot be read
     */
    public ShardingSphereResultSet(final List<ResultSet> resultSets, final MergedResult mergeResultSet, final Statement statement,
                                   final SQLStatementContext sqlStatementContext, final Map<String, Integer> columnLabelAndIndexMap) throws SQLException {
        super(resultSets, statement, sqlStatementContext);
        this.mergeResultSet = mergeResultSet;
        DatabaseType protocolType = getProtocolType(statement);
        dialectResultSetValueConverter = getDialectResultSetValueConverter(protocolType);
        resultSetMetaData = resultSets.get(0).getMetaData();
        this.columnLabelAndIndexMap = null == columnLabelAndIndexMap ? ShardingSphereResultSetUtils.createColumnLabelAndIndexMap(sqlStatementContext, resultSetMetaData) : columnLabelAndIndexMap;
    }
    
    /**
     * 取 {@code mergeResultSet.next} 的返回值作为本次调用结果.
     */
    @Override
    public boolean next() throws SQLException {
        return mergeResultSet.next();
    }
    
    /**
     * 取 {@code mergeResultSet.wasNull} 的返回值作为本次调用结果.
     */
    @Override
    public boolean wasNull() throws SQLException {
        return mergeResultSet.wasNull();
    }
    
    /**
     * 取得布尔值.
     */
    @Override
    public boolean getBoolean(final String columnLabel) throws SQLException {
        return getBoolean(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得布尔值.
     */
    @Override
    public boolean getBoolean(final int columnIndex) throws SQLException {
        return (boolean) getValue(columnIndex, boolean.class);
    }
    
    /**
     * 取得值。
     * Read and convert a column value; SQL {@code NULL} yields {@code null} for reference types or the primitive default.
     *
     * @param columnIndex 列下标 (column index)
     * @param type 类型 (expected value type)
     * @return converted value, or {@code null} for SQL {@code NULL} with a reference type
     * @throws SQLException SQL exception
     */
    private Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        return convertJdbcValue(columnIndex, mergeResultSet.getValue(columnIndex, type), type);
    }
    
    /**
     * Convert a JDBC value; {@code null} represents SQL {@code NULL}, yielding null for reference types or the primitive default.
     *
     * @param columnIndex column index
     * @param value original value, or {@code null} for SQL {@code NULL}
     * @param type expected value type
     * @return converted value, or {@code null} for SQL {@code NULL} with a reference type
     * @throws SQLException SQL exception
     */
    private Object convertJdbcValue(final int columnIndex, final Object value, final Class<?> type) throws SQLException {
        return ResultSetUtils.convertValue(normalizeValue(columnIndex, value, type), type);
    }
    
    /**
     * Normalize a JDBC value, retaining {@code null} for SQL {@code NULL}.
     *
     * @param columnIndex column index
     * @param value original value, or {@code null} for SQL {@code NULL}
     * @param type expected value type
     * @return normalized value, or {@code null} for SQL {@code NULL}
     * @throws SQLException SQL exception
     */
    private Object normalizeValue(final int columnIndex, final Object value, final Class<?> type) throws SQLException {
        return value instanceof LocalTime && isTimeColumn(columnIndex) ? ResultSetUtils.convertTimeValue((LocalTime) value, type) : value;
    }
    
    /**
     * 最终按 {@code Types.TIME == resultSetMetaData.getColumnType(columnIndex)} 判断.
     *
     * @param columnIndex 列下标
     * @return 条件满足时返回 true
     * @throws SQLException 处理过程中抛出此异常
     */
    private boolean isTimeColumn(final int columnIndex) throws SQLException {
        return Types.TIME == resultSetMetaData.getColumnType(columnIndex);
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public byte getByte(final int columnIndex) throws SQLException {
        return (byte) getValue(columnIndex, byte.class);
    }
    
    /**
     * 实现中调用 {@code getByte}.
     */
    @Override
    public byte getByte(final String columnLabel) throws SQLException {
        return getByte(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public short getShort(final int columnIndex) throws SQLException {
        return (short) getValue(columnIndex, short.class);
    }
    
    /**
     * 实现中调用 {@code getShort}.
     */
    @Override
    public short getShort(final String columnLabel) throws SQLException {
        return getShort(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public int getInt(final int columnIndex) throws SQLException {
        return (int) getValue(columnIndex, int.class);
    }
    
    /**
     * 实现中调用 {@code getInt}.
     */
    @Override
    public int getInt(final String columnLabel) throws SQLException {
        return getInt(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得长整数.
     */
    @Override
    public long getLong(final int columnIndex) throws SQLException {
        return (long) getValue(columnIndex, long.class);
    }
    
    /**
     * 取得长整数.
     */
    @Override
    public long getLong(final String columnLabel) throws SQLException {
        return getLong(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public float getFloat(final int columnIndex) throws SQLException {
        return (float) getValue(columnIndex, float.class);
    }
    
    /**
     * 实现中调用 {@code getFloat}.
     */
    @Override
    public float getFloat(final String columnLabel) throws SQLException {
        return getFloat(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public double getDouble(final int columnIndex) throws SQLException {
        return (double) getValue(columnIndex, double.class);
    }
    
    /**
     * 实现中调用 {@code getDouble}.
     */
    @Override
    public double getDouble(final String columnLabel) throws SQLException {
        return getDouble(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得字符串.
     */
    @Override
    public String getString(final String columnLabel) throws SQLException {
        return getString(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得字符串.
     */
    @Override
    public String getString(final int columnIndex) throws SQLException {
        return (String) getValue(columnIndex, String.class);
    }
    
    /**
     * 取 {@code getString} 的返回值作为本次调用结果.
     */
    @Override
    public String getNString(final int columnIndex) throws SQLException {
        return getString(columnIndex);
    }
    
    /**
     * 取 {@code getString} 的返回值作为本次调用结果.
     */
    @Override
    public String getNString(final String columnLabel) throws SQLException {
        return getString(columnLabel);
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public BigDecimal getBigDecimal(final int columnIndex) throws SQLException {
        return (BigDecimal) getValue(columnIndex, BigDecimal.class);
    }
    
    /**
     * 实现中调用 {@code getBigDecimal}.
     */
    @Override
    public BigDecimal getBigDecimal(final String columnLabel) throws SQLException {
        return getBigDecimal(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public BigDecimal getBigDecimal(final int columnIndex, final int scale) throws SQLException {
        return (BigDecimal) getValue(columnIndex, BigDecimal.class);
    }
    
    /**
     * 实现中调用 {@code getBigDecimal}.
     */
    @Override
    public BigDecimal getBigDecimal(final String columnLabel, final int scale) throws SQLException {
        return getBigDecimal(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public byte[] getBytes(final int columnIndex) throws SQLException {
        return (byte[]) ResultSetUtils.convertValue(mergeResultSet.getValue(columnIndex, byte[].class), byte[].class);
    }
    
    /**
     * 实现中调用 {@code getBytes}.
     */
    @Override
    public byte[] getBytes(final String columnLabel) throws SQLException {
        return getBytes(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public Date getDate(final int columnIndex) throws SQLException {
        return (Date) getValue(columnIndex, Date.class);
    }
    
    /**
     * 实现中调用 {@code getDate}.
     */
    @Override
    public Date getDate(final String columnLabel) throws SQLException {
        return getDate(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertJdbcValue}.
     */
    @Override
    public Date getDate(final int columnIndex, final Calendar cal) throws SQLException {
        return (Date) convertJdbcValue(columnIndex, mergeResultSet.getCalendarValue(columnIndex, Date.class, cal), Date.class);
    }
    
    /**
     * 实现中调用 {@code getDate}.
     */
    @Override
    public Date getDate(final String columnLabel, final Calendar cal) throws SQLException {
        return getDate(getIndexFromColumnLabelAndIndexMap(columnLabel), cal);
    }
    
    /**
     * 取得时间.
     */
    @Override
    public Time getTime(final int columnIndex) throws SQLException {
        return (Time) getValue(columnIndex, Time.class);
    }
    
    /**
     * 取得时间.
     */
    @Override
    public Time getTime(final String columnLabel) throws SQLException {
        return getTime(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得时间.
     */
    @Override
    public Time getTime(final int columnIndex, final Calendar cal) throws SQLException {
        return (Time) convertJdbcValue(columnIndex, mergeResultSet.getCalendarValue(columnIndex, Time.class, cal), Time.class);
    }
    
    /**
     * 取得时间.
     */
    @Override
    public Time getTime(final String columnLabel, final Calendar cal) throws SQLException {
        return getTime(getIndexFromColumnLabelAndIndexMap(columnLabel), cal);
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final int columnIndex) throws SQLException {
        return (Timestamp) getValue(columnIndex, Timestamp.class);
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final String columnLabel) throws SQLException {
        return getTimestamp(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final int columnIndex, final Calendar cal) throws SQLException {
        return (Timestamp) convertJdbcValue(columnIndex, mergeResultSet.getCalendarValue(columnIndex, Timestamp.class, cal), Timestamp.class);
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final String columnLabel, final Calendar cal) throws SQLException {
        return getTimestamp(getIndexFromColumnLabelAndIndexMap(columnLabel), cal);
    }
    
    /**
     * 取 {@code mergeResultSet.getInputStream} 的返回值作为本次调用结果.
     */
    @Override
    public InputStream getAsciiStream(final int columnIndex) throws SQLException {
        return mergeResultSet.getInputStream(columnIndex, ASCII);
    }
    
    /**
     * 实现中调用 {@code getAsciiStream}.
     */
    @Override
    public InputStream getAsciiStream(final String columnLabel) throws SQLException {
        return getAsciiStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取 {@code mergeResultSet.getInputStream} 的返回值作为本次调用结果.
     */
    @Override
    public InputStream getUnicodeStream(final int columnIndex) throws SQLException {
        return mergeResultSet.getInputStream(columnIndex, UNICODE);
    }
    
    /**
     * 实现中调用 {@code getUnicodeStream}.
     */
    @Override
    public InputStream getUnicodeStream(final String columnLabel) throws SQLException {
        return getUnicodeStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取 {@code mergeResultSet.getInputStream} 的返回值作为本次调用结果.
     */
    @Override
    public InputStream getBinaryStream(final int columnIndex) throws SQLException {
        return mergeResultSet.getInputStream(columnIndex, BINARY);
    }
    
    /**
     * 取得二进制流.
     */
    @Override
    public InputStream getBinaryStream(final String columnLabel) throws SQLException {
        return getBinaryStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取 {@code mergeResultSet.getCharacterStream} 的返回值作为本次调用结果.
     */
    @Override
    public Reader getCharacterStream(final int columnIndex) throws SQLException {
        // TODO To be supported: encrypt, mask, and so on
        return mergeResultSet.getCharacterStream(columnIndex);
    }
    
    /**
     * 取得字符流.
     */
    @Override
    public Reader getCharacterStream(final String columnLabel) throws SQLException {
        return getCharacterStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public Blob getBlob(final int columnIndex) throws SQLException {
        return (Blob) mergeResultSet.getValue(columnIndex, Blob.class);
    }
    
    /**
     * 实现中调用 {@code getBlob}.
     */
    @Override
    public Blob getBlob(final String columnLabel) throws SQLException {
        return getBlob(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public Clob getClob(final int columnIndex) throws SQLException {
        return (Clob) mergeResultSet.getValue(columnIndex, Clob.class);
    }
    
    /**
     * 实现中调用 {@code getClob}.
     */
    @Override
    public Clob getClob(final String columnLabel) throws SQLException {
        return getClob(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public Array getArray(final int columnIndex) throws SQLException {
        return (Array) mergeResultSet.getValue(columnIndex, Array.class);
    }
    
    /**
     * 实现中调用 {@code getArray}.
     */
    @Override
    public Array getArray(final String columnLabel) throws SQLException {
        return getArray(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得URL.
     */
    @Override
    public URL getURL(final int columnIndex) throws SQLException {
        return (URL) mergeResultSet.getValue(columnIndex, URL.class);
    }
    
    /**
     * 取得URL.
     */
    @Override
    public URL getURL(final String columnLabel) throws SQLException {
        return getURL(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public SQLXML getSQLXML(final int columnIndex) throws SQLException {
        return (SQLXML) mergeResultSet.getValue(columnIndex, SQLXML.class);
    }
    
    /**
     * 实现中调用 {@code getSQLXML}.
     */
    @Override
    public SQLXML getSQLXML(final String columnLabel) throws SQLException {
        return getSQLXML(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得对象.
     */
    @Override
    public Object getObject(final int columnIndex) throws SQLException {
        return normalizeValue(columnIndex, mergeResultSet.getValue(columnIndex, Object.class), Time.class);
    }
    
    /**
     * 取得对象.
     */
    @Override
    public Object getObject(final String columnLabel) throws SQLException {
        return getObject(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得对象.
     */
    @SuppressWarnings("unchecked")
    @Override
    public <T> T getObject(final int columnIndex, final Class<T> type) throws SQLException {
        if (BigInteger.class.equals(type)) {
            return (T) BigInteger.valueOf(getLong(columnIndex));
        }
        if (Blob.class.equals(type)) {
            return (T) getBlob(columnIndex);
        }
        if (Clob.class.equals(type)) {
            return (T) getClob(columnIndex);
        }
        if (LocalDateTime.class.equals(type) || LocalDate.class.equals(type) || LocalTime.class.equals(type) || OffsetDateTime.class.equals(type)) {
            return (T) convertValue(normalizeValue(columnIndex, mergeResultSet.getValue(columnIndex, Timestamp.class), Timestamp.class), type);
        }
        return (T) convertValue(normalizeValue(columnIndex, mergeResultSet.getValue(columnIndex, type), type), type);
    }
    
    /**
     * 取得对象.
     */
    @Override
    public <T> T getObject(final String columnLabel, final Class<T> type) throws SQLException {
        return getObject(getIndexFromColumnLabelAndIndexMap(columnLabel), type);
    }
    
    /**
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     *
     * @param columnLabel 结果列标签
     * @return 索引来源于结果列标签和索引映射
     * @throws SQLException 处理过程中抛出此异常
     */
    private Integer getIndexFromColumnLabelAndIndexMap(final String columnLabel) throws SQLException {
        Integer result = columnLabelAndIndexMap.get(columnLabel);
        ShardingSpherePreconditions.checkNotNull(result, () -> new SQLFeatureNotSupportedException(String.format("Can not get index from column label `%s`.", columnLabel)));
        return result;
    }
    
    /**
     * 取得对外使用的数据库协议类型.
     *
     * @param statement 语句
     * @return 数据库类型
     */
    private DatabaseType getProtocolType(final Statement statement) {
        if (statement instanceof ShardingSpherePreparedStatement) {
            return ((ShardingSpherePreparedStatement) statement).getUsedDatabase().getProtocolType();
        }
        if (statement instanceof ShardingSphereStatement) {
            ShardingSphereStatement shardingSphereStatement = (ShardingSphereStatement) statement;
            return shardingSphereStatement.getConnection().getContextManager().getMetaDataContexts().getMetaData().getDatabase(shardingSphereStatement.getUsedDatabaseName()).getProtocolType();
        }
        return null;
    }
    
    private DialectResultSetValueConverter getDialectResultSetValueConverter(final DatabaseType protocolType) {
        return null == protocolType ? null : TypedSPILoader.findService(DialectResultSetValueConverter.class, protocolType.getType()).orElse(null);
    }
    
    /**
     * 转换值.
     *
     * @param value 值
     * @param type 类型
     * @return {@code Object} 类型的结果
     * @throws SQLFeatureNotSupportedException 处理过程中抛出此异常
     */
    private Object convertValue(final Object value, final Class<?> type) throws SQLFeatureNotSupportedException {
        return null == dialectResultSetValueConverter ? ResultSetUtils.convertValue(value, type) : dialectResultSetValueConverter.convertValue(value, type);
    }
}

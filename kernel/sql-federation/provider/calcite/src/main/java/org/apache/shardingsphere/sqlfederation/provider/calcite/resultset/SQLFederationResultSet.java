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

package org.apache.shardingsphere.sqlfederation.provider.calcite.resultset;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.apache.calcite.linq4j.Enumerator;
import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.schema.Schema;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.util.ResultSetUtils;
import org.apache.shardingsphere.infra.executor.sql.process.ProcessEngine;
import org.apache.shardingsphere.sqlfederation.resultset.AbstractUnsupportedOperationSQLFederationResultSet;
import org.apache.shardingsphere.sqlfederation.resultset.converter.DialectSQLFederationColumnTypeConverter;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.sqlfederation.provider.calcite.processor.SQLFederationProcessor#executePlan} 构造。调用方可通过
 * {@link AbstractUnsupportedOperationSQLFederationResultSet} 的契约使用该实现。
 * SQL federation result set.
 */
public final class SQLFederationResultSet extends AbstractUnsupportedOperationSQLFederationResultSet {
    
    private static final String ASCII = "Ascii";
    
    private static final String UNICODE = "Unicode";
    
    private static final String BINARY = "Binary";
    
    private static final Collection<Class<?>> INVALID_FEDERATION_TYPES = new HashSet<>(Arrays.asList(Blob.class, Clob.class, Reader.class, InputStream.class, SQLXML.class));
    
    private final ProcessEngine processEngine = new ProcessEngine();
    
    private final Enumerator<?> enumerator;
    
    private final Map<String, Integer> columnLabelAndIndexes;
    
    private final SQLFederationResultSetMetaData resultSetMetaData;
    
    private final DialectSQLFederationColumnTypeConverter columnTypeConverter;
    
    /** 本次执行的过程标识.  */
    private final String processId;
    
    private Object[] currentRows;
    
    private boolean wasNull;
    
    private boolean closed;
    
    /**
     * 初始化 {@code columnLabelAndIndexes}，由 {@code CaseInsensitiveMap<>} 承担该对象内的相应职责.
     *
     * @param enumerator enumerator
     * @param sqlFederationSchema sql federation schema
     * @param expandProjections expand projections
     * @param databaseType 数据库方言类型
     * @param resultColumnType 结果列类型
     * @param processId 本次执行的过程标识
     */
    public SQLFederationResultSet(final Enumerator<?> enumerator, final Schema sqlFederationSchema, final List<Projection> expandProjections, final DatabaseType databaseType,
                                  final RelDataType resultColumnType, final String processId) {
        this.enumerator = enumerator;
        this.processId = processId;
        columnTypeConverter = DatabaseTypedSPILoader.findService(DialectSQLFederationColumnTypeConverter.class, databaseType).orElse(null);
        columnLabelAndIndexes = new CaseInsensitiveMap<>(expandProjections.size(), 1F);
        Map<Integer, String> indexAndColumnLabels = new CaseInsensitiveMap<>(expandProjections.size(), 1F);
        handleColumnLabelAndIndex(columnLabelAndIndexes, indexAndColumnLabels, expandProjections);
        resultSetMetaData = new SQLFederationResultSetMetaData(sqlFederationSchema, expandProjections, databaseType, resultColumnType, indexAndColumnLabels, columnTypeConverter);
    }
    
    private void handleColumnLabelAndIndex(final Map<String, Integer> columnLabelAndIndexes, final Map<Integer, String> indexAndColumnLabels, final List<Projection> expandProjections) {
        for (int columnIndex = 1; columnIndex <= expandProjections.size(); columnIndex++) {
            Projection projection = expandProjections.get(columnIndex - 1);
            String columnLabel = projection.getColumnLabel();
            columnLabelAndIndexes.putIfAbsent(columnLabel, columnIndex);
            indexAndColumnLabels.putIfAbsent(columnIndex, columnLabel);
        }
    }
    
    /**
     * 推进结果游标，返回是否存在下一行.
     */
    @Override
    public boolean next() {
        try {
            return next0();
            // CHECKSTYLE:OFF
        } catch (final Exception ex) {
            // CHECKSTYLE:ON
            close();
            throw ex;
        }
    }
    
    private boolean next0() {
        boolean result = enumerator.moveNext();
        if (result) {
            Object current = enumerator.current();
            currentRows = null == current ? new Object[]{null} : getCurrentRows(current);
        } else {
            currentRows = new Object[]{null};
            processEngine.completeSQLExecution(processId);
        }
        return result;
    }
    
    /**
     * 取得当前数据行.
     *
     * @param current 当前
     * @return 当前数据行
     */
    private Object[] getCurrentRows(final Object current) {
        return current.getClass().isArray() && !(current instanceof byte[]) ? (Object[]) current : new Object[]{current};
    }
    
    /**
     * 关闭本对象所管理的底层资源.
     */
    @Override
    public void close() {
        closed = true;
        currentRows = null;
        try {
            enumerator.close();
        } finally {
            processEngine.completeSQLExecution(processId);
        }
    }
    
    /**
     * 返回当前保存的 {@code wasNull}.
     */
    @Override
    public boolean wasNull() {
        return wasNull;
    }
    
    /**
     * 取得字符串.
     */
    @Override
    public String getString(final int columnIndex) throws SQLException {
        return (String) ResultSetUtils.convertValue(getValue(columnIndex, String.class), String.class);
    }
    
    /**
     * 取得字符串.
     */
    @Override
    public String getString(final String columnLabel) throws SQLException {
        return getString(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取得布尔值.
     */
    @Override
    public boolean getBoolean(final int columnIndex) throws SQLException {
        return (boolean) ResultSetUtils.convertValue(getValue(columnIndex, boolean.class), boolean.class);
    }
    
    /**
     * 取得布尔值.
     */
    @Override
    public boolean getBoolean(final String columnLabel) throws SQLException {
        return getBoolean(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public byte getByte(final int columnIndex) throws SQLException {
        return (byte) ResultSetUtils.convertValue(getValue(columnIndex, byte.class), byte.class);
    }
    
    /**
     * 实现中调用 {@code getByte}.
     */
    @Override
    public byte getByte(final String columnLabel) throws SQLException {
        return getByte(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public short getShort(final int columnIndex) throws SQLException {
        return (short) ResultSetUtils.convertValue(getValue(columnIndex, short.class), short.class);
    }
    
    /**
     * 实现中调用 {@code getShort}.
     */
    @Override
    public short getShort(final String columnLabel) throws SQLException {
        return getShort(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public int getInt(final int columnIndex) throws SQLException {
        return (int) ResultSetUtils.convertValue(getValue(columnIndex, int.class), int.class);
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
        return (long) ResultSetUtils.convertValue(getValue(columnIndex, long.class), long.class);
    }
    
    /**
     * 取得长整数.
     */
    @Override
    public long getLong(final String columnLabel) throws SQLException {
        return getLong(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public float getFloat(final int columnIndex) throws SQLException {
        return (float) ResultSetUtils.convertValue(getValue(columnIndex, float.class), float.class);
    }
    
    /**
     * 实现中调用 {@code getFloat}.
     */
    @Override
    public float getFloat(final String columnLabel) throws SQLException {
        return getFloat(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public double getDouble(final int columnIndex) throws SQLException {
        return (double) ResultSetUtils.convertValue(getValue(columnIndex, double.class), double.class);
    }
    
    /**
     * 实现中调用 {@code getDouble}.
     */
    @Override
    public double getDouble(final String columnLabel) throws SQLException {
        return getDouble(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public BigDecimal getBigDecimal(final int columnIndex, final int scale) throws SQLException {
        return (BigDecimal) ResultSetUtils.convertValue(getValue(columnIndex, BigDecimal.class), BigDecimal.class);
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
    public BigDecimal getBigDecimal(final int columnIndex) throws SQLException {
        return (BigDecimal) ResultSetUtils.convertValue(getValue(columnIndex, BigDecimal.class), BigDecimal.class);
    }
    
    /**
     * 实现中调用 {@code getBigDecimal}.
     */
    @Override
    public BigDecimal getBigDecimal(final String columnLabel) throws SQLException {
        return getBigDecimal(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public byte[] getBytes(final int columnIndex) throws SQLException {
        return (byte[]) ResultSetUtils.convertValue(getValue(columnIndex, byte[].class), byte[].class);
    }
    
    /**
     * 实现中调用 {@code getBytes}.
     */
    @Override
    public byte[] getBytes(final String columnLabel) throws SQLException {
        return getBytes(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public Date getDate(final int columnIndex) throws SQLException {
        return (Date) ResultSetUtils.convertValue(getValue(columnIndex, Date.class), Date.class);
    }
    
    /**
     * 实现中调用 {@code getDate}.
     */
    @Override
    public Date getDate(final String columnLabel) throws SQLException {
        return getDate(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 实现中调用 {@code convertValue}.
     */
    @Override
    public Date getDate(final int columnIndex, final Calendar cal) throws SQLException {
        return (Date) ResultSetUtils.convertValue(getCalendarValue(columnIndex), Date.class);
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
        return (Time) ResultSetUtils.convertValue(getValue(columnIndex, Time.class), Time.class);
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
        return (Time) ResultSetUtils.convertValue(getCalendarValue(columnIndex), Time.class);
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
        return (Timestamp) ResultSetUtils.convertValue(getValue(columnIndex, Timestamp.class), Timestamp.class);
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
        return (Timestamp) ResultSetUtils.convertValue(getCalendarValue(columnIndex), Timestamp.class);
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final String columnLabel, final Calendar cal) throws SQLException {
        return getTimestamp(getIndexFromColumnLabelAndIndexMap(columnLabel), cal);
    }
    
    /**
     * 取 {@code getInputStream} 的返回值作为本次调用结果.
     */
    @Override
    public InputStream getAsciiStream(final int columnIndex) throws SQLException {
        return getInputStream(ASCII);
    }
    
    /**
     * 实现中调用 {@code getAsciiStream}.
     */
    @Override
    public InputStream getAsciiStream(final String columnLabel) throws SQLException {
        return getAsciiStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取 {@code getInputStream} 的返回值作为本次调用结果.
     */
    @Override
    public InputStream getUnicodeStream(final int columnIndex) throws SQLException {
        return getInputStream(UNICODE);
    }
    
    /**
     * 实现中调用 {@code getUnicodeStream}.
     */
    @Override
    public InputStream getUnicodeStream(final String columnLabel) throws SQLException {
        return getUnicodeStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取 {@code getInputStream} 的返回值作为本次调用结果.
     */
    @Override
    public InputStream getBinaryStream(final int columnIndex) throws SQLException {
        return getInputStream(BINARY);
    }
    
    /**
     * 取得二进制流.
     */
    @Override
    public InputStream getBinaryStream(final String columnLabel) throws SQLException {
        return getBinaryStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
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
    
    /**
     * 返回JDBC 结果集元数据.
     */
    @Override
    public ResultSetMetaData getMetaData() {
        return resultSetMetaData;
    }
    
    /**
     * 取 {@code getValue} 的返回值作为本次调用结果.
     */
    @Override
    public Object getObject(final int columnIndex) throws SQLException {
        return getValue(columnIndex, Object.class);
    }
    
    /**
     * 取得对象.
     */
    @Override
    public Object getObject(final String columnLabel) throws SQLException {
        return getObject(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 取 {@code getIndexFromColumnLabelAndIndexMap} 的返回值作为本次调用结果.
     */
    @Override
    public int findColumn(final String columnLabel) throws SQLException {
        return getIndexFromColumnLabelAndIndexMap(columnLabel);
    }
    
    /**
     * 取得字符流.
     */
    @Override
    public Reader getCharacterStream(final int columnIndex) throws SQLException {
        return (Reader) getValue(columnIndex, Reader.class);
    }
    
    /**
     * 取得字符流.
     */
    @Override
    public Reader getCharacterStream(final String columnLabel) throws SQLException {
        return getCharacterStream(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    @Override
    public void setFetchDirection(final int direction) {
    }
    
    @Override
    public int getFetchDirection() {
        return FETCH_FORWARD;
    }
    
    @Override
    public void setFetchSize(final int rows) {
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getFetchSize() {
        return 0;
    }
    
    /**
     * 此实现的类型标识为 {@code TYPE_FORWARD_ONLY}.
     */
    @Override
    public int getType() {
        return TYPE_FORWARD_ONLY;
    }
    
    @Override
    public int getConcurrency() {
        return CONCUR_READ_ONLY;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public Statement getStatement() {
        return null;
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public Blob getBlob(final int columnIndex) throws SQLException {
        return (Blob) getValue(columnIndex, Blob.class);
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
        return (Clob) getValue(columnIndex, Clob.class);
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
        return (Array) getValue(columnIndex, Array.class);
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
        return (URL) getValue(columnIndex, URL.class);
    }
    
    /**
     * 取得URL.
     */
    @Override
    public URL getURL(final String columnLabel) throws SQLException {
        return getURL(getIndexFromColumnLabelAndIndexMap(columnLabel));
    }
    
    /**
     * 返回当前保存的 {@code closed}.
     */
    @Override
    public boolean isClosed() {
        return closed;
    }
    
    /**
     * 实现中调用 {@code getValue}.
     */
    @Override
    public SQLXML getSQLXML(final int columnIndex) throws SQLException {
        return (SQLXML) getValue(columnIndex, SQLXML.class);
    }
    
    /**
     * 实现中调用 {@code getSQLXML}.
     */
    @Override
    public SQLXML getSQLXML(final String columnLabel) throws SQLException {
        return getSQLXML(getIndexFromColumnLabelAndIndexMap(columnLabel));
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
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     *
     * @param columnLabel 结果列标签
     * @return 索引来源于结果列标签和索引映射
     * @throws SQLException 处理过程中抛出此异常
     */
    private Integer getIndexFromColumnLabelAndIndexMap(final String columnLabel) throws SQLException {
        Integer result = columnLabelAndIndexes.get(columnLabel);
        ShardingSpherePreconditions.checkNotNull(result, () -> new SQLFeatureNotSupportedException(String.format("can not get index from column label `%s`", columnLabel)));
        return result;
    }
    
    /**
     * 取得值.
     *
     * @param columnIndex 列下标
     * @param type 类型
     * @return 值
     * @throws SQLException 处理过程中抛出此异常
     */
    private Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        ShardingSpherePreconditions.checkNotContains(INVALID_FEDERATION_TYPES, type, () -> new SQLFeatureNotSupportedException(String.format("Get value from `%s`", type.getName())));
        Object result = currentRows[columnIndex - 1];
        wasNull = null == result;
        return null == columnTypeConverter ? result : columnTypeConverter.convertColumnValue(result);
    }
    
    private Object getCalendarValue(final int columnIndex) {
        // TODO implement with calendar
        Object result = currentRows[columnIndex - 1];
        wasNull = null == result;
        return result;
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     *
     * @param type 类型
     * @return {@code InputStream} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     * @throws SQLFeatureNotSupportedException 命中方法体中的异常分支
     */
    private InputStream getInputStream(final String type) throws SQLException {
        throw new SQLFeatureNotSupportedException(String.format("Get input stream from `%s`", type));
    }
}

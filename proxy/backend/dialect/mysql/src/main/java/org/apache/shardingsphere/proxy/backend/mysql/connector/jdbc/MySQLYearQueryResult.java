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

package org.apache.shardingsphere.proxy.backend.mysql.connector.jdbc;

import org.apache.shardingsphere.database.connector.core.resultset.ResultSetMapper;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResultMetaData;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.metadata.JDBCQueryResultMetaData;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.stream.JDBCStreamQueryResult;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.raw.type.RawMemoryQueryResult;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.type.memory.row.MemoryQueryResultDataRow;

import java.io.InputStream;
import java.io.Reader;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 由 {@link MySQLJdbcQueryResultFactory#create} 构造。调用方可通过 {@link QueryResult} 的契约使用该实现。
 * MySQL query result retaining native YEAR integers for Proxy merging and responses.
 */
@HighFrequencyInvocation
public final class MySQLYearQueryResult implements QueryResult {
    
    private final ResultSet resultSet;
    
    private final boolean streaming;
    
    private final BitSet yearColumnIndexes;
    
    private final QueryResult queryResult;
    
    /**
     * 由 {@code createQueryResult(storageType)} 初始化 {@code queryResult}.
     *
     * @param resultSet JDBC 结果集
     * @param connectionMode 连接模式
     * @param storageType 存储类型
     * @param yearColumnIndexes year column indexes
     * @throws SQLException 处理过程中抛出此异常
     */
    MySQLYearQueryResult(final ResultSet resultSet, final ConnectionMode connectionMode, final DatabaseType storageType, final BitSet yearColumnIndexes) throws SQLException {
        this.resultSet = resultSet;
        streaming = ConnectionMode.MEMORY_STRICTLY == connectionMode;
        this.yearColumnIndexes = yearColumnIndexes;
        queryResult = createQueryResult(storageType);
    }
    
    /**
     * 创建单个查询结果.构造过程使用 {@link JDBCStreamQueryResult}.
     *
     * @param storageType 存储类型
     * @return 物理查询结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private QueryResult createQueryResult(final DatabaseType storageType) throws SQLException {
        if (streaming) {
            return new JDBCStreamQueryResult(resultSet, storageType, true);
        }
        QueryResultMetaData metaData = new JDBCQueryResultMetaData(resultSet.getMetaData());
        return new RawMemoryQueryResult(metaData, loadRows(metaData.getColumnCount(), storageType));
    }
    
    /**
     * 满足 {@code !resultSet.next()}时返回 {@code result}.
     *
     * @param columnCount 列数量
     * @param storageType 存储类型
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<MemoryQueryResultDataRow> loadRows(final int columnCount, final DatabaseType storageType) throws SQLException {
        List<MemoryQueryResultDataRow> result = new LinkedList<>();
        if (!resultSet.next()) {
            return result;
        }
        ResultSetMapper resultSetMapper = new ResultSetMapper(storageType);
        do {
            result.add(loadRow(columnCount, resultSetMapper));
        } while (resultSet.next());
        return result;
    }
    
    /**
     * 加载行.
     *
     * @param columnCount 列数量
     * @param resultSetMapper result set mapper
     * @return {@code MemoryQueryResultDataRow} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private MemoryQueryResultDataRow loadRow(final int columnCount, final ResultSetMapper resultSetMapper) throws SQLException {
        List<Object> rowData = new ArrayList<>(columnCount);
        for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
            Object value = isYearColumn(columnIndex) ? resultSet.getInt(columnIndex) : resultSetMapper.load(resultSet, columnIndex);
            rowData.add(resultSet.wasNull() ? null : value);
        }
        return new MemoryQueryResultDataRow(rowData);
    }
    
    /**
     * 取 {@code yearColumnIndexes.get} 的返回值作为本次调用结果。
     * Judge whether a column retains its native YEAR integer.
     *
     * @param columnIndex 列下标 (one-based column index)
     * @return whether the column retains its native YEAR integer
     */
    public boolean isYearColumn(final int columnIndex) {
        return yearColumnIndexes.get(columnIndex);
    }
    
    /**
     * 取 {@code queryResult.next} 的返回值作为本次调用结果.
     *
     * @see QueryResult#next
     */
    @Override
    public boolean next() throws SQLException {
        return queryResult.next();
    }
    
    /**
     * 取得值.
     *
     * @see QueryResult#getValue
     */
    @Override
    public Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        if (streaming && Object.class == type && isYearColumn(columnIndex)) {
            int result = resultSet.getInt(columnIndex);
            return resultSet.wasNull() ? null : result;
        }
        return queryResult.getValue(columnIndex, type);
    }
    
    /**
     * 取 {@code queryResult.getCalendarValue} 的返回值作为本次调用结果.
     *
     * @see QueryResult#getCalendarValue
     */
    @Override
    public Object getCalendarValue(final int columnIndex, final Class<?> type, @SuppressWarnings("UseOfObsoleteDateTimeApi") final Calendar calendar) throws SQLException {
        return queryResult.getCalendarValue(columnIndex, type, calendar);
    }
    
    /**
     * 取 {@code queryResult.getInputStream} 的返回值作为本次调用结果.
     *
     * @see QueryResult#getInputStream
     */
    @Override
    public InputStream getInputStream(final int columnIndex, final String type) throws SQLException {
        return queryResult.getInputStream(columnIndex, type);
    }
    
    /**
     * 取 {@code queryResult.getCharacterStream} 的返回值作为本次调用结果.
     *
     * @see QueryResult#getCharacterStream
     */
    @Override
    public Reader getCharacterStream(final int columnIndex) throws SQLException {
        return queryResult.getCharacterStream(columnIndex);
    }
    
    /**
     * 取 {@code queryResult.wasNull} 的返回值作为本次调用结果.
     *
     * @see QueryResult#wasNull
     */
    @Override
    public boolean wasNull() throws SQLException {
        return queryResult.wasNull();
    }
    
    /**
     * 取 {@code queryResult.getMetaData} 的返回值作为本次调用结果.
     *
     * @see QueryResult#getMetaData
     */
    @Override
    public QueryResultMetaData getMetaData() {
        return queryResult.getMetaData();
    }
    
    /**
     * 取 {@code Optional.of} 的返回值作为本次调用结果.
     *
     * @see QueryResult#getJDBCResultSet
     */
    @Override
    public Optional<ResultSet> getJDBCResultSet() {
        return Optional.of(resultSet);
    }
    
    /**
     * 将调用交给 {@code queryResult.close}.
     */
    @Override
    public void close() throws Exception {
        queryResult.close();
    }
}

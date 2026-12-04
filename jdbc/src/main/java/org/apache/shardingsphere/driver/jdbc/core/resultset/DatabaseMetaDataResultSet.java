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

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.EqualsAndHashCode;
import org.apache.shardingsphere.driver.exception.ResultSetClosedException;
import org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedDatabaseMetaDataResultSet;
import org.apache.shardingsphere.infra.exception.kernel.syntax.ColumnIndexOutOfRangeException;
import org.apache.shardingsphere.infra.exception.kernel.syntax.ColumnLabelNotFoundException;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.util.ResultSetUtils;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.driver.jdbc.core.datasource.metadata.ShardingSphereDatabaseMetaData#createDatabaseMetaDataResultSet} 构造。调用方可通过
 * {@link AbstractUnsupportedDatabaseMetaDataResultSet} 的契约使用该实现。
 * Database meta data result set.
 */
public final class DatabaseMetaDataResultSet extends AbstractUnsupportedDatabaseMetaDataResultSet {
    
    private static final String TABLE_NAME = "TABLE_NAME";
    
    private static final String INDEX_NAME = "INDEX_NAME";
    
    private final int type;
    
    private final int concurrency;
    
    private final Collection<ShardingSphereRule> rules;
    
    private final ResultSetMetaData resultSetMetaData;
    
    private final Map<String, Integer> columnLabelIndexMap;
    
    private final Iterator<DatabaseMetaDataObject> databaseMetaDataObjectIterator;
    
    private final ResultSet resultSet;
    
    private volatile boolean closed;
    
    private DatabaseMetaDataObject currentDatabaseMetaDataObject;
    
    /**
     * 由 {@code resultSet.getType()} 初始化 {@code type}.
     *
     * @param resultSet JDBC 结果集
     * @param rules 本次处理的规则集合
     * @throws SQLException 处理过程中抛出此异常
     */
    public DatabaseMetaDataResultSet(final ResultSet resultSet, final Collection<ShardingSphereRule> rules) throws SQLException {
        this.resultSet = resultSet;
        this.rules = rules;
        type = resultSet.getType();
        concurrency = resultSet.getConcurrency();
        resultSetMetaData = resultSet.getMetaData();
        columnLabelIndexMap = initIndexMap();
        databaseMetaDataObjectIterator = initIterator(resultSet);
    }
    
    /**
     * 初始化索引映射.
     *
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private Map<String, Integer> initIndexMap() throws SQLException {
        Map<String, Integer> result = new CaseInsensitiveMap<>();
        for (int i = 1; i <= resultSetMetaData.getColumnCount(); i++) {
            result.put(resultSetMetaData.getColumnLabel(i), i);
        }
        return result;
    }
    
    /**
     * 初始化迭代器.
     *
     * @param resultSet JDBC 结果集
     * @return {@code Iterator<DatabaseMetaDataObject>} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private Iterator<DatabaseMetaDataObject> initIterator(final ResultSet resultSet) throws SQLException {
        Collection<DatabaseMetaDataObject> result = new LinkedList<>();
        Collection<DatabaseMetaDataObject> removeDuplicationSet = new HashSet<>();
        int tableNameColumnIndex = columnLabelIndexMap.getOrDefault(TABLE_NAME, -1);
        int indexNameColumnIndex = columnLabelIndexMap.getOrDefault(INDEX_NAME, -1);
        while (resultSet.next()) {
            DatabaseMetaDataObject databaseMetaDataObject = generateDatabaseMetaDataObject(tableNameColumnIndex, indexNameColumnIndex, resultSet);
            if (!removeDuplicationSet.contains(databaseMetaDataObject)) {
                result.add(databaseMetaDataObject);
                removeDuplicationSet.add(databaseMetaDataObject);
            }
        }
        return result.iterator();
    }
    
    /**
     * 生成数据库元数据对象.
     *
     * @param tableNameColumnIndex 表名列下标
     * @param indexNameColumnIndex 索引名称列下标
     * @param resultSet JDBC 结果集
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private DatabaseMetaDataObject generateDatabaseMetaDataObject(final int tableNameColumnIndex, final int indexNameColumnIndex, final ResultSet resultSet) throws SQLException {
        DatabaseMetaDataObject result = new DatabaseMetaDataObject(resultSetMetaData.getColumnCount());
        Optional<DataNodeRuleAttribute> ruleAttribute = findDataNodeRuleAttribute();
        for (int i = 1; i <= columnLabelIndexMap.size(); i++) {
            if (tableNameColumnIndex == i) {
                String tableName = resultSet.getString(i);
                Optional<String> logicTableName = ruleAttribute.isPresent() ? ruleAttribute.get().findLogicTableByActualTable(tableName) : Optional.empty();
                result.addObject(logicTableName.orElse(tableName));
            } else if (indexNameColumnIndex == i) {
                String tableName = resultSet.getString(tableNameColumnIndex);
                String indexName = resultSet.getString(i);
                result.addObject(null != indexName && indexName.endsWith(tableName) ? indexName.substring(0, indexName.length() - tableName.length() - 1) : indexName);
            } else {
                result.addObject(resultSet.getObject(i));
            }
        }
        return result;
    }
    
    /**
     * 查找实际数据节点规则属性.
     *
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<DataNodeRuleAttribute> findDataNodeRuleAttribute() {
        for (ShardingSphereRule each : rules) {
            Optional<DataNodeRuleAttribute> ruleAttribute = each.getAttributes().findAttribute(DataNodeRuleAttribute.class);
            if (ruleAttribute.isPresent()) {
                return ruleAttribute;
            }
        }
        return Optional.empty();
    }
    
    /**
     * 推进结果游标，返回是否存在下一行.
     */
    @Override
    public boolean next() throws SQLException {
        checkClosed();
        if (databaseMetaDataObjectIterator.hasNext()) {
            currentDatabaseMetaDataObject = databaseMetaDataObjectIterator.next();
            return true;
        }
        return false;
    }
    
    @Override
    public void close() throws SQLException {
        checkClosed();
        closed = true;
    }
    
    @Override
    public boolean wasNull() throws SQLException {
        checkClosed();
        return false;
    }
    
    /**
     * 取 {@code getBigDecimal} 的返回值作为本次调用结果.
     */
    @Override
    public BigDecimal getBigDecimal(final int columnIndex, final int scale) throws SQLException {
        return getBigDecimal(columnIndex, true, scale);
    }
    
    /**
     * 实现中调用 {@code getBigDecimal}.
     */
    @Override
    public BigDecimal getBigDecimal(final String columnLabel, final int scale) throws SQLException {
        return getBigDecimal(findColumn(columnLabel), scale);
    }
    
    /**
     * 取 {@code getBigDecimal} 的返回值作为本次调用结果.
     */
    @Override
    public BigDecimal getBigDecimal(final int columnIndex) throws SQLException {
        return getBigDecimal(columnIndex, false, 0);
    }
    
    private BigDecimal getBigDecimal(final int columnIndex, final boolean needScale, final int scale) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (BigDecimal) ResultSetUtils.convertBigDecimalValue(currentDatabaseMetaDataObject.getObject(columnIndex), needScale, scale);
    }
    
    /**
     * 实现中调用 {@code getBigDecimal}.
     */
    @Override
    public BigDecimal getBigDecimal(final String columnLabel) throws SQLException {
        return getBigDecimal(findColumn(columnLabel));
    }
    
    /**
     * 取 {@code resultSet.getStatement} 的返回值作为本次调用结果.
     */
    @Override
    public Statement getStatement() throws SQLException {
        return resultSet.getStatement();
    }
    
    /**
     * 取得字符串.
     */
    @Override
    public String getString(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (String) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), String.class);
    }
    
    /**
     * 取得字符串.
     */
    @Override
    public String getString(final String columnLabel) throws SQLException {
        return getString(findColumn(columnLabel));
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
     * 取得布尔值.
     */
    @Override
    public boolean getBoolean(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (boolean) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), boolean.class);
    }
    
    /**
     * 取得布尔值.
     */
    @Override
    public boolean getBoolean(final String columnLabel) throws SQLException {
        return getBoolean(findColumn(columnLabel));
    }
    
    @Override
    public byte getByte(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (byte) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), byte.class);
    }
    
    /**
     * 实现中调用 {@code getByte}.
     */
    @Override
    public byte getByte(final String columnLabel) throws SQLException {
        return getByte(findColumn(columnLabel));
    }
    
    @Override
    public short getShort(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (short) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), short.class);
    }
    
    /**
     * 实现中调用 {@code getShort}.
     */
    @Override
    public short getShort(final String columnLabel) throws SQLException {
        return getShort(findColumn(columnLabel));
    }
    
    @Override
    public int getInt(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (int) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), int.class);
    }
    
    /**
     * 实现中调用 {@code getInt}.
     */
    @Override
    public int getInt(final String columnLabel) throws SQLException {
        return getInt(findColumn(columnLabel));
    }
    
    /**
     * 取得长整数.
     */
    @Override
    public long getLong(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (long) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), long.class);
    }
    
    /**
     * 取得长整数.
     */
    @Override
    public long getLong(final String columnLabel) throws SQLException {
        return getLong(findColumn(columnLabel));
    }
    
    @Override
    public float getFloat(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (float) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), float.class);
    }
    
    /**
     * 实现中调用 {@code getFloat}.
     */
    @Override
    public float getFloat(final String columnLabel) throws SQLException {
        return getFloat(findColumn(columnLabel));
    }
    
    @Override
    public double getDouble(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (double) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), double.class);
    }
    
    /**
     * 实现中调用 {@code getDouble}.
     */
    @Override
    public double getDouble(final String columnLabel) throws SQLException {
        return getDouble(findColumn(columnLabel));
    }
    
    @Override
    public byte[] getBytes(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (byte[]) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), byte[].class);
    }
    
    /**
     * 实现中调用 {@code getBytes}.
     */
    @Override
    public byte[] getBytes(final String columnLabel) throws SQLException {
        return getBytes(findColumn(columnLabel));
    }
    
    @Override
    public Date getDate(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (Date) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), Date.class);
    }
    
    /**
     * 实现中调用 {@code getDate}.
     */
    @Override
    public Date getDate(final String columnLabel) throws SQLException {
        return getDate(findColumn(columnLabel));
    }
    
    /**
     * 取得时间.
     */
    @Override
    public Time getTime(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (Time) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), Time.class);
    }
    
    /**
     * 取得时间.
     */
    @Override
    public Time getTime(final String columnLabel) throws SQLException {
        return getTime(findColumn(columnLabel));
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (Timestamp) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), Timestamp.class);
    }
    
    /**
     * 取得时间戳.
     */
    @Override
    public Timestamp getTimestamp(final String columnLabel) throws SQLException {
        return getTimestamp(findColumn(columnLabel));
    }
    
    /**
     * 取得URL.
     */
    @Override
    public URL getURL(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return (URL) ResultSetUtils.convertValue(currentDatabaseMetaDataObject.getObject(columnIndex), URL.class);
    }
    
    /**
     * 取得URL.
     */
    @Override
    public URL getURL(final String columnLabel) throws SQLException {
        return getURL(findColumn(columnLabel));
    }
    
    /**
     * 取得元数据.
     */
    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
        checkClosed();
        return resultSetMetaData;
    }
    
    /**
     * 取得对象.
     */
    @Override
    public Object getObject(final int columnIndex) throws SQLException {
        checkClosed();
        checkColumnIndex(columnIndex);
        return currentDatabaseMetaDataObject.getObject(columnIndex);
    }
    
    /**
     * 取得对象.
     */
    @Override
    public Object getObject(final String columnLabel) throws SQLException {
        return getObject(findColumn(columnLabel));
    }
    
    /**
     * 查找列.
     */
    @Override
    public int findColumn(final String columnLabel) throws SQLException {
        checkClosed();
        if (!columnLabelIndexMap.containsKey(columnLabel)) {
            throw new ColumnLabelNotFoundException(columnLabel).toSQLException();
        }
        return columnLabelIndexMap.get(columnLabel);
    }
    
    /**
     * 以 {@code type} 作为对外的类型标识.
     */
    @Override
    public int getType() throws SQLException {
        checkClosed();
        return type;
    }
    
    @Override
    public int getConcurrency() throws SQLException {
        checkClosed();
        return concurrency;
    }
    
    /**
     * 将调用交给 {@code resultSet.setFetchDirection}.
     */
    @Override
    public void setFetchDirection(final int direction) throws SQLException {
        resultSet.setFetchDirection(direction);
    }
    
    /**
     * 取 {@code resultSet.getFetchDirection} 的返回值作为本次调用结果.
     */
    @Override
    public int getFetchDirection() throws SQLException {
        return resultSet.getFetchDirection();
    }
    
    /**
     * 取 {@code resultSet.getFetchSize} 的返回值作为本次调用结果.
     */
    @Override
    public int getFetchSize() throws SQLException {
        return resultSet.getFetchSize();
    }
    
    /**
     * 将调用交给 {@code resultSet.setFetchSize}.
     */
    @Override
    public void setFetchSize(final int rows) throws SQLException {
        resultSet.setFetchSize(rows);
    }
    
    /**
     * 返回当前保存的 {@code closed}.
     */
    @Override
    public boolean isClosed() {
        return closed;
    }
    
    /**
     * 异常分支抛出 {@code ResultSetClosedException}.
     *
     * @throws SQLException 处理过程中抛出此异常
     */
    private void checkClosed() throws SQLException {
        if (closed) {
            throw new ResultSetClosedException().toSQLException();
        }
    }
    
    /**
     * 检查列下标.
     *
     * @param columnIndex 列下标
     * @throws SQLException 处理过程中抛出此异常
     */
    private void checkColumnIndex(final int columnIndex) throws SQLException {
        if (columnIndex < 1 || columnIndex > resultSetMetaData.getColumnCount()) {
            throw new ColumnIndexOutOfRangeException(columnIndex).toSQLException();
        }
    }
    
    /**
     * JDBC 驱动中的{@code DatabaseMetaDataObject}，保存{@code objects}.
     */
    @EqualsAndHashCode
    private static final class DatabaseMetaDataObject {
        
        private final List<Object> objects;
        
        /**
         * 由 {@code new ArrayList<>(columnCount)} 初始化 {@code objects}.
         *
         * @param columnCount 列数量
         */
        private DatabaseMetaDataObject(final int columnCount) {
            objects = new ArrayList<>(columnCount);
        }
        
        /**
         * 将调用交给 {@code objects.add}.
         *
         * @param object 对象
         */
        public void addObject(final Object object) {
            objects.add(object);
        }
        
        /**
         * 取 {@code objects.get} 的返回值作为本次调用结果.
         *
         * @param index 下标
         * @return 对象
         */
        public Object getObject(final int index) {
            return objects.get(index - 1);
        }
    }
}

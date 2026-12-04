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

package org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.raw.metadata;

import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResultMetaData;

import java.sql.ResultSetMetaData;
import java.util.List;

/**
 * 物理 SQL 执行中的{@code RawQueryResultMetaData}，保存列集合、{@code resultSetMetaData}。
 * Raw query result meta data.
 */
public final class RawQueryResultMetaData implements QueryResultMetaData {
    
    private final List<RawQueryResultColumnMetaData> columns;
    
    private final ResultSetMetaData resultSetMetaData;
    
    /**
     * 初始化 {@code resultSetMetaData}，由 {@code RawResultSetMetaData} 承担该对象内的相应职责.
     *
     * @param columns 列集合
     */
    public RawQueryResultMetaData(final List<RawQueryResultColumnMetaData> columns) {
        this.columns = columns;
        resultSetMetaData = new RawResultSetMetaData(columns);
    }
    
    /**
     * 委托给 {@code columns.size} 并返回其结果.
     *
     * @see QueryResultMetaData#getColumnCount
     */
    @Override
    public int getColumnCount() {
        return columns.size();
    }
    
    /**
     * 取得表名.
     *
     * @see QueryResultMetaData#getTableName
     */
    @Override
    public String getTableName(final int columnIndex) {
        return columns.get(columnIndex - 1).getTableName();
    }
    
    /**
     * 取得列名.
     *
     * @see QueryResultMetaData#getColumnName
     */
    @Override
    public String getColumnName(final int columnIndex) {
        return columns.get(columnIndex - 1).getName();
    }
    
    /**
     * 取得结果列标签.
     *
     * @see QueryResultMetaData#getColumnLabel
     */
    @Override
    public String getColumnLabel(final int columnIndex) {
        return columns.get(columnIndex - 1).getLabel();
    }
    
    /**
     * 取得列类型.
     *
     * @see QueryResultMetaData#getColumnType
     */
    @Override
    public int getColumnType(final int columnIndex) {
        return columns.get(columnIndex - 1).getType();
    }
    
    /**
     * 取得列类型名称.
     *
     * @see QueryResultMetaData#getColumnTypeName
     */
    @Override
    public String getColumnTypeName(final int columnIndex) {
        return columns.get(columnIndex - 1).getTypeName();
    }
    
    /**
     * 取得列长度.
     *
     * @see QueryResultMetaData#getColumnLength
     */
    @Override
    public int getColumnLength(final int columnIndex) {
        return columns.get(columnIndex - 1).getLength();
    }
    
    /**
     * 此方法实现 {@link QueryResultMetaData#getDecimals} 定义的契约.
     */
    @Override
    public int getDecimals(final int columnIndex) {
        return columns.get(columnIndex - 1).getDecimals();
    }
    
    /**
     * 此方法实现 {@link QueryResultMetaData#isSigned} 定义的契约.
     */
    @Override
    public boolean isSigned(final int columnIndex) {
        return columns.get(columnIndex - 1).isSigned();
    }
    
    /**
     * 此方法实现 {@link QueryResultMetaData#isNotNull} 定义的契约.
     */
    @Override
    public boolean isNotNull(final int columnIndex) {
        return columns.get(columnIndex - 1).isNotNull();
    }
    
    /**
     * 此方法实现 {@link QueryResultMetaData#isAutoIncrement} 定义的契约.
     */
    @Override
    public boolean isAutoIncrement(final int columnIndex) {
        return columns.get(columnIndex - 1).isAutoIncrement();
    }
    
    /**
     * 返回JDBC 结果集元数据.
     *
     * @see QueryResultMetaData#getResultSetMetaData
     */
    @Override
    public ResultSetMetaData getResultSetMetaData() {
        return resultSetMetaData;
    }
}

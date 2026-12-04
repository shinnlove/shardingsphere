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

package org.apache.shardingsphere.infra.executor.sql.execute.result.query;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;

/**
 * 定义 物理 SQL 执行中的扩展契约。可从实现 {@link org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.raw.metadata.RawQueryResultMetaData} 进入具体处理。
 * Query result meta data.
 */
public interface QueryResultMetaData {
    
    /**
     * 返回列的数量。
     * Get column count.
     *
     * @return column count
     * @throws SQLException SQL exception
     */
    int getColumnCount() throws SQLException;
    
    /**
     * 取得表名。
     * Get table name.
     *
     * @param columnIndex 列下标 (column index)
     * @return table name
     * @throws SQLException SQL exception
     */
    String getTableName(int columnIndex) throws SQLException;
    
    /**
     * 取得列名。
     * Get column name.
     *
     * @param columnIndex 列下标 (column index)
     * @return column name
     * @throws SQLException SQL exception
     */
    String getColumnName(int columnIndex) throws SQLException;
    
    /**
     * 取得结果列标签。
     * Get column label.
     *
     * @param columnIndex 列下标 (column index)
     * @return column label
     * @throws SQLException SQL exception
     */
    String getColumnLabel(int columnIndex) throws SQLException;
    
    /**
     * 取得列类型。
     * Get column type.
     *
     * @param columnIndex 列下标 (column index)
     * @return column type
     * @throws SQLException SQL exception
     */
    int getColumnType(int columnIndex) throws SQLException;
    
    /**
     * 取得列类型名称。
     * Get column type name.
     *
     * @param columnIndex 列下标 (column index)
     * @return column type name
     * @throws SQLException SQL exception
     */
    String getColumnTypeName(int columnIndex) throws SQLException;
    
    /**
     * 取得列长度。
     * Get column length.
     *
     * @param columnIndex 列下标 (column index)
     * @return column length
     * @throws SQLException SQL exception
     */
    int getColumnLength(int columnIndex) throws SQLException;
    
    /**
     * Get decimals.
     *
     * @param columnIndex column index
     * @return decimals
     * @throws SQLException SQL exception
     */
    int getDecimals(int columnIndex) throws SQLException;
    
    /**
     * Is signed.
     *
     * @param columnIndex column index
     * @return signed or not
     * @throws SQLException SQL exception
     */
    boolean isSigned(int columnIndex) throws SQLException;
    
    /**
     * Is not null.
     *
     * @param columnIndex column index
     * @return not null or null
     * @throws SQLException SQL exception
     */
    boolean isNotNull(int columnIndex) throws SQLException;
    
    /**
     * Is auto increment.
     *
     * @param columnIndex column index
     * @return auto increment or not
     * @throws SQLException SQL exception
     */
    boolean isAutoIncrement(int columnIndex) throws SQLException;
    
    /**
     * 取得JDBC 结果集元数据。
     * Get result set meta data.
     *
     * @return result set meta data
     * @throws SQLException SQL exception
     */
    ResultSetMetaData getResultSetMetaData() throws SQLException;
}

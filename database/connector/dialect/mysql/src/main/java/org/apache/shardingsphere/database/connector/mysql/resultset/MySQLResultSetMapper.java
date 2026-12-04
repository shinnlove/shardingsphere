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

package org.apache.shardingsphere.database.connector.mysql.resultset;

import org.apache.shardingsphere.database.connector.core.resultset.DialectResultSetMapper;
import org.apache.shardingsphere.database.connector.core.resultset.ResultSetTimeValueReader;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * 通过 {@link DialectResultSetMapper} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * Result set mapper of MySQL.
 */
public final class MySQLResultSetMapper implements DialectResultSetMapper {
    
    private static final String YEAR_DATA_TYPE = "YEAR";
    
    /**
     * 取 {@code resultSet.getInt} 的返回值作为本次调用结果.
     *
     * @see DialectResultSetMapper#getSmallintValue
     */
    @Override
    public Object getSmallintValue(final ResultSet resultSet, final int columnIndex) throws SQLException {
        return resultSet.getInt(columnIndex);
    }
    
    /**
     * 此方法实现 {@link DialectResultSetMapper#getDateValue} 定义的契约.
     */
    @Override
    public Object getDateValue(final ResultSet resultSet, final int columnIndex) throws SQLException {
        if (isYearDataType(resultSet.getMetaData().getColumnTypeName(columnIndex))) {
            return resultSet.wasNull() ? null : resultSet.getObject(columnIndex);
        }
        return resultSet.getDate(columnIndex);
    }
    
    /**
     * 取 {@code YEAR_DATA_TYPE.equalsIgnoreCase} 的返回值作为本次调用结果.
     *
     * @param columnDataTypeName 列数据类型名称
     * @return 条件满足时返回 true
     */
    private static boolean isYearDataType(final String columnDataTypeName) {
        return YEAR_DATA_TYPE.equalsIgnoreCase(columnDataTypeName);
    }
    
    /**
     * 此方法实现 {@link DialectResultSetMapper#createTimeValueReader} 定义的契约.
     */
    @Override
    @HighFrequencyInvocation
    public Optional<ResultSetTimeValueReader> createTimeValueReader() {
        return Optional.of(new MySQLTimeValueReader());
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}

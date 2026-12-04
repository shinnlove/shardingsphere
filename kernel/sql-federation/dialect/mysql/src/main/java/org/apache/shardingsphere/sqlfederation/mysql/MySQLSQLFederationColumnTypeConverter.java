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

package org.apache.shardingsphere.sqlfederation.mysql;

import org.apache.calcite.sql.type.SqlTypeName;
import org.apache.shardingsphere.sqlfederation.resultset.converter.DialectSQLFederationColumnTypeConverter;

import java.util.Optional;

/**
 * 通过 {@link DialectSQLFederationColumnTypeConverter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * SQL federation column type converter for MySQL.
 */
public final class MySQLSQLFederationColumnTypeConverter implements DialectSQLFederationColumnTypeConverter {
    
    /**
     * 转换列值.
     *
     * @see DialectSQLFederationColumnTypeConverter#convertColumnValue
     */
    @Override
    public Object convertColumnValue(final Object columnValue) {
        if (columnValue instanceof Boolean) {
            return (Boolean) columnValue ? 1 : 0;
        }
        return columnValue;
    }
    
    /**
     * 转换列类型.
     *
     * @see DialectSQLFederationColumnTypeConverter#convertColumnType
     */
    @Override
    public int convertColumnType(final SqlTypeName sqlTypeName) {
        int result = sqlTypeName.getJdbcOrdinal();
        if (SqlTypeName.BOOLEAN.getJdbcOrdinal() == result || SqlTypeName.ANY.getJdbcOrdinal() == result) {
            return SqlTypeName.VARCHAR.getJdbcOrdinal();
        }
        return result;
    }
    
    /**
     * 转换列值类型.
     *
     * @see DialectSQLFederationColumnTypeConverter#convertColumnValueClass
     */
    @Override
    public Optional<Class<?>> convertColumnValueClass(final SqlTypeName sqlTypeName) {
        return SqlTypeName.BOOLEAN == sqlTypeName ? Optional.of(Integer.class) : Optional.empty();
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

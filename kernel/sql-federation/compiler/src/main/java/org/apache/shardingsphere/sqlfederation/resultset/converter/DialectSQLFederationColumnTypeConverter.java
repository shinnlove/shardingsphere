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

package org.apache.shardingsphere.sqlfederation.resultset.converter;

import org.apache.calcite.sql.type.SqlTypeName;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;

import java.util.Optional;

/**
 * 继承 {@link DatabaseTypedSPI}，声明更具体的接口契约。
 * Dialect SQL federation column type converter.
 */
@SingletonSPI
public interface DialectSQLFederationColumnTypeConverter extends DatabaseTypedSPI {
    
    /**
     * 转换列值。
     * Convert column value.
     *
     * @param columnValue 列值 (column value)
     * @return converted column value
     */
    Object convertColumnValue(Object columnValue);
    
    /**
     * 转换列类型。
     * Convert column type.
     *
     * @param sqlTypeName SQL类型名称 (column type)
     * @return converted column type
     */
    int convertColumnType(SqlTypeName sqlTypeName);
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果。
     * Convert column value class.
     *
     * @param sqlTypeName SQL类型名称 (original SQL type name)
     * @return actual Java class of the converted value
     */
    default Optional<Class<?>> convertColumnValueClass(final SqlTypeName sqlTypeName) {
        return Optional.empty();
    }
}

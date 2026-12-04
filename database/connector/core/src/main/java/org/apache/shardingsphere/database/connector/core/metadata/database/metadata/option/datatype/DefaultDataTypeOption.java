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

package org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype;

import java.sql.Types;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData#getDataTypeOption} 构造。调用方可通过 {@link DialectDataTypeOption} 的契约使用该实现。
 * Default data type option.
 */
public final class DefaultDataTypeOption implements DialectDataTypeOption {
    
    /**
     * 取 {@code Collections.emptyMap} 的返回值作为本次调用结果.
     *
     * @see DialectDataTypeOption#getExtraDataTypes
     */
    @Override
    public Map<String, Integer> getExtraDataTypes() {
        return Collections.emptyMap();
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see DialectDataTypeOption#findExtraSQLTypeClass
     */
    @Override
    public Optional<Class<?>> findExtraSQLTypeClass(final int dataType, final boolean unsigned) {
        return Optional.empty();
    }
    
    /**
     * 此方法实现 {@link DialectDataTypeOption#isIntegerDataType} 定义的契约.
     */
    @Override
    public boolean isIntegerDataType(final int sqlType) {
        switch (sqlType) {
            case Types.INTEGER:
            case Types.BIGINT:
            case Types.SMALLINT:
            case Types.TINYINT:
                return true;
            default:
                return false;
        }
    }
    
    /**
     * 此方法实现 {@link DialectDataTypeOption#isStringDataType} 定义的契约.
     */
    @Override
    public boolean isStringDataType(final int sqlType) {
        switch (sqlType) {
            case Types.CHAR:
            case Types.VARCHAR:
            case Types.LONGVARCHAR:
            case Types.NCHAR:
            case Types.NVARCHAR:
            case Types.LONGNVARCHAR:
            case Types.CLOB:
            case Types.NCLOB:
                return true;
            default:
                return false;
        }
    }
    
    /**
     * 最终按 {@code null != dataTypeName && dataTypeName.endsWith("BLOB")} 判断.
     *
     * @see DialectDataTypeOption#isBinaryDataType
     */
    @Override
    public boolean isBinaryDataType(final int sqlType, final String dataTypeName) {
        switch (sqlType) {
            case Types.BINARY:
            case Types.VARBINARY:
            case Types.LONGVARBINARY:
                return true;
            default:
                break;
        }
        return null != dataTypeName && dataTypeName.endsWith("BLOB");
    }
}

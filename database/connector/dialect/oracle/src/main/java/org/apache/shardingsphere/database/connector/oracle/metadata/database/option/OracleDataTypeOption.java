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

package org.apache.shardingsphere.database.connector.oracle.metadata.database.option;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DefaultDataTypeOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DialectDataTypeOption;

import java.sql.Types;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.oracle.metadata.database.OracleDatabaseMetaData#getDataTypeOption} 构造。调用方可通过 {@link DialectDataTypeOption} 的契约使用该实现。
 * Data type option for Oracle.
 */
public final class OracleDataTypeOption implements DialectDataTypeOption {
    
    private static final Map<String, Integer> EXTRA_DATA_TYPES;
    
    private static final int BINARY_FLOAT = 100;
    
    private static final int BINARY_DOUBLE = 101;
    
    private final DialectDataTypeOption delegate = new DefaultDataTypeOption();
    
    static {
        EXTRA_DATA_TYPES = setUpExtraDataTypes();
    }
    
    private static Map<String, Integer> setUpExtraDataTypes() {
        Map<String, Integer> result = new CaseInsensitiveMap<>();
        result.put("SMALLINT", Types.NUMERIC);
        result.put("TINYINT", Types.NUMERIC);
        result.put("INT", Types.NUMERIC);
        result.put("TEXT", Types.LONGVARCHAR);
        result.put("CHARACTER", Types.CHAR);
        result.put("VARCHAR2", Types.VARCHAR);
        result.put("DATETIME", Types.TIMESTAMP);
        result.put("ROWID", Types.ROWID);
        result.put("BINARY_DOUBLE", BINARY_DOUBLE);
        result.put("BINARY_FLOAT", BINARY_FLOAT);
        result.put("NUMBER", Types.NUMERIC);
        result.put("UROWID", Types.ROWID);
        result.put("OTHER", Types.OTHER);
        return result;
    }
    
    /**
     * 返回当前保存的 {@code EXTRA_DATA_TYPES}.
     *
     * @see DialectDataTypeOption#getExtraDataTypes
     */
    @Override
    public Map<String, Integer> getExtraDataTypes() {
        return EXTRA_DATA_TYPES;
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
     * 取 {@code delegate.isIntegerDataType} 的返回值作为本次调用结果.
     *
     * @see DialectDataTypeOption#isIntegerDataType
     */
    @Override
    public boolean isIntegerDataType(final int sqlType) {
        return delegate.isIntegerDataType(sqlType);
    }
    
    /**
     * 取 {@code delegate.isStringDataType} 的返回值作为本次调用结果.
     *
     * @see DialectDataTypeOption#isStringDataType
     */
    @Override
    public boolean isStringDataType(final int sqlType) {
        return delegate.isStringDataType(sqlType);
    }
    
    /**
     * 此方法实现 {@link DialectDataTypeOption#isBinaryDataType} 定义的契约.
     */
    @Override
    public boolean isBinaryDataType(final int sqlType, final String dataTypeName) {
        return delegate.isBinaryDataType(sqlType, dataTypeName) || "RAW".equalsIgnoreCase(dataTypeName)
                || "LONG RAW".equalsIgnoreCase(dataTypeName) || "BFILE".equalsIgnoreCase(dataTypeName);
    }
}

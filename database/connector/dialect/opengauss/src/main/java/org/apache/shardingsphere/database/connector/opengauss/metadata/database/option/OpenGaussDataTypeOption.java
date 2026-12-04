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

package org.apache.shardingsphere.database.connector.opengauss.metadata.database.option;

import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DialectDataTypeOption;
import org.apache.shardingsphere.database.connector.postgresql.metadata.database.option.PostgreSQLDataTypeOption;

import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.opengauss.metadata.database.OpenGaussDatabaseMetaData#getDataTypeOption} 构造。调用方可通过 {@link DialectDataTypeOption} 的契约使用该实现。
 * Data type option for openGauss.
 */
public final class OpenGaussDataTypeOption implements DialectDataTypeOption {
    
    private final DialectDataTypeOption delegate = new PostgreSQLDataTypeOption();
    
    /**
     * 取 {@code delegate.getExtraDataTypes} 的返回值作为本次调用结果.
     *
     * @see DialectDataTypeOption#getExtraDataTypes
     */
    @Override
    public Map<String, Integer> getExtraDataTypes() {
        return delegate.getExtraDataTypes();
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
     * 取 {@code delegate.isBinaryDataType} 的返回值作为本次调用结果.
     *
     * @see DialectDataTypeOption#isBinaryDataType
     */
    @Override
    public boolean isBinaryDataType(final int sqlType, final String dataTypeName) {
        return delegate.isBinaryDataType(sqlType, dataTypeName);
    }
}

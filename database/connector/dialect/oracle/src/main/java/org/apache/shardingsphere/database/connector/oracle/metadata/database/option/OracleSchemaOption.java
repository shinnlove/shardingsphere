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

import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DefaultSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaSemantics;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.oracle.metadata.database.OracleDatabaseMetaData#getSchemaOption} 构造。调用方可通过 {@link DialectSchemaOption} 的契约使用该实现。
 * Schema option for Oracle.
 */
public final class OracleSchemaOption implements DialectSchemaOption {
    
    private final DialectSchemaOption delegate = new DefaultSchemaOption(false, null, DialectSchemaSemantics.NATIVE_SCHEMA);
    
    /**
     * 取 {@code delegate.isSchemaAvailable} 的返回值作为本次调用结果.
     *
     * @see DialectSchemaOption#isSchemaAvailable
     */
    @Override
    public boolean isSchemaAvailable() {
        return delegate.isSchemaAvailable();
    }
    
    /**
     * 取得Schema.
     *
     * @see DialectSchemaOption#getSchema
     */
    @Override
    public String getSchema(final Connection connection) {
        try {
            return Optional.ofNullable(connection.getMetaData().getUserName()).map(String::toUpperCase).orElse(null);
        } catch (final SQLException ignored) {
            return null;
        }
    }
    
    /**
     * 取 {@code delegate.getDefaultSchema} 的返回值作为本次调用结果.
     *
     * @see DialectSchemaOption#getDefaultSchema
     */
    @Override
    public Optional<String> getDefaultSchema() {
        return delegate.getDefaultSchema();
    }
    
    /**
     * 取 {@code delegate.getDefaultSystemSchema} 的返回值作为本次调用结果.
     *
     * @see DialectSchemaOption#getDefaultSystemSchema
     */
    @Override
    public Optional<String> getDefaultSystemSchema() {
        return delegate.getDefaultSystemSchema();
    }
    
    /**
     * 取 {@code delegate.getSchemaSemantics} 的返回值作为本次调用结果.
     *
     * @see DialectSchemaOption#getSchemaSemantics
     */
    @Override
    public DialectSchemaSemantics getSchemaSemantics() {
        return delegate.getSchemaSemantics();
    }
}

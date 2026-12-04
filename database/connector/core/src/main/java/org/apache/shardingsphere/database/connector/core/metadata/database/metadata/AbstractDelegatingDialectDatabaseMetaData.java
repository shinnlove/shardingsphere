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

package org.apache.shardingsphere.database.connector.core.metadata.database.metadata;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.IdentifierPatternType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.altertable.DialectAlterTableOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.column.DialectColumnOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.connection.DialectConnectionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DialectDataTypeOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.function.DialectFunctionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.index.DialectIndexOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.join.DialectJoinOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.keygen.DialectGeneratedKeyOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.pagination.DialectPaginationOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.sql.DialectSQLOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.sqlbatch.DialectSQLBatchOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.table.DialectDriverQuerySystemCatalogOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.version.DialectProtocolVersionOption;

import java.util.Optional;

/**
 * 数据库方言适配中的{@code AbstractDelegatingDialectDatabaseMetaData}，保存{@code delegate}。
 * Delegating dialect database meta data.
 *
 * <p>Subclasses own database type identity and may override dialect-specific behavior.</p>
 */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractDelegatingDialectDatabaseMetaData implements DialectDatabaseMetaData {
    
    private final DialectDatabaseMetaData delegate;
    
    /**
     * 取 {@code delegate.getQuoteCharacter} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getQuoteCharacter
     */
    @Override
    public QuoteCharacter getQuoteCharacter() {
        return delegate.getQuoteCharacter();
    }
    
    /**
     * 取 {@code delegate.getIdentifierPatternType} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getIdentifierPatternType
     */
    @Override
    public IdentifierPatternType getIdentifierPatternType() {
        return delegate.getIdentifierPatternType();
    }
    
    /**
     * 取 {@code delegate.getDefaultNullsOrderType} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getDefaultNullsOrderType
     */
    @Override
    public NullsOrderType getDefaultNullsOrderType() {
        return delegate.getDefaultNullsOrderType();
    }
    
    /**
     * 取 {@code delegate.getDataTypeOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getDataTypeOption
     */
    @Override
    public DialectDataTypeOption getDataTypeOption() {
        return delegate.getDataTypeOption();
    }
    
    /**
     * 取 {@code delegate.getDriverQuerySystemCatalogOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getDriverQuerySystemCatalogOption
     */
    @Override
    public Optional<DialectDriverQuerySystemCatalogOption> getDriverQuerySystemCatalogOption() {
        return delegate.getDriverQuerySystemCatalogOption();
    }
    
    /**
     * 取 {@code delegate.getSchemaOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getSchemaOption
     */
    @Override
    public DialectSchemaOption getSchemaOption() {
        return delegate.getSchemaOption();
    }
    
    /**
     * 取 {@code delegate.getColumnOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getColumnOption
     */
    @Override
    public DialectColumnOption getColumnOption() {
        return delegate.getColumnOption();
    }
    
    /**
     * 取 {@code delegate.getIndexOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getIndexOption
     */
    @Override
    public DialectIndexOption getIndexOption() {
        return delegate.getIndexOption();
    }
    
    /**
     * 取 {@code delegate.getConnectionOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getConnectionOption
     */
    @Override
    public DialectConnectionOption getConnectionOption() {
        return delegate.getConnectionOption();
    }
    
    /**
     * 取 {@code delegate.getTransactionOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getTransactionOption
     */
    @Override
    public DialectTransactionOption getTransactionOption() {
        return delegate.getTransactionOption();
    }
    
    /**
     * 取 {@code delegate.getJoinOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getJoinOption
     */
    @Override
    public DialectJoinOption getJoinOption() {
        return delegate.getJoinOption();
    }
    
    /**
     * 取 {@code delegate.getPaginationOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getPaginationOption
     */
    @Override
    public DialectPaginationOption getPaginationOption() {
        return delegate.getPaginationOption();
    }
    
    /**
     * 取 {@code delegate.getGeneratedKeyOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getGeneratedKeyOption
     */
    @Override
    public Optional<DialectGeneratedKeyOption> getGeneratedKeyOption() {
        return delegate.getGeneratedKeyOption();
    }
    
    /**
     * 取 {@code delegate.getAlterTableOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getAlterTableOption
     */
    @Override
    public Optional<DialectAlterTableOption> getAlterTableOption() {
        return delegate.getAlterTableOption();
    }
    
    /**
     * 取 {@code delegate.getSQLBatchOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getSQLBatchOption
     */
    @Override
    public DialectSQLBatchOption getSQLBatchOption() {
        return delegate.getSQLBatchOption();
    }
    
    /**
     * 取 {@code delegate.getSQLOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getSQLOption
     */
    @Override
    public DialectSQLOption getSQLOption() {
        return delegate.getSQLOption();
    }
    
    /**
     * 取 {@code delegate.getProtocolVersionOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getProtocolVersionOption
     */
    @Override
    public DialectProtocolVersionOption getProtocolVersionOption() {
        return delegate.getProtocolVersionOption();
    }
    
    /**
     * 取 {@code delegate.getFunctionOption} 的返回值作为本次调用结果.
     *
     * @see DialectDatabaseMetaData#getFunctionOption
     */
    @Override
    public DialectFunctionOption getFunctionOption() {
        return delegate.getFunctionOption();
    }
    
    /**
     * 返回方言元数据提供的数据库类型标识.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public abstract String getDatabaseType();
}

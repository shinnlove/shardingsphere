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

package org.apache.shardingsphere.database.connector.opengauss.metadata.database;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.IdentifierPatternType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DialectDataTypeOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.function.DialectFunctionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.index.DialectIndexOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.sql.DialectSQLOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.table.DialectDriverQuerySystemCatalogOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DDLCommitPolicy;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.version.DialectProtocolVersionOption;
import org.apache.shardingsphere.database.connector.opengauss.metadata.database.option.OpenGaussDataTypeOption;
import org.apache.shardingsphere.database.connector.opengauss.metadata.database.option.OpenGaussDriverQuerySystemCatalogOption;
import org.apache.shardingsphere.database.connector.opengauss.metadata.database.option.OpenGaussSQLOption;
import org.apache.shardingsphere.database.connector.opengauss.metadata.database.option.OpenGaussSchemaOption;
import org.apache.shardingsphere.database.connector.postgresql.metadata.database.option.PostgreSQLFunctionOption;

import java.util.Collections;
import java.util.Optional;

/**
 * 通过 {@link DialectDatabaseMetaData} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * Database meta data of openGauss.
 */
public final class OpenGaussDatabaseMetaData implements DialectDatabaseMetaData {
    
    private static final int INDEX_NAME_MAX_LENGTH = 63;
    
    /**
     * 从 {@code QuoteCharacter.QUOTE} 取得结果.
     *
     * @see DialectDatabaseMetaData#getQuoteCharacter
     */
    @Override
    public QuoteCharacter getQuoteCharacter() {
        return QuoteCharacter.QUOTE;
    }
    
    /**
     * 取得标识符匹配模式类型.
     *
     * @see DialectDatabaseMetaData#getIdentifierPatternType
     */
    @Override
    public IdentifierPatternType getIdentifierPatternType() {
        return IdentifierPatternType.LOWER_CASE;
    }
    
    /**
     * 从 {@code NullsOrderType.HIGH} 取得结果.
     *
     * @see DialectDatabaseMetaData#getDefaultNullsOrderType
     */
    @Override
    public NullsOrderType getDefaultNullsOrderType() {
        return NullsOrderType.HIGH;
    }
    
    /**
     * 创建 {@link OpenGaussDataTypeOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getDataTypeOption
     */
    @Override
    public DialectDataTypeOption getDataTypeOption() {
        return new OpenGaussDataTypeOption();
    }
    
    /**
     * 此方法实现 {@link DialectDatabaseMetaData#getDriverQuerySystemCatalogOption} 定义的契约.
     */
    @Override
    public Optional<DialectDriverQuerySystemCatalogOption> getDriverQuerySystemCatalogOption() {
        return Optional.of(new OpenGaussDriverQuerySystemCatalogOption());
    }
    
    /**
     * 创建 {@link OpenGaussSchemaOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getSchemaOption
     */
    @Override
    public DialectSchemaOption getSchemaOption() {
        return new OpenGaussSchemaOption();
    }
    
    /**
     * 创建 {@link DialectIndexOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getIndexOption
     */
    @Override
    public DialectIndexOption getIndexOption() {
        return new DialectIndexOption(true, INDEX_NAME_MAX_LENGTH);
    }
    
    /**
     * 创建 {@link PostgreSQLFunctionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getFunctionOption
     */
    @Override
    public DialectFunctionOption getFunctionOption() {
        return new PostgreSQLFunctionOption();
    }
    
    /**
     * 创建 {@link DialectTransactionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getTransactionOption
     */
    @Override
    public DialectTransactionOption getTransactionOption() {
        return new DialectTransactionOption(true, DDLCommitPolicy.NO_ADDITIONAL_COMMIT, false, true, false, true, true,
                Collections.singleton("org.opengauss.xa.PGXADataSource"));
    }
    
    /**
     * 创建 {@link OpenGaussSQLOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getSQLOption
     */
    @Override
    public DialectSQLOption getSQLOption() {
        return new OpenGaussSQLOption();
    }
    
    /**
     * 创建 {@link DialectProtocolVersionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getProtocolVersionOption
     */
    @Override
    public DialectProtocolVersionOption getProtocolVersionOption() {
        return new DialectProtocolVersionOption("9.2.4");
    }
    
    /**
     * 适用的数据库方言为 {@code "openGauss"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "openGauss";
    }
}

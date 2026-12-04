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

package org.apache.shardingsphere.database.connector.firebird.metadata.database;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.IdentifierPatternType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.function.DialectFunctionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DDLCommitPolicy;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.version.DialectProtocolVersionOption;
import org.apache.shardingsphere.database.connector.firebird.metadata.database.option.FirebirdFunctionOption;
import org.apache.shardingsphere.database.connector.firebird.metadata.database.option.FirebirdSchemaOption;

import java.util.Collections;

/**
 * 通过 {@link DialectDatabaseMetaData} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Firebird"}。
 * Database metadata of Firebird.
 */
public final class FirebirdDatabaseMetaData implements DialectDatabaseMetaData {
    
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
        return IdentifierPatternType.UPPER_CASE;
    }
    
    /**
     * 从 {@code NullsOrderType.LOW} 取得结果.
     *
     * @see DialectDatabaseMetaData#getDefaultNullsOrderType
     */
    @Override
    public NullsOrderType getDefaultNullsOrderType() {
        return NullsOrderType.LOW;
    }
    
    /**
     * 创建 {@link FirebirdSchemaOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getSchemaOption
     */
    @Override
    public DialectSchemaOption getSchemaOption() {
        return new FirebirdSchemaOption();
    }
    
    /**
     * 创建 {@link DialectTransactionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getTransactionOption
     */
    @Override
    public DialectTransactionOption getTransactionOption() {
        return new DialectTransactionOption(false, DDLCommitPolicy.COMMIT_CURRENT_TRANSACTION, false, false, true, false, true, Collections.singleton("org.firebirdsql.ds.FBXADataSource"));
    }
    
    /**
     * 创建 {@link DialectProtocolVersionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getProtocolVersionOption
     */
    @Override
    public DialectProtocolVersionOption getProtocolVersionOption() {
        return new DialectProtocolVersionOption("18");
    }
    
    /**
     * 创建 {@link FirebirdFunctionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getFunctionOption
     */
    @Override
    public DialectFunctionOption getFunctionOption() {
        return new FirebirdFunctionOption();
    }
    
    /**
     * 适用的数据库方言为 {@code "Firebird"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Firebird";
    }
}

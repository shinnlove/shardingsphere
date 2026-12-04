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

package org.apache.shardingsphere.database.connector.mysql.metadata.database;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.IdentifierPatternType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.column.DialectColumnOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.connection.DialectConnectionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DialectDataTypeOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.function.DialectFunctionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.join.DialectJoinOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.keygen.DialectGeneratedKeyOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DefaultSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaSemantics;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DDLCommitPolicy;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.version.DialectProtocolVersionOption;
import org.apache.shardingsphere.database.connector.mysql.metadata.database.option.MySQLDataTypeOption;
import org.apache.shardingsphere.database.connector.mysql.metadata.database.option.MySQLFunctionOption;
import org.apache.shardingsphere.database.connector.mysql.metadata.database.option.MySQLGeneratedKeyOption;

import java.util.Arrays;
import java.util.Optional;

/**
 * 通过 {@link DialectDatabaseMetaData} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * Database meta data of MySQL.
 */
public final class MySQLDatabaseMetaData implements DialectDatabaseMetaData {
    
    /**
     * 从 {@code QuoteCharacter.BACK_QUOTE} 取得结果.
     *
     * @see DialectDatabaseMetaData#getQuoteCharacter
     */
    @Override
    public QuoteCharacter getQuoteCharacter() {
        return QuoteCharacter.BACK_QUOTE;
    }
    
    /**
     * 取得标识符匹配模式类型.
     *
     * @see DialectDatabaseMetaData#getIdentifierPatternType
     */
    @Override
    public IdentifierPatternType getIdentifierPatternType() {
        return IdentifierPatternType.KEEP_ORIGIN;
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
     * 创建 {@link MySQLDataTypeOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getDataTypeOption
     */
    @Override
    public DialectDataTypeOption getDataTypeOption() {
        return new MySQLDataTypeOption();
    }
    
    /**
     * 创建 {@link DialectColumnOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getColumnOption
     */
    @Override
    public DialectColumnOption getColumnOption() {
        return new DialectColumnOption(false);
    }
    
    /**
     * 创建 {@link DefaultSchemaOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getSchemaOption
     */
    @Override
    public DialectSchemaOption getSchemaOption() {
        return new DefaultSchemaOption(false, null, DialectSchemaSemantics.DATABASE_AS_SCHEMA);
    }
    
    /**
     * 创建 {@link DialectConnectionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getConnectionOption
     */
    @Override
    public DialectConnectionOption getConnectionOption() {
        return new DialectConnectionOption(true, true);
    }
    
    /**
     * 取得事务选项.
     *
     * @see DialectDatabaseMetaData#getTransactionOption
     */
    @Override
    public DialectTransactionOption getTransactionOption() {
        return new DialectTransactionOption(false, DDLCommitPolicy.NO_ADDITIONAL_COMMIT, true, false, true, false, false,
                Arrays.asList("com.mysql.jdbc.jdbc2.optional.MysqlXADataSource", "com.mysql.cj.jdbc.MysqlXADataSource"));
    }
    
    /**
     * 创建 {@link DialectJoinOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getJoinOption
     */
    @Override
    public DialectJoinOption getJoinOption() {
        return new DialectJoinOption(true, true);
    }
    
    /**
     * 取得生成的键选项.
     *
     * @see DialectDatabaseMetaData#getGeneratedKeyOption
     */
    @Override
    public Optional<DialectGeneratedKeyOption> getGeneratedKeyOption() {
        return Optional.of(new MySQLGeneratedKeyOption());
    }
    
    /**
     * 创建 {@link DialectProtocolVersionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getProtocolVersionOption
     */
    @Override
    public DialectProtocolVersionOption getProtocolVersionOption() {
        return new DialectProtocolVersionOption("5.7.22");
    }
    
    /**
     * 创建 {@link MySQLFunctionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getFunctionOption
     */
    @Override
    public DialectFunctionOption getFunctionOption() {
        return new MySQLFunctionOption();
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

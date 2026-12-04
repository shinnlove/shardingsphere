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

package org.apache.shardingsphere.database.connector.oracle.metadata.database;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.IdentifierPatternType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.altertable.DialectAddColumnOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.altertable.DialectAlterTableOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.connection.DialectConnectionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.datatype.DialectDataTypeOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.function.DialectFunctionOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.index.DialectIndexOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.pagination.DialectPaginationOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.schema.DialectSchemaOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.sql.DialectSQLOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DDLCommitPolicy;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.oracle.metadata.database.option.OracleDataTypeOption;
import org.apache.shardingsphere.database.connector.oracle.metadata.database.option.OracleFunctionOption;
import org.apache.shardingsphere.database.connector.oracle.metadata.database.option.OracleSQLOption;
import org.apache.shardingsphere.database.connector.oracle.metadata.database.option.OracleSchemaOption;

import java.util.Collections;
import java.util.Optional;

/**
 * 通过 {@link DialectDatabaseMetaData} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Oracle"}。
 * Database meta data of Oracle.
 */
public final class OracleDatabaseMetaData implements DialectDatabaseMetaData {
    
    private static final int INDEX_NAME_MAX_LENGTH = 30;
    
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
     * 从 {@code NullsOrderType.HIGH} 取得结果.
     *
     * @see DialectDatabaseMetaData#getDefaultNullsOrderType
     */
    @Override
    public NullsOrderType getDefaultNullsOrderType() {
        return NullsOrderType.HIGH;
    }
    
    /**
     * 创建 {@link OracleDataTypeOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getDataTypeOption
     */
    @Override
    public DialectDataTypeOption getDataTypeOption() {
        return new OracleDataTypeOption();
    }
    
    /**
     * 创建 {@link OracleSchemaOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getSchemaOption
     */
    @Override
    public DialectSchemaOption getSchemaOption() {
        return new OracleSchemaOption();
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
     * 创建 {@link DialectConnectionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getConnectionOption
     */
    @Override
    public DialectConnectionOption getConnectionOption() {
        return new DialectConnectionOption(true, false);
    }
    
    /**
     * 创建 {@link DialectTransactionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getTransactionOption
     */
    @Override
    public DialectTransactionOption getTransactionOption() {
        return new DialectTransactionOption(false, DDLCommitPolicy.NO_ADDITIONAL_COMMIT, false, false, true, false, false,
                Collections.singleton("oracle.jdbc.xa.client.OracleXADataSource"));
    }
    
    /**
     * 创建 {@link DialectPaginationOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getPaginationOption
     */
    @Override
    public DialectPaginationOption getPaginationOption() {
        return new DialectPaginationOption(true, "ROWNUM", false);
    }
    
    /**
     * 取得变更表选项.
     *
     * @see DialectDatabaseMetaData#getAlterTableOption
     */
    @Override
    public Optional<DialectAlterTableOption> getAlterTableOption() {
        return Optional.of(new DialectAlterTableOption(true, true, true, new DialectAddColumnOption("")));
    }
    
    /**
     * 创建 {@link OracleFunctionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getFunctionOption
     */
    @Override
    public DialectFunctionOption getFunctionOption() {
        return new OracleFunctionOption();
    }
    
    /**
     * 创建 {@link OracleSQLOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getSQLOption
     */
    @Override
    public DialectSQLOption getSQLOption() {
        return new OracleSQLOption();
    }
    
    /**
     * 适用的数据库方言为 {@code "Oracle"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Oracle";
    }
}

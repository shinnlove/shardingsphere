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

package org.apache.shardingsphere.database.connector.sql92.metadata.database;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.NullsOrderType;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.IdentifierPatternType;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.function.DialectFunctionOption;
import org.apache.shardingsphere.database.connector.sql92.metadata.database.option.SQL92FunctionOption;

/**
 * 通过 {@link DialectDatabaseMetaData} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "SQL92"}。
 * Database meta data of SQL92.
 */
public final class SQL92DatabaseMetaData implements DialectDatabaseMetaData {
    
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
     * 创建 {@link SQL92FunctionOption} 作为返回值.
     *
     * @see DialectDatabaseMetaData#getFunctionOption
     */
    @Override
    public DialectFunctionOption getFunctionOption() {
        return new SQL92FunctionOption();
    }
    
    /**
     * 适用的数据库方言为 {@code "SQL92"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "SQL92";
    }
}

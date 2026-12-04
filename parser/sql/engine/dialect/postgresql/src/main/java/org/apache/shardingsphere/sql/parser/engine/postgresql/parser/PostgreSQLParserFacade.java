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

package org.apache.shardingsphere.sql.parser.engine.postgresql.parser;

import org.apache.shardingsphere.sql.parser.api.parser.SQLLexer;
import org.apache.shardingsphere.sql.parser.api.parser.SQLParser;
import org.apache.shardingsphere.sql.parser.spi.DialectSQLParserFacade;

/**
 * 通过 {@link DialectSQLParserFacade} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "PostgreSQL"}。
 * SQL parser facade for PostgreSQL.
 */
public final class PostgreSQLParserFacade implements DialectSQLParserFacade {
    
    /**
     * 使用的词法分析器为 {@code PostgreSQLLexer.class}.
     *
     * @see DialectSQLParserFacade#getLexerClass
     */
    @Override
    public Class<? extends SQLLexer> getLexerClass() {
        return PostgreSQLLexer.class;
    }
    
    /**
     * 使用的语法分析器为 {@code PostgreSQLParser.class}.
     *
     * @see DialectSQLParserFacade#getParserClass
     */
    @Override
    public Class<? extends SQLParser> getParserClass() {
        return PostgreSQLParser.class;
    }
    
    /**
     * 适用的数据库方言为 {@code "PostgreSQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "PostgreSQL";
    }
}

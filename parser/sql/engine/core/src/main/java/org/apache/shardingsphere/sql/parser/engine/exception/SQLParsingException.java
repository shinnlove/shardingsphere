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

package org.apache.shardingsphere.sql.parser.engine.exception;

import lombok.Getter;
import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 SQL 解析 路径上报告 {@code SQLParsing} 错误。可从 {@link org.apache.shardingsphere.sql.parser.engine.core.database.parser.SQLParserExecutor#parse} 的构造位置查看触发条件。
 * SQL parsing exception.
 */
@Getter
public final class SQLParsingException extends ParseSQLException {
    
    private static final long serialVersionUID = -6408790652103666096L;
    
    private final Object symbol;
    
    private final int line;
    
    public SQLParsingException(final String message) {
        this(message, "", 1);
    }
    
    /**
     * 以 {@code XOpenSQLState.SYNTAX_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param message 消息
     * @param symbol symbol
     * @param line line
     */
    public SQLParsingException(final String message, final Object symbol, final int line) {
        super(XOpenSQLState.SYNTAX_ERROR, 0, "You have an error in your SQL syntax: %s", message);
        this.symbol = symbol;
        this.line = line;
    }
}

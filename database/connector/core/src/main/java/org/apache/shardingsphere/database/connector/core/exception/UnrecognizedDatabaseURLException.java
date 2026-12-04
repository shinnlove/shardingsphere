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

package org.apache.shardingsphere.database.connector.core.exception;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 数据库方言适配 路径上报告 {@code UnrecognizedDatabaseURL} 错误。可从 {@link org.apache.shardingsphere.database.connector.core.jdbcurl.parser.StandardJdbcUrlParser#parse} 的构造位置查看触发条件。
 * Unrecognized database URL exception.
 */
public final class UnrecognizedDatabaseURLException extends ConnectionURLException {
    
    private static final long serialVersionUID = -1551117178863766353L;
    
    /**
     * 以 {@code XOpenSQLState.CONNECTION_EXCEPTION} 标记该异常所属的 SQL 错误类别.
     *
     * @param url 连接地址
     * @param pattern 匹配模式
     */
    public UnrecognizedDatabaseURLException(final String url, final String pattern) {
        super(XOpenSQLState.CONNECTION_EXCEPTION, 1, "The URL `%s` is not recognized, please refer to the pattern `%s`.", url, pattern);
    }
}

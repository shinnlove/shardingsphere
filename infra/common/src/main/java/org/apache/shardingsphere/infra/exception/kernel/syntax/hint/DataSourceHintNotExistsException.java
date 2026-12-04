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

package org.apache.shardingsphere.infra.exception.kernel.syntax.hint;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 报告 {@code DataSourceHintNotExists} 错误。
 * Data source hint not exists exception.
 */
public final class DataSourceHintNotExistsException extends HintSQLException {
    
    private static final long serialVersionUID = -8222967059220727514L;
    
    /**
     * 以 {@code XOpenSQLState.SYNTAX_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param errorMessage 错误消息
     */
    public DataSourceHintNotExistsException(final String errorMessage) {
        super(XOpenSQLState.SYNTAX_ERROR, 0, "Hint data source '%s' does not exist.", errorMessage);
    }
}

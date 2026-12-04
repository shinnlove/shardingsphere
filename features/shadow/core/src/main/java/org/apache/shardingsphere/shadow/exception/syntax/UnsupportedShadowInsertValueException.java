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

package org.apache.shardingsphere.shadow.exception.syntax;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.shadow.exception.ShadowSQLException;

/**
 * 在 影子库 路径上报告 {@code UnsupportedShadowInsertValue} 错误。可从
 * {@link org.apache.shardingsphere.shadow.route.retriever.dml.table.column.impl.ShadowInsertStatementDataSourceMappingsRetriever#getColumnValues} 的构造位置查看触发条件。
 * Unsupported shadow insert value exception.
 */
public final class UnsupportedShadowInsertValueException extends ShadowSQLException {
    
    private static final long serialVersionUID = -5987403907441367171L;
    
    /**
     * 以 {@code XOpenSQLState.SYNTAX_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param columnIndex 列下标
     */
    public UnsupportedShadowInsertValueException(final int columnIndex) {
        super(XOpenSQLState.SYNTAX_ERROR, 20, "Insert value of index '%d' can not support for shadow.", columnIndex);
    }
}

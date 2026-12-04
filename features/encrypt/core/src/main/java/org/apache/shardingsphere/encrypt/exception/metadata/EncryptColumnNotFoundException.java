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

package org.apache.shardingsphere.encrypt.exception.metadata;

import org.apache.shardingsphere.encrypt.exception.EncryptSQLException;
import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 列加密 路径上报告 {@code EncryptColumnNotFound} 错误。可从 {@link org.apache.shardingsphere.encrypt.rule.table.EncryptTable#getEncryptColumn} 的构造位置查看触发条件。
 * Encrypt column not found exception.
 */
public final class EncryptColumnNotFoundException extends EncryptSQLException {
    
    private static final long serialVersionUID = -8481487069938556675L;
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     *
     * @param tableName 表名
     * @param columnName 列名
     */
    public EncryptColumnNotFoundException(final String tableName, final String columnName) {
        super(XOpenSQLState.NOT_FOUND, 3, "Can not find encrypt column '%s' from table '%s'.", columnName, tableName);
    }
}

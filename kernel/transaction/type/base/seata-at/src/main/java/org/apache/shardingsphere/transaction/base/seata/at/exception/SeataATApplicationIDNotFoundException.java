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

package org.apache.shardingsphere.transaction.base.seata.at.exception;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 事务管理 路径上报告 {@code SeataATApplicationIDNotFound} 错误。
 * Seata AT application ID not found exception.
 */
public final class SeataATApplicationIDNotFoundException extends SeataATTransactionSQLException {
    
    private static final long serialVersionUID = 3742525073470768226L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     */
    public SeataATApplicationIDNotFoundException() {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 0, "No application id within 'seata.conf' file.");
    }
}

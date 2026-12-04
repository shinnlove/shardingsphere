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

package org.apache.shardingsphere.infra.exception.external.sql.type.kernel.category;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.SQLState;
import org.apache.shardingsphere.infra.exception.external.sql.type.kernel.KernelSQLException;

/**
 * 报告 {@code TransactionSQL} 错误。
 * Transaction SQL exception.
 */
public abstract class TransactionSQLException extends KernelSQLException {
    
    private static final long serialVersionUID = 1340041110360641483L;
    
    private static final int KERNEL_CODE = 4;
    
    /**
     * 把SQL 状态码传给 {@code KernelSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param errorCode 错误编码
     * @param reason reason
     * @param messageArgs message args
     */
    protected TransactionSQLException(final SQLState sqlState, final int errorCode, final String reason, final Object... messageArgs) {
        super(sqlState, KERNEL_CODE, errorCode, reason, messageArgs);
    }
    
    /**
     * 把SQL 状态码传给 {@code KernelSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param errorCode 错误编码
     * @param cause cause
     * @param reason reason
     * @param messageArgs message args
     */
    protected TransactionSQLException(final SQLState sqlState, final int errorCode, final Exception cause, final String reason, final Object... messageArgs) {
        super(sqlState, KERNEL_CODE, errorCode, cause, reason, messageArgs);
    }
}

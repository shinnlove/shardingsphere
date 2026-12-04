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

package org.apache.shardingsphere.infra.exception.external.sql.type.kernel;

import com.google.common.base.Preconditions;
import org.apache.shardingsphere.infra.exception.external.sql.ShardingSphereSQLException;
import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.SQLState;

/**
 * 报告 {@code KernelSQL} 错误。
 * Kernel SQL exception.
 */
public abstract class KernelSQLException extends ShardingSphereSQLException {
    
    private static final long serialVersionUID = -6554922589499988153L;
    
    private static final int TYPE_OFFSET = 1;
    
    /**
     * 把SQL 状态码传给 {@code ShardingSphereSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param kernelCode kernel code
     * @param errorCode 错误编码
     * @param reason reason
     * @param messageArgs message args
     */
    protected KernelSQLException(final SQLState sqlState, final int kernelCode, final int errorCode, final String reason, final Object... messageArgs) {
        super(sqlState, TYPE_OFFSET, getErrorCode(kernelCode, errorCode), reason, messageArgs);
    }
    
    /**
     * 把SQL 状态码传给 {@code ShardingSphereSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param kernelCode kernel code
     * @param errorCode 错误编码
     * @param cause cause
     * @param reason reason
     * @param messageArgs message args
     */
    protected KernelSQLException(final SQLState sqlState, final int kernelCode, final int errorCode, final Exception cause, final String reason, final Object... messageArgs) {
        super(sqlState, TYPE_OFFSET, getErrorCode(kernelCode, errorCode), cause, reason, messageArgs);
    }
    
    /**
     * Create a kernel SQL exception without formatting the reason.
     *
     * @param reason literal exception message
     * @param sqlState SQL state
     * @param kernelCode kernel code
     * @param errorCode error code
     * @param cause cause, or {@code null} if absent
     */
    protected KernelSQLException(final String reason, final SQLState sqlState, final int kernelCode, final int errorCode, final Exception cause) {
        super(sqlState.getValue(), TYPE_OFFSET, getErrorCode(kernelCode, errorCode), reason, cause);
    }
    
    /**
     * 取得错误编码.
     *
     * @param kernelCode kernel code
     * @param errorCode 错误编码
     * @return 错误编码
     */
    private static int getErrorCode(final int kernelCode, final int errorCode) {
        Preconditions.checkArgument(kernelCode >= 0 && kernelCode < 10, "The value range of kernel code should be [0, 10).");
        Preconditions.checkArgument(errorCode >= 0 && errorCode < 1000, "The value range of error code should be [0, 1000).");
        return kernelCode * 1000 + errorCode;
    }
}

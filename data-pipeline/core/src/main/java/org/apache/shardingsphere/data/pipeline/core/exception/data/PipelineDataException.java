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

package org.apache.shardingsphere.data.pipeline.core.exception.data;

import com.google.common.base.Preconditions;
import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.SQLState;
import org.apache.shardingsphere.infra.exception.external.sql.type.kernel.category.PipelineSQLException;

/**
 * 在 数据管道 路径上报告 {@code PipelineData} 错误。
 * Pipeline job exception.
 */
public abstract class PipelineDataException extends PipelineSQLException {
    
    private static final long serialVersionUID = -4353142247923068753L;
    
    private static final int JOB_CODE = 2;
    
    /**
     * 把SQL 状态码传给 {@code PipelineSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param errorCode 错误编码
     * @param reason reason
     */
    protected PipelineDataException(final SQLState sqlState, final int errorCode, final String reason) {
        super(sqlState, getErrorCode(errorCode), reason);
    }
    
    /**
     * 把SQL 状态码传给 {@code PipelineSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param errorCode 错误编码
     * @param reason reason
     * @param cause cause
     */
    protected PipelineDataException(final SQLState sqlState, final int errorCode, final String reason, final Exception cause) {
        super(sqlState, getErrorCode(errorCode), reason, cause);
    }
    
    /**
     * 取得错误编码.
     *
     * @param errorCode 错误编码
     * @return 错误编码
     */
    private static int getErrorCode(final int errorCode) {
        Preconditions.checkArgument(errorCode >= 0 && errorCode < 100, "The value range of error code should be [0, 100).");
        return JOB_CODE * 100 + errorCode;
    }
}

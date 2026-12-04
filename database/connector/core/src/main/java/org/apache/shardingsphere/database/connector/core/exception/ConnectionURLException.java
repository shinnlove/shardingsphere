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

import com.google.common.base.Preconditions;
import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.SQLState;
import org.apache.shardingsphere.infra.exception.external.sql.type.kernel.category.ConnectionSQLException;

/**
 * 在 数据库方言适配 路径上报告 {@code ConnectionURL} 错误。
 * Connection URL exception.
 */
public abstract class ConnectionURLException extends ConnectionSQLException {
    
    private static final long serialVersionUID = 6410735261100319966L;
    
    private static final int URL_CODE = 1;
    
    /**
     * 把SQL 状态码传给 {@code ConnectionSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param errorCode 错误编码
     * @param reason reason
     * @param messageArgs message args
     */
    protected ConnectionURLException(final SQLState sqlState, final int errorCode, final String reason, final Object... messageArgs) {
        super(sqlState, getErrorCode(errorCode), reason, messageArgs);
    }
    
    /**
     * 取得错误编码.
     *
     * @param errorCode 错误编码
     * @return 错误编码
     */
    private static int getErrorCode(final int errorCode) {
        Preconditions.checkArgument(errorCode >= 0 && errorCode < 100, "The value range of error code should be [0, 100).");
        return URL_CODE * 100 + errorCode;
    }
}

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

package org.apache.shardingsphere.data.pipeline.cdc.sink.socket.exception;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 数据管道 路径上报告 {@code CDCLoginFailed} 错误。
 * CDC login failed exception.
 */
public final class CDCLoginFailedException extends PipelineCDCException {
    
    private static final long serialVersionUID = -2609355980890040117L;
    
    /**
     * 以 {@code XOpenSQLState.DATA_SOURCE_REJECTED_CONNECTION_ATTEMPT} 标记该异常所属的 SQL 错误类别.
     */
    public CDCLoginFailedException() {
        super(XOpenSQLState.DATA_SOURCE_REJECTED_CONNECTION_ATTEMPT, 11, "Illegal username or password.");
    }
}

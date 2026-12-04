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
 * 在 数据管道 路径上报告 {@code MissingRequiredStreamDataSource} 错误。可从 {@link org.apache.shardingsphere.data.pipeline.cdc.sink.socket.handler.CDCBackendHandler#streamData} 的构造位置查看触发条件。
 * Missing required stream data source exception.
 */
public final class MissingRequiredStreamDataSourceException extends PipelineCDCException {
    
    private static final long serialVersionUID = 4003436152767041454L;
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     */
    public MissingRequiredStreamDataSourceException() {
        super(XOpenSQLState.NOT_FOUND, 0, "Can not find stream data source table.");
    }
}

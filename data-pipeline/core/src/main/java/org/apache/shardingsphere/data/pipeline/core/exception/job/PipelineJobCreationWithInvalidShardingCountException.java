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

package org.apache.shardingsphere.data.pipeline.core.exception.job;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 数据管道 路径上报告 {@code PipelineJobCreationWithInvalidShardingCount} 错误。可从 {@link org.apache.shardingsphere.data.pipeline.core.job.service.PipelineJobManager#start} 的构造位置查看触发条件。
 * Pipeline job creation with invalid sharding count exception.
 */
public final class PipelineJobCreationWithInvalidShardingCountException extends PipelineJobException {
    
    private static final long serialVersionUID = 5829502315976905271L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param jobId 作业标识
     */
    public PipelineJobCreationWithInvalidShardingCountException(final String jobId) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 2, String.format("Sharding count of job '%s' is 0.", jobId));
    }
}

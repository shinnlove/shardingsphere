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

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

/**
 * 在 数据管道 路径上报告 {@code UnsupportedPipelineDatabaseType} 错误。
 * Unsupported pipeline database type exception.
 */
public final class UnsupportedPipelineDatabaseTypeException extends PipelineDataException {
    
    private static final long serialVersionUID = -4100671584682823997L;
    
    /**
     * 以 {@code XOpenSQLState.FEATURE_NOT_SUPPORTED} 标记该异常所属的 SQL 错误类别.
     *
     * @param databaseType 数据库方言类型
     */
    public UnsupportedPipelineDatabaseTypeException(final DatabaseType databaseType) {
        super(XOpenSQLState.FEATURE_NOT_SUPPORTED, 2, String.format("Unsupported pipeline database type '%s'.", databaseType.getType()));
    }
}

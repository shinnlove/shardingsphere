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

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedTable;

/**
 * 在 数据管道 路径上报告 {@code PipelineTableDataConsistencyCheckLoadingFailed} 错误。可从
 * {@link org.apache.shardingsphere.data.pipeline.core.consistencycheck.table.calculator.CRC32TableInventoryCheckCalculator#calculateCRC32} 的构造位置查看触发条件。
 * Pipeline table data consistency check loading failed exception.
 */
public final class PipelineTableDataConsistencyCheckLoadingFailedException extends PipelineDataException {
    
    private static final long serialVersionUID = 8965231249677009738L;
    
    public PipelineTableDataConsistencyCheckLoadingFailedException(final QualifiedTable qualifiedTable) {
        this(qualifiedTable, null);
    }
    
    /**
     * 以 {@code XOpenSQLState.CONNECTION_EXCEPTION} 标记该异常所属的 SQL 错误类别.
     *
     * @param qualifiedTable qualified table
     * @param cause cause
     */
    public PipelineTableDataConsistencyCheckLoadingFailedException(final QualifiedTable qualifiedTable, final Exception cause) {
        super(XOpenSQLState.CONNECTION_EXCEPTION, 1, String.format("Data check table '%s' failed.", qualifiedTable), cause);
    }
}

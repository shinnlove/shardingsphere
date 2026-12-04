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

package org.apache.shardingsphere.mode.exception;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.infra.exception.external.sql.type.kernel.category.MetaDataSQLException;

import java.sql.SQLException;
import java.util.Collection;

/**
 * 在 运行模式与元数据治理 路径上报告 {@code LoadTableMetaDataFailed} 错误。可从 {@link org.apache.shardingsphere.mode.metadata.persist.metadata.DatabaseMetaDataPersistFacade#persistAlteredTables}
 * 的构造位置查看触发条件。
 * Load table meta data failed exception.
 */
public final class LoadTableMetaDataFailedException extends MetaDataSQLException {
    
    private static final long serialVersionUID = -1815882437319677159L;
    
    /**
     * 以 {@code XOpenSQLState.GENERAL_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param databaseName 逻辑数据库名称
     * @param cause cause
     */
    public LoadTableMetaDataFailedException(final String databaseName, final SQLException cause) {
        super(XOpenSQLState.GENERAL_ERROR, 12, cause, "Load table meta data failed for database '%s'.", databaseName);
    }
    
    /**
     * 以 {@code XOpenSQLState.GENERAL_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param databaseName 逻辑数据库名称
     * @param needReloadTables need reload tables
     * @param cause cause
     */
    public LoadTableMetaDataFailedException(final String databaseName, final Collection<String> needReloadTables, final SQLException cause) {
        super(XOpenSQLState.GENERAL_ERROR, 12, cause, "Load table meta data failed for database '%s' and tables '%s'.", databaseName, String.join(", ", needReloadTables));
    }
}

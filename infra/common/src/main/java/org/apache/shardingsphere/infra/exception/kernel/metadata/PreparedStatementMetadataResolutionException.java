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

package org.apache.shardingsphere.infra.exception.kernel.metadata;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.infra.exception.external.sql.type.kernel.category.MetaDataSQLException;

/**
 * 报告 {@code PreparedStatementMetadataResolution} 错误。
 * Prepared statement metadata resolution exception.
 */
public final class PreparedStatementMetadataResolutionException extends MetaDataSQLException {
    
    private static final long serialVersionUID = -2700384641437115231L;
    
    /**
     * 以 {@code XOpenSQLState.GENERAL_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param reason reason
     */
    public PreparedStatementMetadataResolutionException(final String reason) {
        super(XOpenSQLState.GENERAL_ERROR, 24, "Can not resolve prepared statement metadata because %s.", reason);
    }
}

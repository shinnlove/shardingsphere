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
 * 报告 {@code IndexNotFound} 错误。
 * Index not found exception.
 */
public final class IndexNotFoundException extends MetaDataSQLException {
    
    private static final long serialVersionUID = -4182388839280501305L;
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     *
     * @param indexName 索引名称
     */
    public IndexNotFoundException(final String indexName) {
        super(XOpenSQLState.NOT_FOUND, 4, "Index '%s' does not exist.", indexName);
    }
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     *
     * @param indexName 索引名称
     * @param schemaName Schema 名称
     */
    public IndexNotFoundException(final String indexName, final String schemaName) {
        super(XOpenSQLState.NOT_FOUND, 4, "Index '%s' does not exist from schema '%s'.", indexName, schemaName);
    }
}

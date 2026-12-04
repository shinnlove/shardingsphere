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

package org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.ResourceDefinitionException;

import java.util.Collection;

/**
 * 报告 {@code MissingRequiredStorageUnits} 错误。可从 {@link org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase#checkStorageUnitsExisted} 的构造位置查看触发条件。
 * Missing required storage units exception.
 */
public final class MissingRequiredStorageUnitsException extends ResourceDefinitionException {
    
    private static final long serialVersionUID = 1704331180489268L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param databaseName 逻辑数据库名称
     * @param storageUnitNames 存储单元名称集合
     */
    public MissingRequiredStorageUnitsException(final String databaseName, final Collection<String> storageUnitNames) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 2, "Storage units '%s' do not exist in database '%s'.", storageUnitNames, databaseName);
    }
}

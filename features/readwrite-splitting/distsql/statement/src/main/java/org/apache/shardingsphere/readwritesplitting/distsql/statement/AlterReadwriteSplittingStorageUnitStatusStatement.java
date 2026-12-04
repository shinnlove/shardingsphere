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

package org.apache.shardingsphere.readwritesplitting.distsql.statement;

import lombok.Getter;
import org.apache.shardingsphere.distsql.statement.type.ral.updatable.UpdatableRALStatement;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.FromDatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.FromDatabaseSQLStatementAttribute;

/**
 * 读写分离中的{@code AlterReadwriteSplittingStorageUnitStatusStatement}，保存{@code fromDatabase}、规则名称、存储单元名称。
 * Alter readwrite-splitting storage unit status statement.
 */
@Getter
public final class AlterReadwriteSplittingStorageUnitStatusStatement extends UpdatableRALStatement {
    
    private final FromDatabaseSegment fromDatabase;
    
    private final String ruleName;
    
    private final String storageUnitName;
    
    private final boolean enable;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 构造时同时保存规则名称与存储单元名称.
     *
     * @param fromDatabase 来源于数据库
     * @param ruleName 规则名称
     * @param storageUnitName 存储单元名称
     * @param enable enable
     */
    public AlterReadwriteSplittingStorageUnitStatusStatement(final FromDatabaseSegment fromDatabase, final String ruleName, final String storageUnitName, final boolean enable) {
        this.fromDatabase = fromDatabase;
        this.ruleName = ruleName;
        this.storageUnitName = storageUnitName;
        this.enable = enable;
        attributes = new SQLStatementAttributes(new FromDatabaseSQLStatementAttribute(fromDatabase));
    }
}

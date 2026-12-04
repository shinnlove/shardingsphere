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

package org.apache.shardingsphere.readwritesplitting.exception.logic;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.readwritesplitting.exception.ReadwriteSplittingSQLException;

/**
 * 在 读写分离 路径上报告 {@code ReadwriteSplittingDataSourceRuleNotFound} 错误。可从
 * {@link org.apache.shardingsphere.readwritesplitting.rule.attribute.ReadwriteSplittingStaticDataSourceRuleAttribute#cleanStorageNodeDataSource} 的构造位置查看触发条件。
 * Readwrite-splitting data source rule not found exception.
 */
public final class ReadwriteSplittingDataSourceRuleNotFoundException extends ReadwriteSplittingSQLException {
    
    private static final long serialVersionUID = -6293739163056594102L;
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     *
     * @param dataSourceRuleName 数据源规则名称
     * @param databaseName 逻辑数据库名称
     */
    public ReadwriteSplittingDataSourceRuleNotFoundException(final String dataSourceRuleName, final String databaseName) {
        super(XOpenSQLState.NOT_FOUND, 1, "Can not find readwrite-splitting data source rule '%s' in database '%s'.", dataSourceRuleName, databaseName);
    }
}

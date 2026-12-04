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

package org.apache.shardingsphere.infra.exception.kernel.metadata.rule;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;

import java.util.Collection;

/**
 * 报告 {@code InUsedRule} 错误。
 * In used rule exception.
 */
public final class InUsedRuleException extends RuleDefinitionException {
    
    private static final long serialVersionUID = 3308787279125477660L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param ruleType 规则类型
     * @param databaseName 逻辑数据库名称
     * @param ruleNames 规则名称集合
     */
    public InUsedRuleException(final String ruleType, final String databaseName, final Collection<String> ruleNames) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 3, "%s rules '%s' in database '%s' are still in used.", ruleType, ruleNames, databaseName);
    }
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param ruleType 规则类型
     * @param databaseName 逻辑数据库名称
     * @param ruleNames 规则名称集合
     * @param usingType using type
     */
    public InUsedRuleException(final String ruleType, final String databaseName, final Collection<String> ruleNames, final String usingType) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 3, "%s rules '%s' in database '%s' are still in used by %s.", ruleType, ruleNames, databaseName, usingType);
    }
}

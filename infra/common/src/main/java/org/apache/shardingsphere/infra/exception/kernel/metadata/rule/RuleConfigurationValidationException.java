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

/**
 * 报告 {@code RuleConfigurationValidation} 错误。
 * Rule configuration validation exception.
 */
public final class RuleConfigurationValidationException extends RuleDefinitionException {
    
    private static final long serialVersionUID = -4109547431930113883L;
    
    /**
     * 以 {@code XOpenSQLState.GENERAL_ERROR} 标记该异常所属的 SQL 错误类别.
     *
     * @param ruleType 规则类型
     * @param cause cause
     */
    public RuleConfigurationValidationException(final String ruleType, final Exception cause) {
        super(XOpenSQLState.GENERAL_ERROR, 5, cause, "Can not validate '%s' rule configuration.", ruleType);
    }
}

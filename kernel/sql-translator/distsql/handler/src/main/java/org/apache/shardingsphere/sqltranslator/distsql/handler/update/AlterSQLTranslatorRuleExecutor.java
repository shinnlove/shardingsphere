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

package org.apache.shardingsphere.sqltranslator.distsql.handler.update;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.global.GlobalRuleDefinitionExecutor;
import org.apache.shardingsphere.sqltranslator.config.SQLTranslatorRuleConfiguration;
import org.apache.shardingsphere.sqltranslator.distsql.statement.updateable.AlterSQLTranslatorRuleStatement;
import org.apache.shardingsphere.sqltranslator.rule.SQLTranslatorRule;

/**
 * 执行与 {@link AlterSQLTranslatorRuleStatement} 对应的 DistSQL 更新操作。通过 {@link GlobalRuleDefinitionExecutor} 的 SPI 描述文件注册。
 * Alter SQL translator rule executor.
 */
@Setter
public final class AlterSQLTranslatorRuleExecutor implements GlobalRuleDefinitionExecutor<AlterSQLTranslatorRuleStatement, SQLTranslatorRule> {
    
    private SQLTranslatorRule rule;
    
    /**
     * 收集这条管理语句要求变更的规则配置.
     *
     * @see GlobalRuleDefinitionExecutor#buildToBeAlteredRuleConfiguration
     */
    @Override
    public SQLTranslatorRuleConfiguration buildToBeAlteredRuleConfiguration(final AlterSQLTranslatorRuleStatement sqlStatement) {
        boolean useOriginalSQLWhenTranslatingFailed = null == sqlStatement.getUseOriginalSQLWhenTranslatingFailed()
                ? rule.getConfiguration().isUseOriginalSQLWhenTranslatingFailed()
                : sqlStatement.getUseOriginalSQLWhenTranslatingFailed();
        return new SQLTranslatorRuleConfiguration(sqlStatement.getProvider().getName(), sqlStatement.getProvider().getProps(), useOriginalSQLWhenTranslatingFailed);
    }
    
    /**
     * 适用的规则类型为 {@code SQLTranslatorRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<SQLTranslatorRule> getRuleClass() {
        return SQLTranslatorRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code AlterSQLTranslatorRuleStatement.class}.
     *
     * @see GlobalRuleDefinitionExecutor#getType
     */
    @Override
    public Class<AlterSQLTranslatorRuleStatement> getType() {
        return AlterSQLTranslatorRuleStatement.class;
    }
}

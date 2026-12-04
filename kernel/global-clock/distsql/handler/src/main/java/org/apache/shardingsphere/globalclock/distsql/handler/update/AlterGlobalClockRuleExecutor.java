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

package org.apache.shardingsphere.globalclock.distsql.handler.update;

import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.global.GlobalRuleDefinitionExecutor;
import org.apache.shardingsphere.globalclock.config.GlobalClockRuleConfiguration;
import org.apache.shardingsphere.globalclock.distsql.statement.updatable.AlterGlobalClockRuleStatement;
import org.apache.shardingsphere.globalclock.rule.GlobalClockRule;

/**
 * 执行与 {@link AlterGlobalClockRuleStatement} 对应的 DistSQL 更新操作。通过 {@link GlobalRuleDefinitionExecutor} 的 SPI 描述文件注册。
 * Alter global clock rule executor.
 */
public final class AlterGlobalClockRuleExecutor implements GlobalRuleDefinitionExecutor<AlterGlobalClockRuleStatement, GlobalClockRule> {
    
    /**
     * 创建 {@link GlobalClockRuleConfiguration} 作为返回值.
     *
     * @see GlobalRuleDefinitionExecutor#buildToBeAlteredRuleConfiguration
     */
    @Override
    public GlobalClockRuleConfiguration buildToBeAlteredRuleConfiguration(final AlterGlobalClockRuleStatement sqlStatement) {
        return new GlobalClockRuleConfiguration(sqlStatement.getType(), sqlStatement.getProvider(), sqlStatement.isEnabled(), sqlStatement.getProps());
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#setRule
     */
    @Override
    public void setRule(final GlobalClockRule rule) {
    }
    
    /**
     * 适用的规则类型为 {@code GlobalClockRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<GlobalClockRule> getRuleClass() {
        return GlobalClockRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code AlterGlobalClockRuleStatement.class}.
     *
     * @see GlobalRuleDefinitionExecutor#getType
     */
    @Override
    public Class<AlterGlobalClockRuleStatement> getType() {
        return AlterGlobalClockRuleStatement.class;
    }
}

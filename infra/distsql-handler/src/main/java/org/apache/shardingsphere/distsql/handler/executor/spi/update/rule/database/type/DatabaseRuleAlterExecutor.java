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

package org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.type;

import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

/**
 * 在 DistSQL 更新阶段由 {@code DatabaseRuleAlterExecutor} 执行请求。
 * Database rule alter executor.
 *
 * @param <T> type of SQL statement
 * @param <R> type of rule
 * @param <C> type of rule configuration
 */
public interface DatabaseRuleAlterExecutor<T extends SQLStatement, R extends ShardingSphereRule, C extends RuleConfiguration> extends DatabaseRuleDefinitionExecutor<T, R> {
    
    /**
     * 收集这条管理语句要求变更的规则配置。
     * Build to be altered rule configuration.
     *
     * @param sqlStatement 语法解析得到的语句对象 (SQL statement)
     * @return to be altered rule configuration
     */
    C buildToBeAlteredRuleConfiguration(T sqlStatement);
    
    /**
     * 计算该管理语句要求移除的规则配置。
     * Build to be dropped rule configuration.
     *
     * @param toBeAlteredRuleConfig new rule configuration to be renewed
     * @return to be dropped rule configuration
     */
    C buildToBeDroppedRuleConfiguration(C toBeAlteredRuleConfig);
}

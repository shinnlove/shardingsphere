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

package org.apache.shardingsphere.distsql.handler.executor.aware;

import org.apache.shardingsphere.infra.rule.ShardingSphereRule;

/**
 * 定义 DistSQL 执行中的扩展契约。本模块的子类型见 {@link org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.global.GlobalRuleDefinitionExecutor}。
 * DistSQL executor rule aware.
 * 
 * @param <T> type of ShardingSphere rule
 */
public interface DistSQLExecutorRuleAware<T extends ShardingSphereRule> {
    
    /**
     * 设置规则。
     * Set rule.
     *
     * @param rule 当前规则 (rule)
     */
    void setRule(T rule);
    
    /**
     * 返回当前处理器所对应的规则类。
     * Get rule class.
     *
     * @return rule class
     */
    Class<T> getRuleClass();
}

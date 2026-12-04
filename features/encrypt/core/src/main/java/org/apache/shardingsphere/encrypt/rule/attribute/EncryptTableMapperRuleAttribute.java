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

package org.apache.shardingsphere.encrypt.rule.attribute;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.apache.shardingsphere.infra.rule.attribute.table.TableMapperRuleAttribute;

import java.util.Collection;
import java.util.Collections;

/**
 * 由 {@link org.apache.shardingsphere.encrypt.rule.EncryptRule#buildRuleAttributes} 构造。调用方可通过 {@link TableMapperRuleAttribute} 的契约使用该实现。
 * Encrypt table mapper rule attribute.
 */
public final class EncryptTableMapperRuleAttribute implements TableMapperRuleAttribute {
    
    private final Collection<String> logicalTableNames;
    
    /**
     * 初始化 {@code logicalTableNames}，由 {@code CaseInsensitiveSet<>} 承担该对象内的相应职责.
     *
     * @param encryptTableNames 加密参与语句的表名集合
     */
    public EncryptTableMapperRuleAttribute(final Collection<String> encryptTableNames) {
        logicalTableNames = new CaseInsensitiveSet<>(encryptTableNames);
    }
    
    /**
     * 返回逻辑参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getLogicTableNames
     */
    @Override
    public Collection<String> getLogicTableNames() {
        return logicalTableNames;
    }
    
    /**
     * 取 {@code Collections.emptySet} 的返回值作为本次调用结果.
     *
     * @see TableMapperRuleAttribute#getDistributedTableNames
     */
    @Override
    public Collection<String> getDistributedTableNames() {
        return Collections.emptySet();
    }
    
    /**
     * 返回逻辑参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getEnhancedTableNames
     */
    @Override
    public Collection<String> getEnhancedTableNames() {
        return logicalTableNames;
    }
}

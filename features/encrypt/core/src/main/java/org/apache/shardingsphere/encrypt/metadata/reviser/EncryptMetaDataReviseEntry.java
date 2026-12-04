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

package org.apache.shardingsphere.encrypt.metadata.reviser;

import org.apache.shardingsphere.encrypt.constant.EncryptOrder;
import org.apache.shardingsphere.encrypt.metadata.reviser.column.EncryptColumnExistedReviser;
import org.apache.shardingsphere.encrypt.metadata.reviser.column.EncryptColumnNameReviser;
import org.apache.shardingsphere.encrypt.metadata.reviser.index.EncryptIndexReviser;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.infra.metadata.database.schema.reviser.MetaDataReviseEntry;

import java.util.Optional;

/**
 * 通过 {@link MetaDataReviseEntry} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code EncryptRule.class}。
 * Encrypt meta data revise entry.
 */
public final class EncryptMetaDataReviseEntry implements MetaDataReviseEntry<EncryptRule> {
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getColumnExistedReviser} 定义的契约.
     */
    @Override
    public Optional<EncryptColumnExistedReviser> getColumnExistedReviser(final EncryptRule rule, final String tableName) {
        return rule.findEncryptTable(tableName).map(EncryptColumnExistedReviser::new);
    }
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getColumnNameReviser} 定义的契约.
     */
    @Override
    public Optional<EncryptColumnNameReviser> getColumnNameReviser(final EncryptRule rule, final String tableName) {
        return rule.findEncryptTable(tableName).map(EncryptColumnNameReviser::new);
    }
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getIndexReviser} 定义的契约.
     */
    @Override
    public Optional<EncryptIndexReviser> getIndexReviser(final EncryptRule rule, final String tableName) {
        return rule.findEncryptTable(tableName).map(EncryptIndexReviser::new);
    }
    
    /**
     * 排序值为 {@code EncryptOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return EncryptOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code EncryptRule.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<EncryptRule> getTypeClass() {
        return EncryptRule.class;
    }
}

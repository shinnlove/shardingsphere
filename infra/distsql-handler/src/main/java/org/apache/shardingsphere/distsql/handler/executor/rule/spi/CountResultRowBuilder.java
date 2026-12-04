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

package org.apache.shardingsphere.distsql.handler.executor.rule.spi;

import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPI;

import java.util.Collection;

/**
 * 继承 {@link TypedSPI}，声明更具体的接口契约。
 * Count result row builder.
 * 
 * @param <T> type of ShardingSphere rule
 */
@SingletonSPI
public interface CountResultRowBuilder<T extends ShardingSphereRule> extends TypedSPI {
    
    /**
     * 生成数据行。
     * Generate rows.
     *
     * @param rule 当前规则 (rule)
     * @param databaseName 逻辑数据库名称 (database name)
     * @return generated rows
     */
    Collection<LocalDataQueryResultRow> generateRows(T rule, String databaseName);
    
    /**
     * 返回当前处理器所对应的规则类。
     * Get rule class.
     *
     * @return rule class
     */
    Class<T> getRuleClass();
    
    /**
     * 取得类型.
     *
     * @see TypedSPI#getType
     */
    @Override
    String getType();
}

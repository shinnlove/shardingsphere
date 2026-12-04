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

package org.apache.shardingsphere.sharding.exception.metadata;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.sharding.exception.ShardingSQLException;

/**
 * 在 数据分片 路径上报告 {@code MissingRequiredShardingConfiguration} 错误。可从 {@link org.apache.shardingsphere.sharding.rule.builder.ShardingRuleBuilder#build} 的构造位置查看触发条件。
 * Missing required sharding configuration exception.
 */
public final class MissingRequiredShardingConfigurationException extends ShardingSQLException {
    
    private static final long serialVersionUID = -7307832800220432407L;
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     *
     * @param configKey 配置键
     */
    public MissingRequiredShardingConfigurationException(final String configKey) {
        super(XOpenSQLState.NOT_FOUND, 0, "%s configuration does not exist.", configKey);
    }
    
    /**
     * 以 {@code XOpenSQLState.NOT_FOUND} 标记该异常所属的 SQL 错误类别.
     *
     * @param configKey 配置键
     * @param databaseName 逻辑数据库名称
     */
    public MissingRequiredShardingConfigurationException(final String configKey, final String databaseName) {
        super(XOpenSQLState.NOT_FOUND, 0, "%s configuration does not exist in database '%s'.", configKey, databaseName);
    }
}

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

package org.apache.shardingsphere.sqlfederation.provider.none;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutor;
import org.apache.shardingsphere.infra.executor.sql.process.ProcessEngine;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.statistics.ShardingSphereStatistics;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationExecutor;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationProvider;

import java.util.Collection;

/**
 * 通过 {@link SQLFederationProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "NONE"}。
 * Provider that opts out of SQL federation and rejects direct federation execution.
 */
public final class NoneSQLFederationProvider implements SQLFederationProvider {
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void initialize(final SQLFederationRuleConfiguration ruleConfig, final Collection<ShardingSphereDatabase> databases) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void refresh(final Collection<ShardingSphereDatabase> databases) {
    }
    
    /**
     * 此实现对 {@code isSQLFederationEnabled} 的判断固定为 {@code false}.
     *
     * @see SQLFederationProvider#isSQLFederationEnabled
     */
    @Override
    public boolean isSQLFederationEnabled() {
        return false;
    }
    
    /**
     * 此实现对 {@code isSupportedSQLStatement} 的判断固定为 {@code false}.
     *
     * @see SQLFederationProvider#isSupportedSQLStatement
     */
    @HighFrequencyInvocation
    @Override
    public boolean isSupportedSQLStatement(final SQLStatement sqlStatement) {
        return false;
    }
    
    /**
     * 创建 {@link NoneSQLFederationExecutor} 作为返回值.
     *
     * @see SQLFederationProvider#createExecutor
     */
    @HighFrequencyInvocation
    @Override
    public SQLFederationExecutor createExecutor(final String currentDatabaseName, final String currentSchemaName, final ShardingSphereStatistics statistics,
                                                final JDBCExecutor jdbcExecutor, final ProcessEngine processEngine) {
        return new NoneSQLFederationExecutor();
    }
    
    /**
     * 创建 {@link NoneSQLFederationExecutor} 作为返回值.
     *
     * @see SQLFederationProvider#createPreviewExecutor
     */
    @HighFrequencyInvocation
    @Override
    public SQLFederationExecutor createPreviewExecutor(final String currentDatabaseName, final String currentSchemaName, final ShardingSphereStatistics statistics,
                                                       final ProcessEngine processEngine) {
        return new NoneSQLFederationExecutor();
    }
    
    /**
     * 此实现的类型标识为 {@code "NONE"}.
     *
     * @see SQLFederationProvider#getType
     */
    @Override
    public String getType() {
        return "NONE";
    }
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code true}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#isDefault
     */
    @Override
    public boolean isDefault() {
        return true;
    }
}

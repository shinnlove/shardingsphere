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

package org.apache.shardingsphere.sqlfederation.provider.calcite;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutor;
import org.apache.shardingsphere.infra.executor.sql.process.ProcessEngine;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.statistics.ShardingSphereStatistics;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sqlfederation.compiler.context.CompilerContext;
import org.apache.shardingsphere.sqlfederation.compiler.context.CompilerContextFactory;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationCacheOption;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationExecutor;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationProvider;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 通过 {@link SQLFederationProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "CALCITE"}。
 * Calcite SQL federation provider.
 */
public final class CalciteSQLFederationProvider implements SQLFederationProvider {
    
    private final AtomicReference<CompilerContext> compilerContext = new AtomicReference<>();
    
    private SQLFederationCacheOption executionPlanCache;
    
    /**
     * 此方法实现 {@link SQLFederationProvider#initialize} 定义的契约.
     */
    @Override
    public void initialize(final SQLFederationRuleConfiguration ruleConfig, final Collection<ShardingSphereDatabase> databases) {
        executionPlanCache = ruleConfig.getExecutionPlanCache();
        refresh(databases);
    }
    
    /**
     * 将调用交给 {@code compilerContext.set}.
     *
     * @see SQLFederationProvider#refresh
     */
    @Override
    public void refresh(final Collection<ShardingSphereDatabase> databases) {
        compilerContext.set(CompilerContextFactory.create(databases));
    }
    
    /**
     * 最终按 {@code sqlStatement instanceof SelectStatement} 判断.
     *
     * @see SQLFederationProvider#isSupportedSQLStatement
     */
    @HighFrequencyInvocation
    @Override
    public boolean isSupportedSQLStatement(final SQLStatement sqlStatement) {
        return sqlStatement instanceof SelectStatement;
    }
    
    /**
     * 取 {@code compilerContext.get} 的返回值作为本次调用结果.
     *
     * @return {@code CompilerContext} 类型的结果
     */
    CompilerContext getCompilerContext() {
        return compilerContext.get();
    }
    
    /**
     * 返回当前保存的 {@code executionPlanCache}.
     *
     * @return {@code SQLFederationCacheOption} 类型的结果
     */
    SQLFederationCacheOption getExecutionPlanCache() {
        return executionPlanCache;
    }
    
    /**
     * 创建 {@link CalciteSQLFederationExecutor} 作为返回值.
     *
     * @see SQLFederationProvider#createExecutor
     */
    @HighFrequencyInvocation
    @Override
    public SQLFederationExecutor createExecutor(final String currentDatabaseName, final String currentSchemaName, final ShardingSphereStatistics statistics,
                                                final JDBCExecutor jdbcExecutor, final ProcessEngine processEngine) {
        return new CalciteSQLFederationExecutor(currentDatabaseName, currentSchemaName, statistics, jdbcExecutor, processEngine, this);
    }
    
    /**
     * 创建 {@link CalciteSQLFederationExecutor} 作为返回值.
     *
     * @see SQLFederationProvider#createPreviewExecutor
     */
    @HighFrequencyInvocation
    @Override
    public SQLFederationExecutor createPreviewExecutor(final String currentDatabaseName, final String currentSchemaName, final ShardingSphereStatistics statistics,
                                                       final ProcessEngine processEngine) {
        return new CalciteSQLFederationExecutor(currentDatabaseName, currentSchemaName, statistics, processEngine, this);
    }
    
    /**
     * 此实现的类型标识为 {@code "CALCITE"}.
     *
     * @see SQLFederationProvider#getType
     */
    @Override
    public String getType() {
        return "CALCITE";
    }
}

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
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutorCallback;
import org.apache.shardingsphere.infra.executor.sql.execute.result.ExecuteResult;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.DriverExecutionPrepareEngine;
import org.apache.shardingsphere.sqlfederation.context.SQLFederationContext;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationExecutor;

import java.sql.Connection;
import java.sql.ResultSet;

/**
 * 由 {@link NoneSQLFederationProvider#createExecutor} 构造。调用方可通过 {@link SQLFederationExecutor} 的契约使用该实现。
 * None SQL federation executor.
 */
public final class NoneSQLFederationExecutor implements SQLFederationExecutor {
    
    /**
     * 在处理过程中构造 {@link SQLFederationProviderUnsupportedException}.
     *
     * @see SQLFederationExecutor#executeQuery
     */
    @HighFrequencyInvocation
    @Override
    public ResultSet executeQuery(final DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> prepareEngine,
                                  final JDBCExecutorCallback<? extends ExecuteResult> callback, final SQLFederationContext federationContext) {
        throw new SQLFederationProviderUnsupportedException();
    }
    
    /**
     * 此实现的关闭钩子为空，调用时不释放其他资源.
     */
    @Override
    public void close() {
    }
}

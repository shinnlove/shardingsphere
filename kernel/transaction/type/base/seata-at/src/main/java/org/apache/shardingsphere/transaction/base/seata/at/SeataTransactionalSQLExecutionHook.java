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

package org.apache.shardingsphere.transaction.base.seata.at;

import org.apache.seata.core.context.RootContext;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionProperties;
import org.apache.shardingsphere.infra.executor.sql.hook.SQLExecutionHook;

import java.util.List;

/**
 * 通过 {@link SQLExecutionHook} 服务描述文件注册的提供者。
 * Seata transactional SQL execution hook.
 */
public final class SeataTransactionalSQLExecutionHook implements SQLExecutionHook {
    
    private boolean seataBranch;
    
    /**
     * 在此实现中调用 {@code inGlobalTransaction}.
     *
     * @see SQLExecutionHook#start
     */
    @Override
    public void start(final String dataSourceName, final String sql, final List<Object> params, final ConnectionProperties connectionProps, final boolean isTrunkThread) {
        if (isTrunkThread) {
            if (RootContext.inGlobalTransaction()) {
                SeataXIDContext.set(RootContext.getXID());
            }
        } else if (!RootContext.inGlobalTransaction() && !SeataXIDContext.isEmpty()) {
            RootContext.bind(SeataXIDContext.get());
            seataBranch = true;
        }
    }
    
    /**
     * 在此实现中调用 {@code unbind}.
     *
     * @see SQLExecutionHook#finishSuccess
     */
    @Override
    public void finishSuccess() {
        if (seataBranch) {
            RootContext.unbind();
        }
    }
    
    /**
     * 在此实现中调用 {@code unbind}.
     *
     * @see SQLExecutionHook#finishFailure
     */
    @Override
    public void finishFailure(final Exception cause) {
        if (seataBranch) {
            RootContext.unbind();
        }
    }
}

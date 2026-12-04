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

package org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.handler.update;

import org.apache.shardingsphere.data.pipeline.core.job.api.TransmissionJobAPI;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.RollbackMigrationStatement;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.DistSQLUpdateExecutor;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.sql.SQLException;

/**
 * 执行与 {@link RollbackMigrationStatement} 对应的 DistSQL 更新操作。通过 {@link DistSQLUpdateExecutor} 的 SPI 描述文件注册。
 * Rollback migration executor.
 */
public final class RollbackMigrationExecutor implements DistSQLUpdateExecutor<RollbackMigrationStatement> {
    
    /**
     * 在此实现中调用 {@code rollback}.
     *
     * @see DistSQLUpdateExecutor#executeUpdate
     */
    @Override
    public void executeUpdate(final RollbackMigrationStatement sqlStatement, final ContextManager contextManager) throws SQLException {
        TypedSPILoader.getService(TransmissionJobAPI.class, "MIGRATION").rollback(sqlStatement.getJobId());
    }
    
    /**
     * 此实现的类型标识为 {@code RollbackMigrationStatement.class}.
     *
     * @see DistSQLUpdateExecutor#getType
     */
    @Override
    public Class<RollbackMigrationStatement> getType() {
        return RollbackMigrationStatement.class;
    }
}

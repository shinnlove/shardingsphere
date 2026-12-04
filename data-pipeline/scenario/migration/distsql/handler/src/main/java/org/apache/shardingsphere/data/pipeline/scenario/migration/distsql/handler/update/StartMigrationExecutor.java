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

import org.apache.shardingsphere.data.pipeline.core.job.service.PipelineJobManager;
import org.apache.shardingsphere.data.pipeline.scenario.migration.MigrationJobType;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.StartMigrationStatement;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.DistSQLUpdateExecutor;
import org.apache.shardingsphere.mode.manager.ContextManager;

/**
 * 执行与 {@link StartMigrationStatement} 对应的 DistSQL 更新操作。通过 {@link DistSQLUpdateExecutor} 的 SPI 描述文件注册。
 * Start migration executor.
 */
public final class StartMigrationExecutor implements DistSQLUpdateExecutor<StartMigrationStatement> {
    
    private final PipelineJobManager jobManager = new PipelineJobManager(new MigrationJobType());
    
    /**
     * 将调用交给 {@code jobManager.resume}.
     *
     * @see DistSQLUpdateExecutor#executeUpdate
     */
    @Override
    public void executeUpdate(final StartMigrationStatement sqlStatement, final ContextManager contextManager) {
        jobManager.resume(sqlStatement.getJobId());
    }
    
    /**
     * 此实现的类型标识为 {@code StartMigrationStatement.class}.
     *
     * @see DistSQLUpdateExecutor#getType
     */
    @Override
    public Class<StartMigrationStatement> getType() {
        return StartMigrationStatement.class;
    }
}

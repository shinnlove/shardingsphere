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

package org.apache.shardingsphere.infra.executor.sql.prepare.driver;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;

import java.sql.SQLException;

/**
 * 定义 物理 SQL 执行中的扩展契约。本模块的子类型见 {@link org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.ExecutorJDBCStatementManager}。
 * Executor statement manager.
 * 
 * @param <C> type of resource connection
 * @param <R> type of storage resource
 * @param <O> type of storage resource option
 */
public interface ExecutorStatementManager<C, R, O extends StorageResourceOption> {
    
    /**
     * 创建JDBC 执行资源。
     * Create storage resource.
     *
     * @param connection 数据库连接 (connection)
     * @param connectionMode 连接模式 (connection mode)
     * @param option 选项 (storage resource option)
     * @param databaseType 数据库方言类型 (database type)
     * @return storage resource
     * @throws SQLException SQL exception
     */
    R createStorageResource(C connection, ConnectionMode connectionMode, O option, DatabaseType databaseType) throws SQLException;
    
    /**
     * 创建JDBC 执行资源。
     * Create storage resource.
     *
     * @param executionUnit 目标数据源及其物理 SQL 单元 (execution unit)
     * @param connection 数据库连接 (connection)
     * @param connectionOffset 连接偏移量 (connection offset)
     * @param connectionMode 连接模式 (connection mode)
     * @param option 选项 (storage resource option)
     * @param databaseType 数据库方言类型 (database type)
     * @return storage resource
     * @throws SQLException SQL exception
     */
    R createStorageResource(ExecutionUnit executionUnit, C connection, int connectionOffset, ConnectionMode connectionMode, O option, DatabaseType databaseType) throws SQLException;
}

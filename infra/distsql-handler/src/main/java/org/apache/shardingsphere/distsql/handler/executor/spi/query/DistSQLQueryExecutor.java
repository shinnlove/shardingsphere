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

package org.apache.shardingsphere.distsql.handler.executor.spi.query;

import org.apache.shardingsphere.distsql.statement.DistSQLStatement;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPI;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.sql.SQLException;
import java.util.Collection;

/**
 * 在 DistSQL 查询阶段由 {@code DistSQLQueryExecutor} 执行请求。
 * DistSQL query executor.
 *
 * @param <T> type of DistSQL statement
 */
public interface DistSQLQueryExecutor<T extends DistSQLStatement> extends TypedSPI {
    
    /**
     * 取得当前对象提供的列名集合。
     * Get column names.
     *
     * @param sqlStatement 语法解析得到的语句对象 (DistSQL statement)
     * @return column names
     */
    Collection<String> getColumnNames(T sqlStatement);
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取。
     * Get query result rows.
     *
     * @param sqlStatement 语法解析得到的语句对象 (DistSQL statement)
     * @param contextManager 管理当前实例元数据和运行状态的上下文 (context manager)
     * @return query result rows
     * @throws SQLException SQL exception
     */
    Collection<LocalDataQueryResultRow> getRows(T sqlStatement, ContextManager contextManager) throws SQLException;
    
    /**
     * 取得类型.
     *
     * @see TypedSPI#getType
     */
    @Override
    Class<T> getType();
}

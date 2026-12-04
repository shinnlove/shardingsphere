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

package org.apache.shardingsphere.proxy.backend.session;

import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;

/**
 * 定义 Proxy 后端执行中的{@code ServerPreparedStatement} 契约。
 * Server prepared statement for clients of ShardingSphere-Proxy.
 */
public interface ServerPreparedStatement {
    
    /**
     * 取得SQL。
     * Get SQL of server prepared statement.
     *
     * @return SQL
     */
    String getSql();
    
    /**
     * 取得已绑定的语句上下文。
     * Get {@link SQLStatementContext} of server prepared statement.
     *
     * @return {@link SQLStatementContext}
     */
    SQLStatementContext getSqlStatementContext();
}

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

package org.apache.shardingsphere.proxy.backend.context;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.proxy.backend.connector.jdbc.datasource.JDBCBackendDataSource;
import org.apache.shardingsphere.proxy.backend.handler.ProxyBackendHandlerFactory;
import org.apache.shardingsphere.proxy.backend.handler.distsql.DistSQLProxyBackendHandlerFactory;

/**
 * Proxy 后端执行中的{@code ProxyContext}，保存{@code backendDataSource}、管理当前实例元数据和运行状态的上下文、{@code backendHandlerFactory}。
 * Proxy context.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class ProxyContext {
    
    private static final ProxyContext INSTANCE = new ProxyContext();
    
    private final JDBCBackendDataSource backendDataSource = new JDBCBackendDataSource();
    
    private ContextManager contextManager;
    
    private ProxyBackendHandlerFactory backendHandlerFactory;
    
    private DistSQLProxyBackendHandlerFactory distSQLBackendHandlerFactory;
    
    /**
     * 处理 {@code init} 时使用 {@link ProxyBackendHandlerFactory}、{@link DistSQLProxyBackendHandlerFactory}。
     * Initialize proxy context.
     *
     * @param contextManager 管理当前实例元数据和运行状态的上下文 (context manager)
     */
    public static void init(final ContextManager contextManager) {
        INSTANCE.contextManager = contextManager;
        INSTANCE.backendHandlerFactory = new ProxyBackendHandlerFactory(contextManager);
        INSTANCE.distSQLBackendHandlerFactory = new DistSQLProxyBackendHandlerFactory(contextManager);
    }
    
    /**
     * 返回当前保存的 {@code INSTANCE}。
     * Get instance of proxy context.
     *
     * @return got instance
     */
    public static ProxyContext getInstance() {
        return INSTANCE;
    }
}

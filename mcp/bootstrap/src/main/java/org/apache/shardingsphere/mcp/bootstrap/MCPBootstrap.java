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

package org.apache.shardingsphere.mcp.bootstrap;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.mcp.bootstrap.config.MCPLaunchConfiguration;
import org.apache.shardingsphere.mcp.bootstrap.config.loader.MCPConfigurationLoader;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.MCPRuntimeServer;
import org.slf4j.bridge.SLF4JBridgeHandler;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 从 {@link #main} 可进入MCP 服务的处理逻辑。
 * MCP bootstrap entrance.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MCPBootstrap {
    
    private static final String DEFAULT_CONFIG_PATH = "conf/mcp-http.yaml";
    
    // CHECKSTYLE:OFF
    /**
     * 处理 {@code main} 时使用 {@link MCPRuntimeLauncher}.
     *
     * @param args 调用参数
     * @throws IOException 处理过程中抛出此异常
     * Main entrance.
     *
     * @param args startup arguments
     * @throws IOException when the runtime configuration cannot be loaded
     */
    public static void main(final String[] args) throws IOException {
        // CHECKSTYLE:ON
        installJavaUtilLoggingBridge();
        String configPath = getConfigurationPath(args);
        MCPLaunchConfiguration launchConfig = MCPConfigurationLoader.load(configPath);
        AtomicReference<MCPRuntimeServer> runtimeServerReference = new AtomicReference<>(new MCPRuntimeLauncher(configPath).launch(launchConfig));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> closeRuntimeServer(runtimeServerReference), "shardingsphere-mcp-shutdown"));
    }
    
    private static void installJavaUtilLoggingBridge() {
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();
    }
    
    /**
     * 满足 {@code 0 == args.length}时返回 {@code DEFAULT_CONFIG_PATH}.
     *
     * @param args 调用参数
     * @return 配置路径
     */
    private static String getConfigurationPath(final String[] args) {
        if (0 == args.length) {
            return DEFAULT_CONFIG_PATH;
        }
        String result = args[0].trim();
        return result.isEmpty() ? DEFAULT_CONFIG_PATH : result;
    }
    
    private static void closeRuntimeServer(final AtomicReference<MCPRuntimeServer> runtimeServerReference) {
        MCPRuntimeServer runtimeServer = runtimeServerReference.getAndSet(null);
        if (null != runtimeServer) {
            runtimeServer.stop();
        }
    }
}

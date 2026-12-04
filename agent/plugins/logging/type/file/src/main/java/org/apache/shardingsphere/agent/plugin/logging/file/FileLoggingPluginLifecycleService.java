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

package org.apache.shardingsphere.agent.plugin.logging.file;

import org.apache.shardingsphere.agent.api.PluginConfiguration;
import org.apache.shardingsphere.agent.plugin.core.context.PluginContext;
import org.apache.shardingsphere.agent.spi.PluginLifecycleService;

/**
 * 通过 {@link PluginLifecycleService} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "File"}。
 * File logging plugin lifecycle service.
 */
public final class FileLoggingPluginLifecycleService implements PluginLifecycleService {
    
    /**
     * 在此实现中调用 {@code setEnhancedForProxy}.
     *
     * @see PluginLifecycleService#start
     */
    @Override
    public void start(final PluginConfiguration pluginConfig, final boolean isEnhancedForProxy) {
        PluginContext.getInstance().setEnhancedForProxy(isEnhancedForProxy);
    }
    
    /**
     * 此实现的类型标识为 {@code "File"}.
     *
     * @see PluginLifecycleService#getType
     */
    @Override
    public String getType() {
        return "File";
    }
}

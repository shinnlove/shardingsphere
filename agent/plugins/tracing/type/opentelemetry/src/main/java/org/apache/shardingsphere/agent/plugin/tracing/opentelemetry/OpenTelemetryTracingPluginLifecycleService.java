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

package org.apache.shardingsphere.agent.plugin.tracing.opentelemetry;

import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.autoconfigure.AutoConfiguredOpenTelemetrySdk;
import org.apache.shardingsphere.agent.api.PluginConfiguration;
import org.apache.shardingsphere.agent.plugin.core.context.PluginContext;
import org.apache.shardingsphere.agent.plugin.tracing.opentelemetry.advice.OpenTelemetryJDBCExecutorCallbackAdvice;
import org.apache.shardingsphere.agent.plugin.tracing.opentelemetry.constant.OpenTelemetryConstants;
import org.apache.shardingsphere.agent.spi.PluginLifecycleService;

/**
 * 通过 {@link PluginLifecycleService} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "OpenTelemetry"}。
 * Open telemetry tracing plugin lifecycle service.
 */
public final class OpenTelemetryTracingPluginLifecycleService implements PluginLifecycleService {
    
    /**
     * 此方法实现 {@link PluginLifecycleService#start} 定义的契约.
     */
    @Override
    public void start(final PluginConfiguration pluginConfig, final boolean isEnhancedForProxy) {
        PluginContext.getInstance().setEnhancedForProxy(isEnhancedForProxy);
        pluginConfig.getProps().forEach((key, value) -> setSystemProperty(String.valueOf(key), String.valueOf(value)));
        OpenTelemetrySdk openTelemetrySdk = AutoConfiguredOpenTelemetrySdk.initialize().getOpenTelemetrySdk();
        openTelemetrySdk.getTracer(OpenTelemetryConstants.TRACER_NAME);
    }
    
    /**
     * 设置系统属性.
     *
     * @param key 键
     * @param value 值
     */
    private void setSystemProperty(final String key, final String value) {
        String propertyKey = key.replaceAll("-", ".");
        System.setProperty(propertyKey, String.valueOf(value));
    }
    
    /**
     * 此实现的类型标识为 {@code "OpenTelemetry"}.
     *
     * @see PluginLifecycleService#getType
     */
    @Override
    public String getType() {
        return "OpenTelemetry";
    }
    
    /**
     * 将调用交给 {@code OpenTelemetryJDBCExecutorCallbackAdvice.endAllPendingSpans}.
     *
     * @see PluginLifecycleService#close
     */
    @Override
    public void close() {
        OpenTelemetryJDBCExecutorCallbackAdvice.endAllPendingSpans();
    }
}

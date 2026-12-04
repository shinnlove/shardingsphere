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

package org.apache.shardingsphere.agent.plugin.metrics.prometheus;

import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.HTTPServer;
import io.prometheus.client.hotspot.DefaultExports;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.agent.api.PluginConfiguration;
import org.apache.shardingsphere.agent.plugin.core.config.validator.PluginConfigurationValidator;
import org.apache.shardingsphere.agent.plugin.core.context.PluginContext;
import org.apache.shardingsphere.agent.plugin.metrics.core.exporter.impl.BuildInfoExporter;
import org.apache.shardingsphere.agent.plugin.metrics.core.exporter.impl.jdbc.JDBCMetaDataInfoExporter;
import org.apache.shardingsphere.agent.plugin.metrics.core.exporter.impl.jdbc.JDBCStateExporter;
import org.apache.shardingsphere.agent.plugin.metrics.core.exporter.impl.proxy.ProxyMetaDataInfoExporter;
import org.apache.shardingsphere.agent.plugin.metrics.core.exporter.impl.proxy.ProxyStateExporter;
import org.apache.shardingsphere.agent.plugin.metrics.prometheus.exoprter.PrometheusMetricsExporter;
import org.apache.shardingsphere.agent.spi.PluginLifecycleService;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * 通过 {@link PluginLifecycleService} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Prometheus"}。
 * Prometheus plugin lifecycle service.
 */
@Slf4j
public final class PrometheusPluginLifecycleService implements PluginLifecycleService {
    
    private static final String KEY_JVM_INFORMATION_COLLECTOR_ENABLED = "jvm-information-collector-enabled";
    
    private HTTPServer httpServer;
    
    /**
     * 此方法实现 {@link PluginLifecycleService#start} 定义的契约.
     */
    @Override
    public void start(final PluginConfiguration pluginConfig, final boolean isEnhancedForProxy) {
        PluginContext.getInstance().setEnhancedForProxy(isEnhancedForProxy);
        PluginConfigurationValidator.validatePort(getType(), pluginConfig);
        startServer(pluginConfig, isEnhancedForProxy);
    }
    
    private void startServer(final PluginConfiguration pluginConfig, final boolean isEnhancedForProxy) {
        registerCollector(Boolean.parseBoolean(pluginConfig.getProps().getProperty(KEY_JVM_INFORMATION_COLLECTOR_ENABLED)), isEnhancedForProxy);
        InetSocketAddress socketAddress = getSocketAddress(pluginConfig);
        try {
            httpServer = new HTTPServer(socketAddress, CollectorRegistry.defaultRegistry, true);
            log.info("Prometheus metrics HTTP server `{}:{}` start success.", socketAddress.getHostString(), socketAddress.getPort());
        } catch (final IOException ex) {
            log.error("Prometheus metrics HTTP server start fail.", ex);
        }
    }
    
    /**
     * 处理 {@code registerCollector} 时使用 {@link PrometheusMetricsExporter}、{@link BuildInfoExporter}.
     *
     * @param isCollectJVMInformation is collect JVM information
     * @param isEnhancedForProxy is enhanced for proxy
     */
    private void registerCollector(final boolean isCollectJVMInformation, final boolean isEnhancedForProxy) {
        new PrometheusMetricsExporter(new BuildInfoExporter()).register();
        if (isEnhancedForProxy) {
            registerCollectorForProxy();
        } else {
            registerCollectorForJDBC();
        }
        if (isCollectJVMInformation) {
            DefaultExports.initialize();
        }
    }
    
    /**
     * 处理 {@code registerCollectorForProxy} 时使用 {@link PrometheusMetricsExporter}、{@link ProxyStateExporter}.
     */
    private void registerCollectorForProxy() {
        new PrometheusMetricsExporter(new ProxyStateExporter()).register();
        new PrometheusMetricsExporter(new ProxyMetaDataInfoExporter()).register();
    }
    
    /**
     * 处理 {@code registerCollectorForJDBC} 时使用 {@link PrometheusMetricsExporter}、{@link JDBCStateExporter}.
     */
    private void registerCollectorForJDBC() {
        new PrometheusMetricsExporter(new JDBCStateExporter()).register();
        new PrometheusMetricsExporter(new JDBCMetaDataInfoExporter()).register();
    }
    
    private InetSocketAddress getSocketAddress(final PluginConfiguration pluginConfig) {
        return isNullOrEmpty(pluginConfig.getHost()) ? new InetSocketAddress(pluginConfig.getPort()) : new InetSocketAddress(pluginConfig.getHost(), pluginConfig.getPort());
    }
    
    /**
     * 最终按 {@code null == value || value.isEmpty()} 判断.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean isNullOrEmpty(final String value) {
        return null == value || value.isEmpty();
    }
    
    /**
     * 在此实现中调用 {@code stop}.
     *
     * @see PluginLifecycleService#close
     */
    @Override
    public void close() {
        if (null != httpServer) {
            httpServer.stop();
        }
    }
    
    /**
     * 此实现的类型标识为 {@code "Prometheus"}.
     *
     * @see PluginLifecycleService#getType
     */
    @Override
    public String getType() {
        return "Prometheus";
    }
}

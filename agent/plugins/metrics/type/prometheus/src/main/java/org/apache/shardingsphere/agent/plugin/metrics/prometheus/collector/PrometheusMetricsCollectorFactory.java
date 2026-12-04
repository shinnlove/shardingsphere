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

package org.apache.shardingsphere.agent.plugin.metrics.prometheus.collector;

import org.apache.shardingsphere.agent.plugin.metrics.core.collector.MetricsCollector;
import org.apache.shardingsphere.agent.plugin.metrics.core.collector.MetricsCollectorFactory;
import org.apache.shardingsphere.agent.plugin.metrics.core.config.MetricConfiguration;
import org.apache.shardingsphere.agent.plugin.metrics.prometheus.collector.type.PrometheusMetricsCounterCollector;
import org.apache.shardingsphere.agent.plugin.metrics.prometheus.collector.type.PrometheusMetricsGaugeCollector;
import org.apache.shardingsphere.agent.plugin.metrics.prometheus.collector.type.PrometheusMetricsGaugeMetricFamilyCollector;
import org.apache.shardingsphere.agent.plugin.metrics.prometheus.collector.type.PrometheusMetricsHistogramCollector;
import org.apache.shardingsphere.agent.plugin.metrics.prometheus.collector.type.PrometheusMetricsSummaryCollector;

/**
 * 通过 {@link MetricsCollectorFactory} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Prometheus"}。
 * Metrics collector factory of Prometheus.
 */
public final class PrometheusMetricsCollectorFactory implements MetricsCollectorFactory {
    
    /**
     * 异常分支抛出 {@code UnsupportedOperationException}.
     *
     * @see MetricsCollectorFactory#create
     */
    @Override
    public MetricsCollector create(final MetricConfiguration metricConfig) {
        switch (metricConfig.getType()) {
            case COUNTER:
                return new PrometheusMetricsCounterCollector(metricConfig);
            case GAUGE:
                return new PrometheusMetricsGaugeCollector(metricConfig);
            case HISTOGRAM:
                return new PrometheusMetricsHistogramCollector(metricConfig);
            case SUMMARY:
                return new PrometheusMetricsSummaryCollector(metricConfig);
            case GAUGE_METRIC_FAMILY:
                return new PrometheusMetricsGaugeMetricFamilyCollector(metricConfig);
            default:
                throw new UnsupportedOperationException(String.format("Can not support type `%s`.", metricConfig.getType()));
        }
    }
    
    /**
     * 此实现的类型标识为 {@code "Prometheus"}.
     *
     * @see org.apache.shardingsphere.agent.plugin.core.spi.PluginTypedSPI#getType
     */
    @Override
    public String getType() {
        return "Prometheus";
    }
}

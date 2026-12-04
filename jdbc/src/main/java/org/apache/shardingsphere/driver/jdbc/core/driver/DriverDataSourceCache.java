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

package org.apache.shardingsphere.driver.jdbc.core.driver;

import lombok.Getter;
import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.url.core.ShardingSphereURL;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 以完整 URL 为键延迟构造逻辑数据源。连接的生命周期属于调用方，规则和连接池的生命周期属于缓存中的数据源。
 * Driver data source cache.
 */
@Getter
public final class DriverDataSourceCache {
    
    /** 按完整 JDBC URL 缓存逻辑数据源.  */
    private final Map<String, DataSource> dataSourceMap = new ConcurrentHashMap<>();
    
    /**
     * 命中完整 URL 时直接返回缓存对象。首次访问该 URL 才解析配置并创建数据源，同一键的并发初始化由 computeIfAbsent 协调。
     * Get data source.
     *
     * @param url 连接地址 (URL)
     * @param urlPrefix 驱动 URL 前缀 (URL prefix)
     * @return 数据源 (got data source)
     */
    public DataSource get(final String url, final String urlPrefix) {
        if (dataSourceMap.containsKey(url)) {
            return dataSourceMap.get(url);
        }
        return dataSourceMap.computeIfAbsent(url, driverUrl -> createDataSource(ShardingSphereURL.parse(driverUrl.substring(urlPrefix.length()))));
    }
    
    /**
     * 按 URL 加载器的返回类型选择工厂.模式配置走 Java 工厂，配置文件内容走 YAML 工厂.
     *
     * @param url 连接地址
     * @param <T> 此调用使用的类型参数
     * @return 数据源
     * @throws T 处理过程中抛出此异常
     */
    @SuppressWarnings("unchecked")
    private <T extends Throwable> DataSource createDataSource(final ShardingSphereURL url) throws T {
        try {
            ShardingSphereURLLoadEngine urlLoadEngine = new ShardingSphereURLLoadEngine(url);
            Object loadedContent = urlLoadEngine.loadContent();
            return loadedContent instanceof ModeConfiguration
                    ? ShardingSphereDataSourceFactory.createDataSource(url.getQueryProps().getProperty("databaseName"), (ModeConfiguration) loadedContent)
                    : YamlShardingSphereDataSourceFactory.createDataSource((byte[]) loadedContent);
        } catch (final IOException ex) {
            throw (T) new SQLException(ex);
        } catch (final SQLException ex) {
            throw (T) ex;
        }
    }
}

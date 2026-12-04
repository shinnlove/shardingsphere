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

package org.apache.shardingsphere.infra.datasource.pool.hikari.detector;

import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.datasource.pool.destroyer.DataSourcePoolActiveDetector;

import javax.sql.DataSource;

/**
 * 通过 {@link DataSourcePoolActiveDetector} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "com.zaxxer.hikari.HikariDataSource"}。
 * Hikari data source pool active detector.
 */
public final class HikariDataSourcePoolActiveDetector implements DataSourcePoolActiveDetector {
    
    /**
     * 最终按 {@code 0 != getActiveConnections(dataSource)} 判断.
     *
     * @see DataSourcePoolActiveDetector#containsActiveConnection
     */
    @Override
    public boolean containsActiveConnection(final DataSource dataSource) {
        return 0 != getActiveConnections(dataSource);
    }
    
    /**
     * 上层入口见 {@link #containsActiveConnection}.
     *
     * @param dataSource 数据源
     * @return {@code int} 类型的结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private int getActiveConnections(final DataSource dataSource) {
        Object hikariPoolMXBean = dataSource.getClass().getMethod("getHikariPoolMXBean").invoke(dataSource);
        return null == hikariPoolMXBean ? 0 : (int) hikariPoolMXBean.getClass().getMethod("getActiveConnections").invoke(hikariPoolMXBean);
    }
    
    /**
     * 此实现的类型标识为 {@code "com.zaxxer.hikari.HikariDataSource"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "com.zaxxer.hikari.HikariDataSource";
    }
}

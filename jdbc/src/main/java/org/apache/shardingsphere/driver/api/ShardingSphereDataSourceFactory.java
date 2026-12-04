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

package org.apache.shardingsphere.driver.api;

import com.google.common.base.Strings;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.DefaultDatabase;
import org.apache.shardingsphere.driver.jdbc.core.datasource.ShardingSphereDataSource;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Properties;

/**
 * Java 配置的 JDBC 门面。各重载接收逻辑库名、运行模式、物理数据源和规则，最终构造 ShardingSphereDataSource。
 * ShardingSphere data source factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShardingSphereDataSourceFactory {
    
    /**
     * 取 {@code createDataSource} 的返回值作为本次调用结果。
     * Create ShardingSphere data source.
     *
     * @param modeConfig 运行模式配置 (mode configuration)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final ModeConfiguration modeConfig) throws SQLException {
        return createDataSource(DefaultDatabase.LOGIC_NAME, modeConfig);
    }
    
    /**
     * 创建 {@link ShardingSphereDataSource} 作为返回值。
     * Create ShardingSphere data source.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param modeConfig 运行模式配置 (mode configuration)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final String databaseName, final ModeConfiguration modeConfig) throws SQLException {
        return new ShardingSphereDataSource(getDatabaseName(databaseName), modeConfig);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param modeConfig 运行模式配置 (mode configuration)
     * @param dataSourceMap 按名称索引的数据源 (data source map)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final ModeConfiguration modeConfig,
                                              final Map<String, DataSource> dataSourceMap, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource(DefaultDatabase.LOGIC_NAME, modeConfig, dataSourceMap, configs, props);
    }
    
    /**
     * 创建数据源。构造过程使用 {@link ShardingSphereDataSource}。
     * Create ShardingSphere data source.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param modeConfig 运行模式配置 (mode configuration)
     * @param dataSourceMap 按名称索引的数据源 (data source map)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final String databaseName, final ModeConfiguration modeConfig,
                                              final Map<String, DataSource> dataSourceMap, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return new ShardingSphereDataSource(getDatabaseName(databaseName),
                modeConfig, null == dataSourceMap ? new LinkedHashMap<>() : dataSourceMap, null == configs ? new LinkedList<>() : configs, props);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param modeConfig 运行模式配置 (mode configuration)
     * @param dataSource 数据源 (data source)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final String databaseName, final ModeConfiguration modeConfig,
                                              final DataSource dataSource, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource(databaseName, modeConfig, Collections.singletonMap(getDatabaseName(databaseName), dataSource), configs, props);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param modeConfig 运行模式配置 (mode configuration)
     * @param dataSource 数据源 (data source)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final ModeConfiguration modeConfig,
                                              final DataSource dataSource, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource(modeConfig, Collections.singletonMap(DefaultDatabase.LOGIC_NAME, dataSource), configs, props);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param dataSourceMap 按名称索引的数据源 (data source map)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final Map<String, DataSource> dataSourceMap, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource((ModeConfiguration) null, dataSourceMap, configs, props);
    }
    
    /**
     * 取 {@code createDataSource} 的返回值作为本次调用结果。
     * Create ShardingSphere data source.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param dataSourceMap 按名称索引的数据源 (data source map)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final String databaseName,
                                              final Map<String, DataSource> dataSourceMap, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource(databaseName, null, dataSourceMap, configs, props);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param dataSource 数据源 (data source)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final DataSource dataSource, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource((ModeConfiguration) null, dataSource, configs, props);
    }
    
    /**
     * 取 {@code createDataSource} 的返回值作为本次调用结果。
     * Create ShardingSphere data source.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param dataSource 数据源 (data source)
     * @param configs rule configurations
     * @param props 配置属性 (properties for data source)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static DataSource createDataSource(final String databaseName, final DataSource dataSource, final Collection<RuleConfiguration> configs, final Properties props) throws SQLException {
        return createDataSource(databaseName, null, dataSource, configs, props);
    }
    
    /**
     * 取得逻辑数据库名称.
     *
     * @param databaseName 逻辑数据库名称
     * @return 逻辑数据库名称
     */
    private static String getDatabaseName(final String databaseName) {
        return Strings.isNullOrEmpty(databaseName) ? DefaultDatabase.LOGIC_NAME : databaseName;
    }
}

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

package org.apache.shardingsphere.driver.api.yaml;

import com.google.common.base.Strings;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.DefaultDatabase;
import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.driver.yaml.YamlJDBCConfiguration;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.creator.DataSourcePoolCreator;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.metadata.database.DatabaseNameValidator;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.infra.yaml.config.swapper.mode.YamlModeConfigurationSwapper;
import org.apache.shardingsphere.infra.yaml.config.swapper.resource.YamlDataSourceConfigurationSwapper;
import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapperEngine;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 将 JDBC 的 YAML 输入转换成数据源与规则。文件和字节数组入口汇入相同的配置对象处理路径。调用方提供 DataSource 时沿用传入的连接池。
 * ShardingSphere data source factory for YAML.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class YamlShardingSphereDataSourceFactory {
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param yamlFile YAML 配置文件 (YAML file for rule configurations)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static DataSource createDataSource(final File yamlFile) throws SQLException, IOException {
        return createDataSource(YamlEngine.unmarshal(yamlFile, YamlJDBCConfiguration.class));
    }
    
    /**
     * 由 YAML 中的数据源属性创建连接池，将规则转换为 Java 配置，最后交给 {@link ShardingSphereDataSourceFactory}.
     *
     * @param jdbcConfig jdbc config
     * @return 数据源
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private static DataSource createDataSource(final YamlJDBCConfiguration jdbcConfig) throws SQLException {
        String databaseName = jdbcConfig.getDatabaseName();
        ModeConfiguration modeConfig = null == jdbcConfig.getMode() ? null : new YamlModeConfigurationSwapper().swapToObject(jdbcConfig.getMode());
        jdbcConfig.rebuild();
        // 将带标签的 YAML 规则转换成 Java 配置；算法和实际分片表要到运行时规则构建阶段才会产生。
        Collection<RuleConfiguration> ruleConfigs = new YamlRuleConfigurationSwapperEngine().swapToRuleConfigurations(jdbcConfig.getRules());
        Map<String, DataSourcePoolProperties> dataSourcePoolPropsMap = new YamlDataSourceConfigurationSwapper().getDataSourcePoolPropertiesMap(jdbcConfig.getDataSources());
        Properties props = jdbcConfig.getProps();
        DatabaseNameValidator.validate(databaseName);
        return ShardingSphereDataSourceFactory.createDataSource(databaseName, modeConfig, DataSourcePoolCreator.create(dataSourcePoolPropsMap, true), ruleConfigs, props);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param yamlBytes YAML 配置内容 (YAML bytes for rule configurations)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static DataSource createDataSource(final byte[] yamlBytes) throws SQLException, IOException {
        return createDataSource(YamlEngine.unmarshal(yamlBytes, YamlJDBCConfiguration.class));
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param dataSourceMap 按名称索引的数据源 (data source map)
     * @param yamlFile YAML 配置文件 (YAML file for rule configurations)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static DataSource createDataSource(final Map<String, DataSource> dataSourceMap, final File yamlFile) throws SQLException, IOException {
        return createDataSource(dataSourceMap, YamlEngine.unmarshal(yamlFile, YamlJDBCConfiguration.class));
    }
    
    /**
     * 创建数据源.构造过程使用 {@link YamlModeConfigurationSwapper}.
     *
     * @param dataSourceMap 按名称索引的数据源
     * @param jdbcConfig jdbc config
     * @return 数据源
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private static DataSource createDataSource(final Map<String, DataSource> dataSourceMap, final YamlJDBCConfiguration jdbcConfig) throws SQLException {
        String databaseName = jdbcConfig.getDatabaseName();
        ModeConfiguration modeConfig = null == jdbcConfig.getMode() ? null : new YamlModeConfigurationSwapper().swapToObject(jdbcConfig.getMode());
        jdbcConfig.rebuild();
        // 将带标签的 YAML 规则转换成 Java 配置；算法和实际分片表要到运行时规则构建阶段才会产生。
        Collection<RuleConfiguration> ruleConfigs = new YamlRuleConfigurationSwapperEngine().swapToRuleConfigurations(jdbcConfig.getRules());
        Properties props = jdbcConfig.getProps();
        DatabaseNameValidator.validate(databaseName);
        return ShardingSphereDataSourceFactory.createDataSource(databaseName, modeConfig, dataSourceMap, ruleConfigs, props);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param dataSource 数据源 (data source)
     * @param yamlFile YAML 配置文件 (YAML file for rule configurations)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static DataSource createDataSource(final DataSource dataSource, final File yamlFile) throws SQLException, IOException {
        return createDataSource(dataSource, YamlEngine.unmarshal(yamlFile, YamlJDBCConfiguration.class));
    }
    
    /**
     * 创建数据源.
     *
     * @param dataSource 数据源
     * @param jdbcConfig jdbc config
     * @return 数据源
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private static DataSource createDataSource(final DataSource dataSource, final YamlJDBCConfiguration jdbcConfig) throws SQLException {
        Map<String, DataSource> dataSourceMap = new LinkedHashMap<>(
                Collections.singletonMap(Strings.isNullOrEmpty(jdbcConfig.getDatabaseName()) ? DefaultDatabase.LOGIC_NAME : jdbcConfig.getDatabaseName(), dataSource));
        return createDataSource(dataSourceMap, jdbcConfig);
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param dataSourceMap 按名称索引的数据源 (data source map)
     * @param yamlBytes YAML 配置内容 (YAML bytes for rule configurations)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static DataSource createDataSource(final Map<String, DataSource> dataSourceMap, final byte[] yamlBytes) throws SQLException, IOException {
        return createDataSource(dataSourceMap, YamlEngine.unmarshal(yamlBytes, YamlJDBCConfiguration.class));
    }
    
    /**
     * 创建数据源。
     * Create ShardingSphere data source.
     *
     * @param dataSource 数据源 (data source)
     * @param yamlBytes YAML 配置内容 (YAML bytes for rule configurations)
     * @return 数据源 (ShardingSphere data source)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static DataSource createDataSource(final DataSource dataSource, final byte[] yamlBytes) throws SQLException, IOException {
        return createDataSource(dataSource, YamlEngine.unmarshal(yamlBytes, YamlJDBCConfiguration.class));
    }
}

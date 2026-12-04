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

package org.apache.shardingsphere.distsql.handler.executor.configuration.imports;

import org.apache.shardingsphere.distsql.handler.executor.configuration.yaml.YamlDatabaseConfiguration;
import org.apache.shardingsphere.distsql.handler.executor.configuration.yaml.swapper.YamlDatabaseConfigurationSwapper;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.DistSQLUpdateExecutor;
import org.apache.shardingsphere.distsql.statement.type.ral.updatable.ImportDatabaseConfigurationStatement;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.exception.generic.FileIOException;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;

/**
 * 执行与 {@link ImportDatabaseConfigurationStatement} 对应的 DistSQL 管理操作。通过 {@link DistSQLUpdateExecutor} 的 SPI 描述文件注册。
 * Import database configuration executor.
 */
public final class ImportDatabaseConfigurationExecutor implements DistSQLUpdateExecutor<ImportDatabaseConfigurationStatement> {
    
    /**
     * 本方法包含 {@link YamlDatabaseConfigurationSwapper}、{@link YamlDatabaseConfigurationImportExecutor} 的构造逻辑.
     *
     * @see DistSQLUpdateExecutor#executeUpdate
     */
    @Override
    public void executeUpdate(final ImportDatabaseConfigurationStatement sqlStatement, final ContextManager contextManager) {
        YamlDatabaseConfiguration yamlConfig = getYamlDatabaseConfiguration(sqlStatement);
        YamlDatabaseConfigurationSwapper swapper = new YamlDatabaseConfigurationSwapper();
        String databaseName = yamlConfig.getDatabaseName();
        Map<String, DataSourcePoolProperties> dataSourceProps = swapper.swapDataSourceProperties(yamlConfig.getDataSources());
        Collection<RuleConfiguration> ruleConfigs = swapper.swapRuleConfigurations(yamlConfig.getRules());
        new YamlDatabaseConfigurationImportExecutor(contextManager).importDatabaseConfiguration(databaseName, dataSourceProps, ruleConfigs);
    }
    
    /**
     * 本方法的异常处理涉及 {@code FileIOException}，可从抛出位置向上查看原始失败原因.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return {@code YamlDatabaseConfiguration} 类型的结果
     * @throws FileIOException 命中方法体中的异常分支
     */
    private YamlDatabaseConfiguration getYamlDatabaseConfiguration(final ImportDatabaseConfigurationStatement sqlStatement) {
        File file = new File(sqlStatement.getFilePath());
        try {
            return YamlEngine.unmarshal(file, YamlDatabaseConfiguration.class);
        } catch (final IOException ignore) {
            throw new FileIOException(file);
        }
    }
    
    /**
     * 此实现的类型标识为 {@code ImportDatabaseConfigurationStatement.class}.
     *
     * @see DistSQLUpdateExecutor#getType
     */
    @Override
    public Class<ImportDatabaseConfigurationStatement> getType() {
        return ImportDatabaseConfigurationStatement.class;
    }
}

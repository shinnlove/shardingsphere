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

package org.apache.shardingsphere.mode.persist.service;

import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereView;

import java.util.Collection;
import java.util.Map;
import java.util.Properties;

/**
 * 定义 运行模式与元数据治理中的{@code MetaDataManagerPersistService} 契约。
 * Meta data manager persist service.
 */
public interface MetaDataManagerPersistService {
    
    /**
     * 创建数据库。
     * Create database.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     */
    void createDatabase(String databaseName);
    
    /**
     * Drop database.
     *
     * @param database database
     */
    void dropDatabase(ShardingSphereDatabase database);
    
    /**
     * 创建Schema。
     * Create schema.
     *
     * @param database 数据库 (database)
     * @param schemaName Schema 名称 (schema name)
     */
    void createSchema(ShardingSphereDatabase database, String schemaName);
    
    /**
     * Rename schema.
     *
     * @param database database
     * @param schemaName schema name
     * @param renameSchemaName rename schema name
     */
    void renameSchema(ShardingSphereDatabase database, String schemaName, String renameSchemaName);
    
    /**
     * Drop schema.
     *
     * @param database database
     * @param schemaNames schema names
     */
    void dropSchema(ShardingSphereDatabase database, Collection<String> schemaNames);
    
    /**
     * 创建表。
     * Create table.
     *
     * @param database 数据库 (database)
     * @param schemaName Schema 名称 (schema name)
     * @param table 表 (table)
     */
    void createTable(ShardingSphereDatabase database, String schemaName, ShardingSphereTable table);
    
    /**
     * Drop tables.
     *
     * @param database database
     * @param schemaName schema name
     * @param tableNames table names
     */
    void dropTables(ShardingSphereDatabase database, String schemaName, Collection<String> tableNames);
    
    /**
     * Alter tables.
     *
     * @param database database
     * @param schemaName schema name
     * @param alteredTables altered tables
     */
    void alterTables(ShardingSphereDatabase database, String schemaName, Collection<ShardingSphereTable> alteredTables);
    
    /**
     * Alter views.
     *
     * @param database database
     * @param schemaName schema name
     * @param alteredViews altered views
     */
    void alterViews(ShardingSphereDatabase database, String schemaName, Collection<ShardingSphereView> alteredViews);
    
    /**
     * Drop views.
     *
     * @param database database
     * @param schemaName schema name
     * @param droppedViews dropped views
     */
    void dropViews(ShardingSphereDatabase database, String schemaName, Collection<String> droppedViews);
    
    /**
     * 注册存储单元集合。
     * Register storage units.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param toBeRegisteredProps to be registered storage unit properties
     */
    void registerStorageUnits(String databaseName, Map<String, DataSourcePoolProperties> toBeRegisteredProps);
    
    /**
     * Alter storage units.
     *
     * @param database database
     * @param toBeUpdatedProps to be updated storage unit properties
     */
    void alterStorageUnits(ShardingSphereDatabase database, Map<String, DataSourcePoolProperties> toBeUpdatedProps);
    
    /**
     * Unregister storage units.
     * @param database database
     * @param toBeDroppedStorageUnitNames to be dropped storage unit names
     */
    void unregisterStorageUnits(ShardingSphereDatabase database, Collection<String> toBeDroppedStorageUnitNames);
    
    /**
     * Alter single rule configuration.
     *
     * @param database database
     * @param ruleMetaData rule meta data
     */
    void alterSingleRuleConfiguration(ShardingSphereDatabase database, RuleMetaData ruleMetaData);
    
    /**
     * Alter rule configuration.
     *
     * @param database database
     * @param toBeAlteredRuleConfig to be altered rule config
     */
    void alterRuleConfiguration(ShardingSphereDatabase database, RuleConfiguration toBeAlteredRuleConfig);
    
    /**
     * 移除规则配置条目。
     * Remove rule configuration item.
     *
     * @param database 数据库 (database)
     * @param toBeRemovedRuleItemConfig to be removed rule item config
     */
    void removeRuleConfigurationItem(ShardingSphereDatabase database, RuleConfiguration toBeRemovedRuleItemConfig);
    
    /**
     * 移除规则配置。
     * Remove rule configuration.
     *
     * @param database 数据库 (database)
     * @param toBeRemovedRuleConfig to be removed rule configuration
     * @param ruleType 规则类型 (rule type)
     */
    void removeRuleConfiguration(ShardingSphereDatabase database, RuleConfiguration toBeRemovedRuleConfig, String ruleType);
    
    /**
     * Alter global rule configuration.
     *
     * @param globalRuleConfig global rule config
     */
    void alterGlobalRuleConfiguration(RuleConfiguration globalRuleConfig);
    
    /**
     * Alter properties.
     *
     * @param props pros
     */
    void alterProperties(Properties props);
}

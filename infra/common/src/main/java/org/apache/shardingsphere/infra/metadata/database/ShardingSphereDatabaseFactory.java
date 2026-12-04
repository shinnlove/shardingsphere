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

package org.apache.shardingsphere.infra.metadata.database;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.DefaultSchemaNameResolver;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.database.DatabaseConfiguration;
import org.apache.shardingsphere.infra.config.database.impl.DataSourceProvidedDatabaseConfiguration;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.instance.ComputeNodeInstanceContext;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.builder.GenericSchemaBuilder;
import org.apache.shardingsphere.infra.metadata.database.schema.builder.GenericSchemaBuilderMaterial;
import org.apache.shardingsphere.infra.metadata.database.schema.builder.SystemSchemaBuilder;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContextFactory;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.builder.database.DatabaseRulesBuilder;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 组装逻辑数据库运行视图，把存储资源、数据库级规则和 Schema 元数据放进同一个 ShardingSphereDatabase。
 * ShardingSphere database factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShardingSphereDatabaseFactory {
    
    /**
     * 处理 {@code create} 时使用 {@link DataSourceProvidedDatabaseConfiguration}、{@link ResourceMetaData}。
     * Create system database.
     *
     * @param name 名称 (system database name)
     * @param protocolType 当前操作使用的数据库协议类型 (protocol database type)
     * @param props 配置属性 (configuration properties)
     * @return 逻辑数据库 (created system database)
     */
    public static ShardingSphereDatabase create(final String name, final DatabaseType protocolType, final ConfigurationProperties props) {
        DatabaseConfiguration databaseConfig = new DataSourceProvidedDatabaseConfiguration(new LinkedHashMap<>(), new LinkedList<>());
        ResourceMetaData resourceMetaData = new ResourceMetaData(databaseConfig.getDataSources(), databaseConfig.getStorageUnits());
        Map<String, ShardingSphereSchema> systemSchemas = SystemSchemaBuilder.build(name, protocolType, props);
        String defaultSchemaName = DefaultSchemaNameResolver.resolveProtocol(protocolType, name);
        if (!systemSchemas.containsKey(defaultSchemaName)) {
            systemSchemas.put(defaultSchemaName, new ShardingSphereSchema(defaultSchemaName, protocolType));
        }
        return new ShardingSphereDatabase(name, protocolType, resourceMetaData, new RuleMetaData(new LinkedList<>()), systemSchemas.values(), props);
    }
    
    /**
     * Create database.
     *
     * @param name database name
     * @param protocolType database protocol type
     * @param databaseConfig database configuration
     * @param props configuration properties
     * @param computeNodeInstanceContext compute node instance context
     * @return created database
     * @throws SQLException SQL exception
     */
    public static ShardingSphereDatabase create(final String name, final DatabaseType protocolType, final DatabaseConfiguration databaseConfig,
                                                final ConfigurationProperties props, final ComputeNodeInstanceContext computeNodeInstanceContext) throws SQLException {
        return createWithRevisionCandidateSchemas(name, protocolType, databaseConfig, props, computeNodeInstanceContext, Collections.emptyList());
    }
    
    /**
     * 在处理过程中构造 {@link ConfigurationProperties}。
     * Create database.
     *
     * @param name 名称 (database name)
     * @param protocolType 当前操作使用的数据库协议类型 (database protocol type)
     * @param databaseConfig 数据库配置 (database configuration)
     * @param computeNodeInstanceContext 计算节点实例上下文 (compute node instance context)
     * @param schemas Schema集合 (schemas)
     * @return 逻辑数据库 (created database)
     */
    public static ShardingSphereDatabase create(final String name, final DatabaseType protocolType, final DatabaseConfiguration databaseConfig,
                                                final ComputeNodeInstanceContext computeNodeInstanceContext, final Collection<ShardingSphereSchema> schemas) {
        return create(name, protocolType, databaseConfig, new ConfigurationProperties(new Properties()), computeNodeInstanceContext, schemas);
    }
    
    /**
     * 本方法包含 {@link ResourceMetaData}、{@link ShardingSphereDatabase}、{@link RuleMetaData} 的构造逻辑。
     * Create database.
     *
     * @param name 名称 (database name)
     * @param protocolType 当前操作使用的数据库协议类型 (database protocol type)
     * @param databaseConfig 数据库配置 (database configuration)
     * @param props 配置属性 (configuration properties)
     * @param computeNodeInstanceContext 计算节点实例上下文 (compute node instance context)
     * @param schemas Schema集合 (schemas)
     * @return 逻辑数据库 (created database)
     */
    public static ShardingSphereDatabase create(final String name, final DatabaseType protocolType, final DatabaseConfiguration databaseConfig,
                                                final ConfigurationProperties props, final ComputeNodeInstanceContext computeNodeInstanceContext, final Collection<ShardingSphereSchema> schemas) {
        ResourceMetaData resourceMetaData = new ResourceMetaData(databaseConfig.getDataSources(), databaseConfig.getStorageUnits());
        Collection<ShardingSphereRule> rules = DatabaseRulesBuilder.build(name, protocolType, databaseConfig, computeNodeInstanceContext, resourceMetaData);
        return new ShardingSphereDatabase(name, protocolType, resourceMetaData, new RuleMetaData(rules), schemas, props);
    }
    
    /**
     * 处理 {@code createWithRevisionCandidateSchemas} 时使用 {@link ResourceMetaData}、{@link GenericSchemaBuilderMaterial}。
     * Create database with revision candidate schemas.
     *
     * @param name 名称 (database name)
     * @param protocolType 当前操作使用的数据库协议类型 (database protocol type)
     * @param databaseConfig 数据库配置 (database configuration)
     * @param props 配置属性 (configuration properties)
     * @param computeNodeInstanceContext 计算节点实例上下文 (compute node instance context)
     * @param revisionCandidateSchemas revision candidate schemas
     * @return 逻辑数据库 (created database)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public static ShardingSphereDatabase createWithRevisionCandidateSchemas(final String name, final DatabaseType protocolType, final DatabaseConfiguration databaseConfig,
                                                                            final ConfigurationProperties props, final ComputeNodeInstanceContext computeNodeInstanceContext,
                                                                            final Collection<ShardingSphereSchema> revisionCandidateSchemas) throws SQLException {
        ResourceMetaData resourceMetaData = new ResourceMetaData(databaseConfig.getDataSources(), databaseConfig.getStorageUnits());
        DatabaseIdentifierContext identifierContext = DatabaseIdentifierContextFactory.create(protocolType, resourceMetaData, props);
        Collection<ShardingSphereRule> databaseRules = DatabaseRulesBuilder.build(name, protocolType, databaseConfig, computeNodeInstanceContext, resourceMetaData);
        Map<String, ShardingSphereSchema> schemas = new ConcurrentHashMap<>(GenericSchemaBuilder.buildWithInventoryCheck(protocolType,
                new GenericSchemaBuilderMaterial(resourceMetaData.getStorageUnits(), databaseRules, props, DefaultSchemaNameResolver.resolveProtocol(protocolType, name),
                        identifierContext, revisionCandidateSchemas)));
        SystemSchemaBuilder.build(name, protocolType, props).forEach(schemas::putIfAbsent);
        return new ShardingSphereDatabase(name, protocolType, resourceMetaData, new RuleMetaData(databaseRules), schemas.values(), props);
    }
}

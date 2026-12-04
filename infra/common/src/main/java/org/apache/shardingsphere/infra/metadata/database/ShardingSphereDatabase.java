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
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.decorator.RuleConfigurationDecorator;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.MissingRequiredStorageUnitsException;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContextFactory;
import org.apache.shardingsphere.infra.metadata.identifier.IdentifierIndex;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.datanode.MutableDataNodeRuleAttribute;
import org.apache.shardingsphere.infra.rule.attribute.datasource.DataSourceMapperRuleAttribute;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 由 {@link ShardingSphereDatabaseFactory#createWithRevisionCandidateSchemas} 构造。
 * ShardingSphere database.
 */
@Getter
public final class ShardingSphereDatabase {
    
    private final String name;
    
    private final DatabaseType protocolType;
    
    private final ResourceMetaData resourceMetaData;
    
    private volatile RuleMetaData ruleMetaData;
    
    private final DatabaseIdentifierContext identifierContext;
    
    @Getter(AccessLevel.NONE)
    private final IdentifierIndex<ShardingSphereSchema> schemaIndex;
    
    /**
     * Construct database with protocol-aware identifier rules.
     *
     * @param name database name
     * @param protocolType protocol type
     * @param resourceMetaData resource meta data
     * @param ruleMetaData rule meta data
     * @param schemas schemas
     * @param props configuration properties
     */
    public ShardingSphereDatabase(final String name, final DatabaseType protocolType, final ResourceMetaData resourceMetaData,
                                  final RuleMetaData ruleMetaData, final Collection<ShardingSphereSchema> schemas, final ConfigurationProperties props) {
        this(name, protocolType, resourceMetaData, ruleMetaData, schemas, DatabaseIdentifierContextFactory.create(protocolType, resourceMetaData, props));
    }
    
    /**
     * 初始化 {@code schemaIndex}，由 {@code IdentifierIndex<>} 承担该对象内的相应职责.
     *
     * @param name 名称
     * @param protocolType 当前操作使用的数据库协议类型
     * @param resourceMetaData 存储资源元数据
     * @param ruleMetaData 规则元数据
     * @param schemas Schema集合
     * @param identifierContext 标识符上下文
     */
    private ShardingSphereDatabase(final String name, final DatabaseType protocolType, final ResourceMetaData resourceMetaData,
                                   final RuleMetaData ruleMetaData, final Collection<ShardingSphereSchema> schemas, final DatabaseIdentifierContext identifierContext) {
        this.name = name;
        this.protocolType = protocolType;
        this.resourceMetaData = resourceMetaData;
        this.ruleMetaData = ruleMetaData;
        this.identifierContext = identifierContext;
        schemaIndex = new IdentifierIndex<>(identifierContext, IdentifierScope.SCHEMA);
        Map<String, ShardingSphereSchema> schemaMap = createSchemaMap(schemas);
        schemaMap.values().forEach(this::refreshSchemaIdentifierContext);
        schemaIndex.rebuild(schemaMap);
    }
    
    /**
     * 取 {@code schemaIndex.getAll} 的返回值作为本次调用结果。
     * Get all schemas.
     *
     * @return all schemas
     */
    public Collection<ShardingSphereSchema> getAllSchemas() {
        return schemaIndex.getAll();
    }
    
    /**
     * 取 {@code schemaIndex.find} 的返回值作为本次调用结果。
     * Find schema.
     *
     * @param schemaName Schema 名称 (schema name)
     * @return schema
     */
    private Optional<ShardingSphereSchema> findSchema(final IdentifierValue schemaName) {
        return schemaIndex.find(schemaName);
    }
    
    /**
     * 检查是否包含Schema。
     * Judge contains schema from database or not.
     *
     * @param schemaName Schema 名称 (schema name)
     * @return contains schema from database or not
     */
    public boolean containsSchema(final String schemaName) {
        return containsSchema(new IdentifierValue(schemaName, QuoteCharacter.NONE));
    }
    
    /**
     * 最终按 {@code findSchema(schemaName).isPresent()} 判断。
     * Judge contains schema from database or not.
     *
     * @param schemaName Schema 名称 (schema name)
     * @return contains schema from database or not
     */
    public boolean containsSchema(final IdentifierValue schemaName) {
        return findSchema(schemaName).isPresent();
    }
    
    /**
     * 取得Schema。
     * Get schema.
     *
     * @param schemaName Schema 名称 (schema name)
     * @return schema
     */
    public ShardingSphereSchema getSchema(final String schemaName) {
        return getSchema(new IdentifierValue(schemaName, QuoteCharacter.NONE));
    }
    
    /**
     * 取得Schema。
     * Get schema.
     *
     * @param schemaName Schema 名称 (schema name)
     * @return schema
     */
    public ShardingSphereSchema getSchema(final IdentifierValue schemaName) {
        return findSchema(schemaName).orElse(null);
    }
    
    /**
     * 对 {@code schemaIndex} 执行写入键值映射操作。
     * Add schema.
     *
     * @param schema Schema (schema)
     */
    public void addSchema(final ShardingSphereSchema schema) {
        refreshSchemaIdentifierContext(schema);
        schemaIndex.put(schema.getName(), schema);
    }
    
    /**
     * Schema为空时提前结束本次处理。
     * Drop schema.
     *
     * @param schemaName Schema 名称 (schema name)
     */
    public void dropSchema(final String schemaName) {
        ShardingSphereSchema schema = getSchema(schemaName);
        if (null == schema) {
            return;
        }
        schemaIndex.remove(schema.getName());
    }
    
    /**
     * 以 {@code !ruleMetaData.getRules().isEmpty() && !resourceMetaData.getStorageUnits().isEmpty()} 的结果判断当前条件。
     * Judge whether is completed.
     *
     * @return is completed or not
     */
    public boolean isComplete() {
        return !ruleMetaData.getRules().isEmpty() && !resourceMetaData.getStorageUnits().isEmpty();
    }
    
    /**
     * 最终按 {@code !resourceMetaData.getStorageUnits().isEmpty()} 判断。
     * Judge whether contains data source.
     *
     * @return contains data source or not
     */
    public boolean containsDataSource() {
        return !resourceMetaData.getStorageUnits().isEmpty();
    }
    
    /**
     * 满足 {@code newRuleMetaData == ruleMetaData}时返回 {@code false}。
     * Add data node and publish new rule meta data snapshot.
     *
     * @param dataSourceName 数据源名称 (data source name)
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @return whether rule meta data changed
     */
    public synchronized boolean putDataNode(final String dataSourceName, final String schemaName, final String tableName) {
        RuleMetaData newRuleMetaData = ruleMetaData.copyAndPutDataNode(dataSourceName, schemaName, tableName);
        if (newRuleMetaData == ruleMetaData) {
            return false;
        }
        ruleMetaData = newRuleMetaData;
        return true;
    }
    
    /**
     * 满足 {@code newRuleMetaData == ruleMetaData}时返回 {@code false}。
     * Remove data node and publish new rule meta data snapshot.
     *
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @return whether rule meta data changed
     */
    public synchronized boolean removeDataNode(final String schemaName, final String tableName) {
        RuleMetaData newRuleMetaData = ruleMetaData.copyAndRemoveDataNode(schemaName, tableName);
        if (newRuleMetaData == ruleMetaData) {
            return false;
        }
        ruleMetaData = newRuleMetaData;
        return true;
    }
    
    /**
     * 处理 {@code reloadRules} 时使用 {@link RuleMetaData}。
     * Reload rules.
     */
    public synchronized void reloadRules() {
        Collection<ShardingSphereRule> toBeReloadedRules = ruleMetaData.getRules().stream()
                .filter(each -> each.getAttributes().findAttribute(MutableDataNodeRuleAttribute.class).isPresent()).collect(Collectors.toList());
        RuleConfiguration ruleConfig = toBeReloadedRules.stream().map(ShardingSphereRule::getConfiguration).findFirst().orElse(null);
        Collection<ShardingSphereRule> rules = new LinkedList<>(ruleMetaData.getRules());
        toBeReloadedRules.stream().findFirst().ifPresent(optional -> {
            rules.removeAll(toBeReloadedRules);
            Map<String, DataSource> dataSources = resourceMetaData.getStorageUnits().entrySet().stream()
                    .collect(Collectors.toMap(Entry::getKey, entry -> entry.getValue().getDataSource(), (oldValue, currentValue) -> oldValue, LinkedHashMap::new));
            rules.add(optional.getAttributes().getAttribute(MutableDataNodeRuleAttribute.class).reloadRule(ruleConfig, name, dataSources, rules));
        });
        ruleMetaData = new RuleMetaData(rules);
    }
    
    /**
     * 校验失败的分支使用 {@code MissingRequiredStorageUnitsException} 说明失败原因。
     * Check storage units existed.
     *
     * @param storageUnitNames 存储单元名称集合 (storage unit names)
     */
    public void checkStorageUnitsExisted(final Collection<String> storageUnitNames) {
        Collection<String> notExistedDataSources = resourceMetaData.getNotExistedDataSources(storageUnitNames);
        Collection<String> logicDataSources = ruleMetaData.getAttributes(DataSourceMapperRuleAttribute.class).stream()
                .flatMap(each -> each.getDataSourceMapper().keySet().stream()).collect(Collectors.toSet());
        notExistedDataSources.removeIf(logicDataSources::contains);
        ShardingSpherePreconditions.checkMustEmpty(notExistedDataSources, () -> new MissingRequiredStorageUnitsException(name, notExistedDataSources));
    }
    
    /**
     * 刷新标识符上下文。
     * Refresh identifier context.
     *
     * @param props 配置属性 (configuration properties)
     */
    public synchronized void refreshIdentifierContext(final ConfigurationProperties props) {
        DatabaseIdentifierContextFactory.refresh(identifierContext, protocolType, resourceMetaData, props);
        Map<String, ShardingSphereSchema> schemaMap = new LinkedHashMap<>(schemaIndex.size(), 1F);
        schemaIndex.getAll().forEach(each -> {
            refreshSchemaIdentifierContext(each);
            schemaMap.put(each.getName(), each);
        });
        schemaIndex.rebuild(schemaMap);
    }
    
    /**
     * 满足 {@code !decorator.isPresent()}时返回 {@code ruleConfig}。
     * Decorate rule configuration.
     *
     * @param ruleConfig 规则配置 (rule configuration)
     * @return decorated rule configuration
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RuleConfiguration decorateRuleConfiguration(final RuleConfiguration ruleConfig) {
        Optional<RuleConfigurationDecorator> decorator = TypedSPILoader.findService(RuleConfigurationDecorator.class, ruleConfig.getClass());
        if (!decorator.isPresent()) {
            return ruleConfig;
        }
        Map<String, DataSource> dataSources = resourceMetaData.getStorageUnits().entrySet().stream()
                .collect(Collectors.toMap(Entry::getKey, entry -> entry.getValue().getDataSource(), (oldValue, currentValue) -> oldValue, LinkedHashMap::new));
        return decorator.get().decorate(name, dataSources, ruleMetaData.getRules(), ruleConfig);
    }
    
    /**
     * 将调用交给 {@code schema.refreshIdentifierContext}.
     *
     * @param schema Schema
     */
    private void refreshSchemaIdentifierContext(final ShardingSphereSchema schema) {
        schema.refreshIdentifierContext(identifierContext);
    }
    
    /**
     * 创建Schema映射.
     *
     * @param schemas Schema集合
     * @return 按键组织的结果映射
     */
    private Map<String, ShardingSphereSchema> createSchemaMap(final Collection<ShardingSphereSchema> schemas) {
        return schemas.stream().collect(Collectors.toMap(ShardingSphereSchema::getName, each -> each, (oldValue, currentValue) -> currentValue,
                () -> new LinkedHashMap<>(schemas.size(), 1F)));
    }
    
    /**
     * 取得默认Schema 名称。
     * Get default schema name.
     *
     * @return default schema name
     */
    public String getDefaultSchemaName() {
        String defaultSchemaIdentifier = getDefaultSchemaIdentifier();
        return findSchema(new IdentifierValue(defaultSchemaIdentifier)).map(ShardingSphereSchema::getName).orElse(defaultSchemaIdentifier);
    }
    
    /**
     * 取得默认Schema标识符.
     *
     * @return 默认Schema标识符
     */
    private String getDefaultSchemaIdentifier() {
        return new DatabaseTypeRegistry(protocolType).getDialectDatabaseMetaData().getSchemaOption().getDefaultSchema()
                .orElseGet(() -> identifierContext.normalizeProtocol(IdentifierScope.SCHEMA, new IdentifierValue(name)));
    }
    
    /**
     * 查找默认Schema。
     * Find default schema.
     *
     * @return default schema
     */
    public Optional<ShardingSphereSchema> findDefaultSchema() {
        return findSchema(new IdentifierValue(getDefaultSchemaIdentifier()));
    }
}

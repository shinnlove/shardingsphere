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

package org.apache.shardingsphere.infra.metadata;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.SneakyThrows;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.temporary.TemporaryConfigurationProperties;
import org.apache.shardingsphere.infra.database.DatabaseTypeEngine;
import org.apache.shardingsphere.infra.datasource.pool.destroyer.DataSourcePoolDestroyer;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabaseFactory;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContextFactory;
import org.apache.shardingsphere.infra.metadata.identifier.IdentifierIndex;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.datasource.StaticDataSourceRuleAttribute;
import org.apache.shardingsphere.infra.rule.scope.GlobalRule;
import org.apache.shardingsphere.infra.rule.scope.GlobalRule.GlobalRuleChangedType;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * {@code ShardingSphereMetaData}，保存{@code databaseIndex}、{@code globalResourceMetaData}、全局规则元数据。
 * ShardingSphere meta data.
 */
@Getter
public final class ShardingSphereMetaData implements AutoCloseable {
    
    @Getter(AccessLevel.NONE)
    private final IdentifierIndex<ShardingSphereDatabase> databaseIndex;
    
    private final ResourceMetaData globalResourceMetaData;
    
    private final RuleMetaData globalRuleMetaData;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    private final TemporaryConfigurationProperties temporaryProps;
    
    private final DatabaseType protocolType;
    
    /**
     * Construct metadata through the legacy compatibility path.
     *
     * <p>This constructor keeps existing callers and tests working until all metadata creation paths pass an explicit protocol-aware identifier context.</p>
     *
     * <p>TODO(haoran): Remove this constructor after all metadata initialization paths migrate to the protocol-aware constructor.</p>
     *
     * @param databases databases
     * @param globalResourceMetaData global resource meta data
     * @param globalRuleMetaData global rule meta data
     * @param props configuration properties
     * @deprecated Will be deleted, currently only testing references
     */
    @Deprecated
    public ShardingSphereMetaData(final Collection<ShardingSphereDatabase> databases, final ResourceMetaData globalResourceMetaData,
                                  final RuleMetaData globalRuleMetaData, final ConfigurationProperties props) {
        this(databases, globalResourceMetaData, globalRuleMetaData, props, resolveProtocolType(databases, props), DatabaseIdentifierContextFactory.createDefault());
    }
    
    public ShardingSphereMetaData(final Collection<ShardingSphereDatabase> databases, final ResourceMetaData globalResourceMetaData,
                                  final RuleMetaData globalRuleMetaData, final ConfigurationProperties props, final DatabaseType protocolType) {
        this(databases, globalResourceMetaData, globalRuleMetaData, props, protocolType, DatabaseIdentifierContextFactory.create(protocolType, props));
    }
    
    /**
     * 初始化 {@code temporaryProps}，由 {@code TemporaryConfigurationProperties} 承担该对象内的相应职责.
     *
     * @param databases 数据库集合
     * @param globalResourceMetaData 全局存储资源元数据
     * @param globalRuleMetaData 全局规则元数据
     * @param props 配置属性
     * @param protocolType 对外使用的数据库协议类型
     * @param identifierContext 标识符上下文
     */
    private ShardingSphereMetaData(final Collection<ShardingSphereDatabase> databases, final ResourceMetaData globalResourceMetaData,
                                   final RuleMetaData globalRuleMetaData, final ConfigurationProperties props, final DatabaseType protocolType,
                                   final DatabaseIdentifierContext identifierContext) {
        this.globalResourceMetaData = globalResourceMetaData;
        this.globalRuleMetaData = globalRuleMetaData;
        this.props = props;
        temporaryProps = new TemporaryConfigurationProperties(props.getProps());
        this.protocolType = protocolType;
        databaseIndex = new IdentifierIndex<>(identifierContext, IdentifierScope.DATABASE);
        databaseIndex.rebuild(new LinkedHashMap<>(databases.stream().collect(Collectors.toMap(ShardingSphereDatabase::getName, each -> each))));
    }
    
    /**
     * 取 {@code databaseIndex.getAll} 的返回值作为本次调用结果。
     * Get all databases.
     *
     * @return all databases
     */
    public Collection<ShardingSphereDatabase> getAllDatabases() {
        return databaseIndex.getAll();
    }
    
    /**
     * 取 {@code databaseIndex.find} 的返回值作为本次调用结果。
     * Find database.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return found database
     */
    private Optional<ShardingSphereDatabase> findDatabase(final IdentifierValue databaseName) {
        return databaseIndex.find(databaseName);
    }
    
    /**
     * 取 {@code databaseIndex.contains} 的返回值作为本次调用结果。
     * Judge contains database from meta data or not.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return contains database from meta data or not
     */
    public boolean containsDatabase(final String databaseName) {
        return databaseIndex.contains(databaseName);
    }
    
    /**
     * 最终按 {@code findDatabase(databaseName).isPresent()} 判断。
     * Judge contains database from meta data or not.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return contains database from meta data or not
     */
    public boolean containsDatabase(final IdentifierValue databaseName) {
        return findDatabase(databaseName).isPresent();
    }
    
    /**
     * 取 {@code databaseIndex.get} 的返回值作为本次调用结果。
     * Get database.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return meta data database
     */
    public ShardingSphereDatabase getDatabase(final String databaseName) {
        return databaseIndex.get(databaseName);
    }
    
    /**
     * 取得数据库。
     * Get database.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return meta data database
     */
    public ShardingSphereDatabase getDatabase(final IdentifierValue databaseName) {
        return findDatabase(databaseName).orElse(null);
    }
    
    /**
     * 对 {@code databaseIndex} 执行写入键值映射操作。
     * Add database.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param protocolType 对外使用的数据库协议类型 (protocol database type)
     * @param props 配置属性 (configuration properties)
     */
    public void addDatabase(final String databaseName, final DatabaseType protocolType, final ConfigurationProperties props) {
        ShardingSphereDatabase database = ShardingSphereDatabaseFactory.create(databaseName, protocolType, props);
        databaseIndex.put(database.getName(), database);
        globalRuleMetaData.getRules().forEach(each -> ((GlobalRule) each).refresh(getAllDatabases(), GlobalRuleChangedType.DATABASE_CHANGED));
    }
    
    /**
     * 将调用交给 {@code databaseIndex.put}。
     * Put database.
     *
     * @param database 数据库 (database)
     */
    public void putDatabase(final ShardingSphereDatabase database) {
        databaseIndex.put(database.getName(), database);
    }
    
    /**
     * 数据库为空时提前结束本次处理。
     * Drop database.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     */
    public void dropDatabase(final String databaseName) {
        ShardingSphereDatabase database = getDatabase(databaseName);
        if (null == database) {
            return;
        }
        databaseIndex.remove(database.getName());
        cleanResources(database);
    }
    
    /**
     * 处理 {@code cleanResources} 时使用 {@link DataSourcePoolDestroyer}.
     *
     * @param database 数据库
     */
    @SneakyThrows(Exception.class)
    private void cleanResources(final ShardingSphereDatabase database) {
        globalRuleMetaData.getRules().forEach(each -> ((GlobalRule) each).refresh(getAllDatabases(), GlobalRuleChangedType.DATABASE_CHANGED));
        for (ShardingSphereRule each : database.getRuleMetaData().getRules()) {
            if (each instanceof AutoCloseable) {
                ((AutoCloseable) each).close();
            }
        }
        database.getRuleMetaData().getAttributes(StaticDataSourceRuleAttribute.class).forEach(StaticDataSourceRuleAttribute::cleanStorageNodeDataSources);
        Optional.ofNullable(database.getResourceMetaData())
                .ifPresent(optional -> optional.getStorageUnits().values().forEach(each -> new DataSourcePoolDestroyer(each.getDataSource()).asyncDestroy()));
    }
    
    /**
     * 关闭本对象所管理的底层资源.
     */
    @SneakyThrows(Exception.class)
    @Override
    public void close() {
        for (ShardingSphereRule each : getAllRules()) {
            if (each instanceof AutoCloseable) {
                ((AutoCloseable) each).close();
            }
        }
    }
    
    /**
     * 上层入口见 {@link #close}.
     *
     * @return 结果
     */
    private Collection<ShardingSphereRule> getAllRules() {
        Collection<ShardingSphereRule> result = new LinkedList<>(globalRuleMetaData.getRules());
        getAllDatabases().stream().map(each -> each.getRuleMetaData().getRules()).forEach(result::addAll);
        return result;
    }
    
    /**
     * 取得配置属性.
     *
     * @param props 配置属性
     * @return 框架配置属性
     */
    private static ConfigurationProperties getProps(final ConfigurationProperties props) {
        return null == props ? new ConfigurationProperties(new Properties()) : props;
    }
    
    private static DatabaseType resolveProtocolType(final Collection<ShardingSphereDatabase> databases, final ConfigurationProperties props) {
        return databases.isEmpty() ? DatabaseTypeEngine.getProtocolType(Collections.emptyMap(), getProps(props)) : databases.iterator().next().getProtocolType();
    }
}

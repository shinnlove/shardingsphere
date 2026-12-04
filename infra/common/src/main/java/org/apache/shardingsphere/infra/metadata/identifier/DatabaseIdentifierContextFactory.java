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

package org.apache.shardingsphere.infra.metadata.identifier;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicy;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyFactory;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicySet;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.MetadataIdentifierCaseSensitivity;
import org.apache.shardingsphere.infra.config.props.temporary.TemporaryConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.temporary.TemporaryConfigurationPropertyKey;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/**
 * 从 {@link #createDefault} 可进入该类型的处理逻辑。
 * Database identifier context factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DatabaseIdentifierContextFactory {
    
    /**
     * 创建 {@link DatabaseIdentifierContext} 作为返回值。
     * Create default identifier context.
     *
     * @return default identifier context
     */
    public static DatabaseIdentifierContext createDefault() {
        return new DatabaseIdentifierContext(IdentifierCasePolicyFactory.newInsensitivePolicySet());
    }
    
    /**
     * 本方法包含 {@link ConfigurationProperties}、{@link DatabaseIdentifierContext} 的构造逻辑。
     * Create identifier context for a single database type and data source.
     *
     * @param databaseType 数据库方言类型 (database type)
     * @param dataSource 数据源 (data source)
     * @return identifier context
     */
    public static DatabaseIdentifierContext create(final DatabaseType databaseType, final DataSource dataSource) {
        IdentifierCasePolicySet protocolPolicySet = IdentifierCasePolicyResolver.resolveProtocol(databaseType);
        IdentifierCasePolicySet storagePolicySet = IdentifierCasePolicyResolver.resolveStorage(databaseType, dataSource);
        IdentifierCasePolicySet metaDataPolicySet = createMetaDataPolicySet(
                protocolPolicySet, storagePolicySet, new ConfigurationProperties(new Properties()), protocolPolicySet.getPolicy(IdentifierScope.SCHEMA));
        return new DatabaseIdentifierContext(protocolPolicySet, storagePolicySet, metaDataPolicySet, false);
    }
    
    /**
     * 在处理过程中构造 {@link DatabaseIdentifierContext}。
     * Create identifier context with protocol-aware identifier policies.
     *
     * @param protocolType 对外使用的数据库协议类型 (protocol type)
     * @param props 配置属性 (configuration properties)
     * @return identifier context
     */
    public static DatabaseIdentifierContext create(final DatabaseType protocolType, final ConfigurationProperties props) {
        ResolvedIdentifierContext resolvedContext = resolve(protocolType, null, props);
        return new DatabaseIdentifierContext(resolvedContext.protocolPolicySet, resolvedContext.storagePolicySet,
                resolvedContext.metaDataPolicySet, resolvedContext.heterogeneousTableLookupEnabled);
    }
    
    /**
     * 在处理过程中构造 {@link DatabaseIdentifierContext}。
     * Create identifier context with protocol-aware identifier policies.
     *
     * @param protocolType 对外使用的数据库协议类型 (protocol type)
     * @param resourceMetaData 存储资源元数据 (resource meta data)
     * @param props 配置属性 (configuration properties)
     * @return identifier context
     */
    public static DatabaseIdentifierContext create(final DatabaseType protocolType, final ResourceMetaData resourceMetaData, final ConfigurationProperties props) {
        ResolvedIdentifierContext resolvedContext = resolve(protocolType, resourceMetaData, props);
        return new DatabaseIdentifierContext(resolvedContext.protocolPolicySet, resolvedContext.storagePolicySet,
                resolvedContext.metaDataPolicySet, resolvedContext.heterogeneousTableLookupEnabled);
    }
    
    /**
     * Refresh identifier context with protocol-aware identifier policies.
     *
     * @param identifierContext identifier context
     * @param protocolType protocol type
     * @param resourceMetaData resource meta data
     * @param props configuration properties
     */
    public static void refresh(final DatabaseIdentifierContext identifierContext, final DatabaseType protocolType, final ResourceMetaData resourceMetaData, final ConfigurationProperties props) {
        ResolvedIdentifierContext resolvedContext = resolve(protocolType, resourceMetaData, props);
        identifierContext.refresh(resolvedContext.protocolPolicySet, resolvedContext.storagePolicySet,
                resolvedContext.metaDataPolicySet, resolvedContext.heterogeneousTableLookupEnabled);
    }
    
    /**
     * 上层入口见 {@link #refresh}.
     *
     * @param protocolType 对外使用的数据库协议类型
     * @param resourceMetaData 存储资源元数据
     * @param props 配置属性
     * @return {@code ResolvedIdentifierContext} 类型的结果
     */
    private static ResolvedIdentifierContext resolve(final DatabaseType protocolType, final ResourceMetaData resourceMetaData, final ConfigurationProperties props) {
        Collection<StorageUnit> storageUnits = getStorageUnits(resourceMetaData);
        StorageUnit storageUnit = storageUnits.stream().findFirst().orElse(null);
        IdentifierCasePolicySet protocolPolicySet = IdentifierCasePolicyResolver.resolveProtocol(protocolType);
        IdentifierCasePolicySet storagePolicySet = null == storageUnit
                ? protocolPolicySet
                : IdentifierCasePolicyResolver.resolveStorage(storageUnit.getStorageType(), storageUnit.getDataSource());
        IdentifierCasePolicy schemaPolicy = (null != storageUnit && isSchemaAvailable(protocolType) && isSchemaAvailable(storageUnit.getStorageType())
                ? storagePolicySet
                : protocolPolicySet).getPolicy(IdentifierScope.SCHEMA);
        return new ResolvedIdentifierContext(protocolPolicySet, storagePolicySet,
                createMetaDataPolicySet(protocolPolicySet, storagePolicySet, props, schemaPolicy), isHeterogeneous(protocolType, storageUnits));
    }
    
    /**
     * 处理 {@code createMetaDataPolicySet} 时使用 {@link TemporaryConfigurationProperties}.
     *
     * @param protocolPolicySet protocol policy set
     * @param storagePolicySet storage policy set
     * @param props 配置属性
     * @param schemaPolicy schema policy
     * @return {@code IdentifierCasePolicySet} 类型的结果
     */
    private static IdentifierCasePolicySet createMetaDataPolicySet(final IdentifierCasePolicySet protocolPolicySet, final IdentifierCasePolicySet storagePolicySet,
                                                                   final ConfigurationProperties props, final IdentifierCasePolicy schemaPolicy) {
        MetadataIdentifierCaseSensitivity configuredCaseSensitivity = new TemporaryConfigurationProperties(props.getProps())
                .getValue(TemporaryConfigurationPropertyKey.METADATA_IDENTIFIER_CASE_SENSITIVITY);
        if (MetadataIdentifierCaseSensitivity.INSENSITIVE != configuredCaseSensitivity) {
            return createScopeAwarePolicySet(protocolPolicySet, storagePolicySet, schemaPolicy);
        }
        IdentifierCasePolicySet insensitivePolicySet = IdentifierCasePolicyFactory.newInsensitivePolicySet();
        return createScopeAwarePolicySet(insensitivePolicySet, insensitivePolicySet, insensitivePolicySet.getPolicy(IdentifierScope.SCHEMA));
    }
    
    /**
     * 取得存储单元集合.
     *
     * @param resourceMetaData 存储资源元数据
     * @return 存储单元集合
     */
    private static Collection<StorageUnit> getStorageUnits(final ResourceMetaData resourceMetaData) {
        if (null == resourceMetaData || null == resourceMetaData.getStorageUnits() || resourceMetaData.getStorageUnits().isEmpty()) {
            return Collections.emptyList();
        }
        return resourceMetaData.getStorageUnits().values();
    }
    
    /**
     * 处理 {@code createScopeAwarePolicySet} 时使用 {@link IdentifierCasePolicySet}.
     *
     * @param protocolPolicySet protocol policy set
     * @param storagePolicySet storage policy set
     * @param schemaPolicy schema policy
     * @return {@code IdentifierCasePolicySet} 类型的结果
     */
    private static IdentifierCasePolicySet createScopeAwarePolicySet(final IdentifierCasePolicySet protocolPolicySet, final IdentifierCasePolicySet storagePolicySet,
                                                                     final IdentifierCasePolicy schemaPolicy) {
        Map<IdentifierScope, IdentifierCasePolicy> scopedPolicies = new EnumMap<>(IdentifierScope.class);
        for (IdentifierScope each : IdentifierScope.values()) {
            scopedPolicies.put(each, storagePolicySet.getPolicy(each));
        }
        IdentifierCasePolicy databasePolicy = IdentifierCasePolicyFactory.newInsensitivePolicySet().getPolicy(IdentifierScope.DATABASE);
        scopedPolicies.put(IdentifierScope.DATABASE, databasePolicy);
        scopedPolicies.put(IdentifierScope.SCHEMA, schemaPolicy);
        scopedPolicies.put(IdentifierScope.LOGICAL_TABLE, protocolPolicySet.getPolicy(IdentifierScope.LOGICAL_TABLE));
        return new IdentifierCasePolicySet(storagePolicySet.getPolicy(IdentifierScope.TABLE), scopedPolicies);
    }
    
    private static boolean isSchemaAvailable(final DatabaseType databaseType) {
        return DatabaseTypedSPILoader.findService(DialectDatabaseMetaData.class, databaseType)
                .map(each -> each.getSchemaOption().isSchemaAvailable()).orElse(false);
    }
    
    private static boolean isHeterogeneous(final DatabaseType protocolType, final Collection<StorageUnit> storageUnits) {
        return null != protocolType && null != protocolType.getType() && storageUnits.stream()
                .map(StorageUnit::getStorageType).anyMatch(each -> null != each && null != each.getType() && !isSameProtocolType(protocolType, each));
    }
    
    private static boolean isSameProtocolType(final DatabaseType protocolType, final DatabaseType storageType) {
        return protocolType.getType().equalsIgnoreCase(storageType.getType());
    }
    
    /**
     * {@code ResolvedIdentifierContext}，保存{@code protocolPolicySet}、{@code storagePolicySet}、{@code metaDataPolicySet}.
     */
    @RequiredArgsConstructor
    private static final class ResolvedIdentifierContext {
        
        private final IdentifierCasePolicySet protocolPolicySet;
        
        private final IdentifierCasePolicySet storagePolicySet;
        
        private final IdentifierCasePolicySet metaDataPolicySet;
        
        private final boolean heterogeneousTableLookupEnabled;
    }
}

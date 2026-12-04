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

package org.apache.shardingsphere.infra.datasource.pool.hikari.metadata;

import org.apache.shardingsphere.infra.datasource.pool.metadata.DataSourcePoolMetaData;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * 通过 {@link DataSourcePoolMetaData} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "com.zaxxer.hikari.HikariDataSource"}。
 * Hikari data source pool meta data.
 */
public final class HikariDataSourcePoolMetaData implements DataSourcePoolMetaData {
    
    private static final Map<String, Object> DEFAULT_PROPS = new HashMap<>(6, 1F);
    
    private static final Map<String, Object> SKIPPED_PROPS = new HashMap<>(3, 1F);
    
    private static final Map<String, String> PROP_SYNONYMS = new HashMap<>(6, 1F);
    
    private static final Collection<String> TRANSIENT_FIELD_NAMES = new LinkedList<>();
    
    static {
        buildDefaultProperties();
        buildInvalidProperties();
        buildPropertySynonyms();
        buildTransientFieldNames();
    }
    
    /**
     * 对 {@code DEFAULT_PROPS} 执行写入键值映射操作.
     */
    private static void buildDefaultProperties() {
        DEFAULT_PROPS.put("connectionTimeout", 30L * 1000L);
        DEFAULT_PROPS.put("idleTimeout", 60L * 1000L);
        DEFAULT_PROPS.put("maxLifetime", 30L * 70L * 1000L);
        DEFAULT_PROPS.put("maximumPoolSize", 50);
        DEFAULT_PROPS.put("minimumIdle", 1);
        DEFAULT_PROPS.put("readOnly", false);
        DEFAULT_PROPS.put("keepaliveTime", 0);
    }
    
    /**
     * 对 {@code SKIPPED_PROPS} 执行写入键值映射操作.
     */
    private static void buildInvalidProperties() {
        SKIPPED_PROPS.put("minimumIdle", -1);
        SKIPPED_PROPS.put("maximumPoolSize", -1);
        SKIPPED_PROPS.put("dataSourceClassName", "com.zaxxer.hikari.HikariDataSource");
    }
    
    /**
     * 对 {@code PROP_SYNONYMS} 执行写入键值映射操作.
     */
    private static void buildPropertySynonyms() {
        PROP_SYNONYMS.put("url", "jdbcUrl");
        PROP_SYNONYMS.put("connectionTimeoutMilliseconds", "connectionTimeout");
        PROP_SYNONYMS.put("idleTimeoutMilliseconds", "idleTimeout");
        PROP_SYNONYMS.put("maxLifetimeMilliseconds", "maxLifetime");
        PROP_SYNONYMS.put("maxPoolSize", "maximumPoolSize");
        PROP_SYNONYMS.put("minPoolSize", "minimumIdle");
    }
    
    /**
     * 对 {@code TRANSIENT_FIELD_NAMES} 执行追加条目操作.
     */
    private static void buildTransientFieldNames() {
        TRANSIENT_FIELD_NAMES.add("running");
        TRANSIENT_FIELD_NAMES.add("poolName");
        TRANSIENT_FIELD_NAMES.add("closed");
    }
    
    /**
     * 返回当前保存的 {@code DEFAULT_PROPS}.
     *
     * @see DataSourcePoolMetaData#getDefaultProperties
     */
    @Override
    public Map<String, Object> getDefaultProperties() {
        return DEFAULT_PROPS;
    }
    
    /**
     * 返回当前保存的 {@code SKIPPED_PROPS}.
     *
     * @see DataSourcePoolMetaData#getSkippedProperties
     */
    @Override
    public Map<String, Object> getSkippedProperties() {
        return SKIPPED_PROPS;
    }
    
    /**
     * 返回当前保存的 {@code PROP_SYNONYMS}.
     *
     * @see DataSourcePoolMetaData#getPropertySynonyms
     */
    @Override
    public Map<String, String> getPropertySynonyms() {
        return PROP_SYNONYMS;
    }
    
    /**
     * 返回当前保存的 {@code TRANSIENT_FIELD_NAMES}.
     *
     * @see DataSourcePoolMetaData#getTransientFieldNames
     */
    @Override
    public Collection<String> getTransientFieldNames() {
        return TRANSIENT_FIELD_NAMES;
    }
    
    /**
     * 创建 {@link HikariDataSourcePoolFieldMetaData} 作为返回值.
     *
     * @see DataSourcePoolMetaData#getFieldMetaData
     */
    @Override
    public HikariDataSourcePoolFieldMetaData getFieldMetaData() {
        return new HikariDataSourcePoolFieldMetaData();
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
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code true}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#isDefault
     */
    @Override
    public boolean isDefault() {
        return true;
    }
}

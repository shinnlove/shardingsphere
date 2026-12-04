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

package org.apache.shardingsphere.mcp.support.database.capability;

import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.MCPJdbcDatabaseProfileLoader;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseConfiguration;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseProfile;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureCapabilityFacade;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * MCP 服务中的{@code MCPDatabaseCapabilityProvider}，保存{@code databaseProfiles}、{@code databaseCapabilities}。
 * MCP database capability provider.
 */
public final class MCPDatabaseCapabilityProvider implements MCPFeatureCapabilityFacade {
    
    private final Map<String, RuntimeDatabaseProfile> databaseProfiles;
    
    private final Map<String, MCPDatabaseCapability> databaseCapabilities;
    
    /**
     * 初始化 {@code databaseProfiles}，由 {@code MCPJdbcDatabaseProfileLoader} 承担该对象内的相应职责.
     *
     * @param runtimeDatabases runtime databases
     */
    public MCPDatabaseCapabilityProvider(final Map<String, RuntimeDatabaseConfiguration> runtimeDatabases) {
        databaseProfiles = new MCPJdbcDatabaseProfileLoader().load(runtimeDatabases);
        databaseCapabilities = createDatabaseCapabilities(databaseProfiles);
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @see MCPFeatureCapabilityFacade#provide
     */
    @Override
    public Optional<MCPDatabaseCapability> provide(final String databaseName) {
        return Optional.ofNullable(databaseCapabilities.get(databaseName));
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @see MCPFeatureCapabilityFacade#findDatabaseProfile
     */
    @Override
    public Optional<RuntimeDatabaseProfile> findDatabaseProfile(final String databaseName) {
        return Optional.ofNullable(databaseProfiles.get(databaseName));
    }
    
    /**
     * 此方法实现 {@link MCPFeatureCapabilityFacade#getDatabaseProfiles} 定义的契约.
     */
    @Override
    public List<RuntimeDatabaseProfile> getDatabaseProfiles() {
        return new LinkedList<>(databaseProfiles.values());
    }
    
    /**
     * 处理 {@code createDatabaseCapabilities} 时使用 {@link MCPDatabaseCapability}.
     *
     * @param databaseProfiles database profiles
     * @return 结果
     */
    private Map<String, MCPDatabaseCapability> createDatabaseCapabilities(final Map<String, RuntimeDatabaseProfile> databaseProfiles) {
        Map<String, MCPDatabaseCapability> result = new LinkedHashMap<>(databaseProfiles.size(), 1F);
        for (RuntimeDatabaseProfile each : databaseProfiles.values()) {
            TypedSPILoader.findService(MCPDatabaseCapabilityOption.class, each.getDatabaseType())
                    .ifPresent(option -> result.put(each.getDatabase(), new MCPDatabaseCapability(each, option)));
        }
        return result;
    }
}

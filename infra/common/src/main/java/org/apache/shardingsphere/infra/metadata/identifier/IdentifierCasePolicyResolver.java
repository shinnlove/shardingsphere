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
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyFactory;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProvider;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProviderContext;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicySet;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;

import javax.sql.DataSource;

/**
 * 从 {@link #resolveProtocol} 可进入该类型的处理逻辑。
 * Resolver of identifier case policy.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IdentifierCasePolicyResolver {
    
    /**
     * 取 {@code resolve} 的返回值作为本次调用结果。
     * Resolve protocol identifier case policy.
     *
     * @param protocolType 对外使用的数据库协议类型 (protocol type)
     * @return identifier case policy set
     */
    public static IdentifierCasePolicySet resolveProtocol(final DatabaseType protocolType) {
        return resolve(protocolType, null);
    }
    
    /**
     * 取 {@code resolve} 的返回值作为本次调用结果。
     * Resolve storage identifier case policy.
     *
     * @param storageType 存储类型 (storage type)
     * @param dataSource 数据源 (storage data source)
     * @return identifier case policy set
     */
    public static IdentifierCasePolicySet resolveStorage(final DatabaseType storageType, final DataSource dataSource) {
        return resolve(storageType, dataSource);
    }
    
    /**
     * 可在本方法内定位到 {@link IdentifierCasePolicyProviderContext} 的构造表达式.
     *
     * @param databaseType 数据库方言类型
     * @param dataSource 数据源
     * @return {@code IdentifierCasePolicySet} 类型的结果
     */
    private static IdentifierCasePolicySet resolve(final DatabaseType databaseType, final DataSource dataSource) {
        IdentifierCasePolicyProviderContext context = new IdentifierCasePolicyProviderContext(databaseType, dataSource);
        return DatabaseTypedSPILoader.findService(IdentifierCasePolicyProvider.class, databaseType)
                .map(each -> each.provide(context))
                .orElseGet(IdentifierCasePolicyFactory::newInsensitivePolicySet);
    }
}

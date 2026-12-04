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

package org.apache.shardingsphere.database.connector.h2.metadata.identifier;

import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicy;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyFactory;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProvider;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProviderContext;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicySet;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;

/**
 * 通过 {@link IdentifierCasePolicyProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "H2"}。
 * H2 provider of identifier case policies.
 */
public final class H2IdentifierCasePolicyProvider implements IdentifierCasePolicyProvider {
    
    private static final IdentifierCasePolicySet UPPER_CASE_POLICY_SET = IdentifierCasePolicyFactory.newUpperCasePolicySet();
    
    private static final IdentifierCasePolicySet LOWER_CASE_POLICY_SET = IdentifierCasePolicyFactory.newLowerCasePolicySet();
    
    private static final IdentifierCasePolicySet SENSITIVE_POLICY_SET = IdentifierCasePolicyFactory.newSensitivePolicySet();
    
    private static final IdentifierCasePolicySet CASE_PRESERVING_INSENSITIVE_POLICY_SET = IdentifierCasePolicyFactory.newCasePreservingInsensitivePolicySet();
    
    private static final IdentifierCasePolicySet DEFAULT_POLICY_SET = IdentifierCasePolicyFactory.newInsensitivePolicySet();
    
    /**
     * 满足 {@code null == context.getDataSource()}时返回 {@code DEFAULT_POLICY_SET}.
     *
     * @see IdentifierCasePolicyProvider#provide
     */
    @Override
    public IdentifierCasePolicySet provide(final IdentifierCasePolicyProviderContext context) {
        if (null == context.getDataSource()) {
            return DEFAULT_POLICY_SET;
        }
        try (Connection connection = context.getDataSource().getConnection()) {
            return null == connection ? DEFAULT_POLICY_SET : createPolicySet(connection.getMetaData());
        } catch (final SQLException ignored) {
            return DEFAULT_POLICY_SET;
        }
    }
    
    /**
     * 处理 {@code createPolicySet} 时使用 {@link IdentifierCasePolicySet}.
     *
     * @param metaData 元数据
     * @return {@code IdentifierCasePolicySet} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private IdentifierCasePolicySet createPolicySet(final DatabaseMetaData metaData) throws SQLException {
        IdentifierCasePolicySet schemaPolicySet = getSchemaPolicySet(metaData);
        Map<IdentifierScope, IdentifierCasePolicy> scopedPolicies = new EnumMap<>(IdentifierScope.class);
        scopedPolicies.put(IdentifierScope.SCHEMA, schemaPolicySet.getPolicy(IdentifierScope.SCHEMA));
        return new IdentifierCasePolicySet(DEFAULT_POLICY_SET.getPolicy(IdentifierScope.TABLE), scopedPolicies);
    }
    
    /**
     * 满足 {@code metaData.storesUpperCaseIdentifiers()}时返回 {@code UPPER_CASE_POLICY_SET}.
     *
     * @param metaData 元数据
     * @return {@code IdentifierCasePolicySet} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private IdentifierCasePolicySet getSchemaPolicySet(final DatabaseMetaData metaData) throws SQLException {
        if (metaData.storesUpperCaseIdentifiers()) {
            return UPPER_CASE_POLICY_SET;
        }
        if (metaData.storesLowerCaseIdentifiers()) {
            return LOWER_CASE_POLICY_SET;
        }
        if (metaData.supportsMixedCaseIdentifiers()) {
            return SENSITIVE_POLICY_SET;
        }
        return metaData.storesMixedCaseIdentifiers() ? CASE_PRESERVING_INSENSITIVE_POLICY_SET : DEFAULT_POLICY_SET;
    }
    
    /**
     * 适用的数据库方言为 {@code "H2"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "H2";
    }
}

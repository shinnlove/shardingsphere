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

package org.apache.shardingsphere.database.connector.mysql.metadata.identifier;

import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicy;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyFactory;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProvider;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProviderContext;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicySet;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;

/**
 * 通过 {@link IdentifierCasePolicyProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * MySQL provider of identifier case policies.
 */
public final class MySQLIdentifierCasePolicyProvider implements IdentifierCasePolicyProvider {
    
    private static final String QUERY_LOWER_CASE_TABLE_NAMES = "SELECT @@lower_case_table_names";
    
    /**
     * 此方法实现 {@link IdentifierCasePolicyProvider#provide} 定义的契约.
     */
    @Override
    public IdentifierCasePolicySet provide(final IdentifierCasePolicyProviderContext context) {
        if (null == context.getDataSource()) {
            return createStorageObjectPolicySet(IdentifierCasePolicyFactory.newQuotedInsensitivePolicySet());
        }
        try (Connection connection = context.getDataSource().getConnection()) {
            if (null == connection) {
                return createStorageObjectPolicySet(IdentifierCasePolicyFactory.newInsensitivePolicySet());
            }
            try (
                    PreparedStatement preparedStatement = connection.prepareStatement(QUERY_LOWER_CASE_TABLE_NAMES);
                    ResultSet resultSet = preparedStatement.executeQuery()) {
                return createStorageObjectPolicySet(resultSet.next() ? createPolicySet(resultSet.getInt(1)) : IdentifierCasePolicyFactory.newInsensitivePolicySet());
            }
        } catch (final SQLException ignored) {
            return createStorageObjectPolicySet(IdentifierCasePolicyFactory.newInsensitivePolicySet());
        }
    }
    
    /**
     * 处理 {@code createStorageObjectPolicySet} 时使用 {@link IdentifierCasePolicySet}.
     *
     * @param policySet policy set
     * @return {@code IdentifierCasePolicySet} 类型的结果
     */
    private IdentifierCasePolicySet createStorageObjectPolicySet(final IdentifierCasePolicySet policySet) {
        Map<IdentifierScope, IdentifierCasePolicy> scopedPolicies = new EnumMap<>(IdentifierScope.class);
        for (IdentifierScope each : IdentifierScope.values()) {
            scopedPolicies.put(each, policySet.getPolicy(each));
        }
        IdentifierCasePolicy storageObjectPolicy = IdentifierCasePolicyFactory.newCasePreservingInsensitivePolicySet().getPolicy(IdentifierScope.COLUMN);
        scopedPolicies.put(IdentifierScope.COLUMN, storageObjectPolicy);
        scopedPolicies.put(IdentifierScope.INDEX, storageObjectPolicy);
        scopedPolicies.put(IdentifierScope.CONSTRAINT, storageObjectPolicy);
        return new IdentifierCasePolicySet(policySet.getPolicy(IdentifierScope.TABLE), scopedPolicies);
    }
    
    /**
     * 处理 {@code createPolicySet} 时使用 {@link IdentifierCasePolicySet}.
     *
     * @param lowerCaseTableNames lower case table names
     * @return {@code IdentifierCasePolicySet} 类型的结果
     */
    private IdentifierCasePolicySet createPolicySet(final int lowerCaseTableNames) {
        if (0 == lowerCaseTableNames) {
            return IdentifierCasePolicyFactory.newSensitivePolicySet();
        }
        if (1 == lowerCaseTableNames) {
            return IdentifierCasePolicyFactory.newLowerCaseInsensitivePolicySet();
        }
        if (2 == lowerCaseTableNames) {
            Map<IdentifierScope, IdentifierCasePolicy> scopedPolicies = new EnumMap<>(IdentifierScope.class);
            scopedPolicies.put(IdentifierScope.VIEW, IdentifierCasePolicyFactory.newLowerCaseInsensitivePolicySet().getPolicy(IdentifierScope.VIEW));
            return new IdentifierCasePolicySet(IdentifierCasePolicyFactory.newCasePreservingInsensitivePolicySet().getPolicy(IdentifierScope.TABLE), scopedPolicies);
        }
        return IdentifierCasePolicyFactory.newInsensitivePolicySet();
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}

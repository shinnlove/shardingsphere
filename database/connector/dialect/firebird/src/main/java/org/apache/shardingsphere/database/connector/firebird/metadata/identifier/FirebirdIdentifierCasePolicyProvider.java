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

package org.apache.shardingsphere.database.connector.firebird.metadata.identifier;

import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicy;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProvider;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicyProviderContext;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicySet;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.LookupMode;

import java.util.Locale;

/**
 * 通过 {@link IdentifierCasePolicyProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Firebird"}。
 * Firebird provider of identifier case rules.
 */
public final class FirebirdIdentifierCasePolicyProvider implements IdentifierCasePolicyProvider {
    
    /**
     * 本方法包含 {@link IdentifierCasePolicySet}、{@link IdentifierCasePolicy} 的构造逻辑.
     *
     * @see IdentifierCasePolicyProvider#provide
     */
    @Override
    public IdentifierCasePolicySet provide(final IdentifierCasePolicyProviderContext context) {
        return new IdentifierCasePolicySet(new IdentifierCasePolicy(LookupMode.EXACT, LookupMode.NORMALIZED,
                each -> each, FirebirdIdentifierCasePolicyProvider::toUpperCase, FirebirdIdentifierCasePolicyProvider::toUpperCase, each -> true));
    }
    
    /**
     * 取 {@code value.toUpperCase} 的返回值作为本次调用结果.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private static String toUpperCase(final String value) {
        return value.toUpperCase(Locale.ENGLISH);
    }
    
    /**
     * 适用的数据库方言为 {@code "Firebird"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Firebird";
    }
}

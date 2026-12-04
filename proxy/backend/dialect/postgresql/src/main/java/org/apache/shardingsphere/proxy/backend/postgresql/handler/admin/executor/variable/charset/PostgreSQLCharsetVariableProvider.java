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

package org.apache.shardingsphere.proxy.backend.postgresql.handler.admin.executor.variable.charset;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.exception.core.exception.data.InvalidParameterValueException;
import org.apache.shardingsphere.proxy.backend.handler.admin.executor.variable.charset.CharsetVariableProvider;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;

/**
 * 通过 {@link CharsetVariableProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "PostgreSQL"}。
 * Charset variable provider of PostgreSQL.
 */
public final class PostgreSQLCharsetVariableProvider implements CharsetVariableProvider {
    
    /**
     * 取 {@code Collections.singleton} 的返回值作为本次调用结果.
     *
     * @see CharsetVariableProvider#getCharsetVariables
     */
    @Override
    public Collection<String> getCharsetVariables() {
        return Collections.singleton("client_encoding");
    }
    
    /**
     * 满足 {@code !isDefault && !isUtf8}时抛出 {@code InvalidParameterValueException}.
     *
     * @see CharsetVariableProvider#parseCharset
     */
    @Override
    public Charset parseCharset(final String variableValue) {
        String formattedValue = formatValue(variableValue).toLowerCase(Locale.ROOT);
        boolean isDefault = "default".equals(formattedValue);
        boolean isUtf8 = "utf8".equals(formattedValue) || "utf-8".equals(formattedValue) || "utf_8".equals(formattedValue) || "unicode".equals(formattedValue);
        if (!isDefault && !isUtf8) {
            throw new InvalidParameterValueException("client_encoding", formattedValue);
        }
        return StandardCharsets.UTF_8;
    }
    
    private String formatValue(final String value) {
        return QuoteCharacter.SINGLE_QUOTE.isWrapped(value) || QuoteCharacter.QUOTE.isWrapped(value) ? value.substring(1, value.length() - 1).trim() : value.trim();
    }
    
    /**
     * 适用的数据库方言为 {@code "PostgreSQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "PostgreSQL";
    }
}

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

package org.apache.shardingsphere.proxy.backend.firebird.handler.admin.executor.variable.charset;

import org.apache.shardingsphere.database.exception.core.exception.data.InvalidParameterValueException;
import org.apache.shardingsphere.proxy.backend.handler.admin.executor.variable.charset.CharsetVariableProvider;

import java.nio.charset.Charset;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;

/**
 * 通过 {@link CharsetVariableProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Firebird"}。
 * Charset variable provider of Firebird.
 */
public final class FirebirdCharsetVariableProvider implements CharsetVariableProvider {
    
    /**
     * 取 {@code Collections.singleton} 的返回值作为本次调用结果.
     *
     * @see CharsetVariableProvider#getCharsetVariables
     */
    @Override
    public Collection<String> getCharsetVariables() {
        return Collections.singleton("names");
    }
    
    /**
     * 将变量内容解析为字符集。default 取 JVM 默认字符集，无法识别的值按参数错误处理.
     *
     * @see CharsetVariableProvider#parseCharset
     */
    @Override
    public Charset parseCharset(final String variableValue) {
        String formattedValue = variableValue.trim().toLowerCase(Locale.ROOT);
        try {
            return "default".equals(formattedValue) ? Charset.defaultCharset() : FirebirdCharacterSets.findCharacterSet(formattedValue);
        } catch (final IllegalArgumentException ex) {
            throw new InvalidParameterValueException("names", formattedValue);
        }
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

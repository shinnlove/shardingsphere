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

package org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.keygen;

import lombok.RequiredArgsConstructor;

/**
 * 数据库方言适配中的{@code DefaultGeneratedKeyOption}，保存列名。
 * Default generated key option.
 */
@RequiredArgsConstructor
public final class DefaultGeneratedKeyOption implements DialectGeneratedKeyOption {
    
    private final String columnName;
    
    /**
     * 返回列名.
     *
     * @see DialectGeneratedKeyOption#getColumnName
     */
    @Override
    public String getColumnName() {
        return columnName;
    }
    
    /**
     * 此实现对 {@code isGeneratedKeyTriggerValue} 的判断固定为 {@code false}.
     *
     * @see DialectGeneratedKeyOption#isGeneratedKeyTriggerValue
     */
    @Override
    public boolean isGeneratedKeyTriggerValue(final Object value) {
        return false;
    }
}

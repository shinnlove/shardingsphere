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

package org.apache.shardingsphere.sql.parser.statement.core.value.literal.impl;

import lombok.Getter;
import org.apache.shardingsphere.sql.parser.statement.core.value.literal.LiteralValue;

/**
 * SQL 解析中的{@code TemporalLiteralValue}，保存{@code temporalType}、值。
 * Temporal literal value.
 */
@Getter
public final class TemporalLiteralValue implements LiteralValue<Object> {
    
    private final String temporalType;
    
    private final String value;
    
    /**
     * 由 {@code value.substring(1, value.length() - 1)} 初始化 {@code value}.
     *
     * @param temporalType temporal type
     * @param value 值
     */
    public TemporalLiteralValue(final String temporalType, final String value) {
        this.temporalType = temporalType;
        this.value = value.substring(1, value.length() - 1);
    }
}

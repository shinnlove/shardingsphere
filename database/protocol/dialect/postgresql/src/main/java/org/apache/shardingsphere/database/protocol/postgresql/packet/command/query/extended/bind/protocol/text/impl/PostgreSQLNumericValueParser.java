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

package org.apache.shardingsphere.database.protocol.postgresql.packet.command.query.extended.bind.protocol.text.impl;

import org.apache.shardingsphere.database.protocol.postgresql.packet.command.query.extended.bind.protocol.text.PostgreSQLTextValueParser;

import java.math.BigDecimal;

/**
 * 扩展 {@link PostgreSQLTextValueParser}，提供 {@code PostgreSQLNumericValueParser} 的专用实现。
 * Numeric value parser of PostgreSQL.
 */
public final class PostgreSQLNumericValueParser implements PostgreSQLTextValueParser<Number> {
    
    /**
     * 此方法实现 {@link PostgreSQLTextValueParser#parse} 定义的契约.
     */
    @Override
    public Number parse(final String value) {
        try {
            return Integer.parseInt(value);
        } catch (final NumberFormatException ignored) {
        }
        try {
            return Long.parseLong(value);
        } catch (final NumberFormatException ignored) {
        }
        return new BigDecimal(value);
    }
}

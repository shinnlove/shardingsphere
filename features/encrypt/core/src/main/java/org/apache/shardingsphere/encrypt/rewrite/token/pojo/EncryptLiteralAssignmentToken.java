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

package org.apache.shardingsphere.encrypt.rewrite.token.pojo;

import com.google.common.base.Joiner;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 由 {@link org.apache.shardingsphere.encrypt.rewrite.token.generator.assignment.EncryptAssignmentTokenGenerator#generateLiteralSQLToken} 构造。调用方可通过 {@link EncryptAssignmentToken}
 * 的契约使用该实现。
 * Literal assignment token for encrypt.
 */
public final class EncryptLiteralAssignmentToken extends EncryptAssignmentToken {
    
    private final Collection<LiteralAssignment> assignments = new LinkedList<>();
    
    public EncryptLiteralAssignmentToken(final int startIndex, final int stopIndex, final QuoteCharacter quoteCharacter) {
        super(startIndex, stopIndex, quoteCharacter);
    }
    
    /**
     * 将调用交给 {@code assignments.add}。
     * Add assignment.
     *
     * @param columnName 列名 (column name)
     * @param value 值 (assignment value)
     */
    public void addAssignment(final String columnName, final Object value) {
        assignments.add(new LiteralAssignment(columnName, value, getQuoteCharacter()));
    }
    
    @Override
    public String toString() {
        return Joiner.on(", ").join(assignments);
    }
    
    /**
     * 列加密中的{@code LiteralAssignment}，保存列名、值、{@code quoteCharacter}.
     */
    @RequiredArgsConstructor
    private static final class LiteralAssignment {
        
        private final String columnName;
        
        private final Object value;
        
        private final QuoteCharacter quoteCharacter;
        
        @Override
        public String toString() {
            return quoteCharacter.wrap(columnName) + " = " + toString(value);
        }
        
        private String toString(final Object value) {
            if (null == value) {
                return "NULL";
            }
            return value instanceof String ? "'" + value + "'" : value.toString();
        }
    }
}

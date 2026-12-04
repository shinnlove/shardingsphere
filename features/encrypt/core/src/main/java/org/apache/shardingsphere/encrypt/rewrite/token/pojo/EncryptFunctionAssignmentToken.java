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

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 由 {@link org.apache.shardingsphere.encrypt.rewrite.token.generator.insert.EncryptInsertOnUpdateTokenGenerator#generateValuesSQLToken} 构造。调用方可通过 {@link EncryptAssignmentToken}
 * 的契约使用该实现。
 * Function assignment token for encrypt.
 */
public final class EncryptFunctionAssignmentToken extends EncryptAssignmentToken {
    
    private final StringBuilder builder = new StringBuilder();
    
    private final Collection<FunctionAssignment> assignments = new LinkedList<>();
    
    public EncryptFunctionAssignmentToken(final int startIndex, final int stopIndex, final QuoteCharacter quoteCharacter) {
        super(startIndex, stopIndex, quoteCharacter);
    }
    
    /**
     * 对 {@code assignments} 执行追加条目操作。
     * Add assignment.
     *
     * @param columnName 列名 (column name)
     * @param value 值 (assignment value)
     */
    public void addAssignment(final String columnName, final Object value) {
        FunctionAssignment functionAssignment = new FunctionAssignment(columnName, value, getQuoteCharacter());
        assignments.add(functionAssignment);
        builder.append(functionAssignment).append(", ");
    }
    
    /**
     * 取 {@code assignments.isEmpty} 的返回值作为本次调用结果。
     * Judge whether assignments is empty or not.
     *
     * @return whether assignments is empty or not
     */
    public boolean isAssignmentsEmpty() {
        return assignments.isEmpty();
    }
    
    @Override
    public String toString() {
        return builder.substring(0, builder.length() - 2);
    }
    
    /**
     * 列加密中的{@code FunctionAssignment}，保存列名、值、{@code quoteCharacter}.
     */
    @RequiredArgsConstructor
    private static final class FunctionAssignment {
        
        private final String columnName;
        
        private final Object value;
        
        private final QuoteCharacter quoteCharacter;
        
        @Override
        public String toString() {
            return quoteCharacter.wrap(columnName) + " = " + value;
        }
    }
}

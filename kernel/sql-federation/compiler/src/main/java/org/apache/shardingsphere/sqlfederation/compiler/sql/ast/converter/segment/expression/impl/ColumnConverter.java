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

package org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.expression.impl;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.calcite.sql.SqlIdentifier;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;

import java.util.ArrayList;
import java.util.List;

/**
 * 从 {@link #convert} 可进入联邦查询的处理逻辑。
 * Column converter.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ColumnConverter {
    
    /**
     * Convert column segment to SQL node.
     *
     * @param segment column segment
     * @return SQL node
     */
    public static SqlIdentifier convert(final ColumnSegment segment) {
        List<String> names = new ArrayList<>();
        segment.getOwner().ifPresent(optional -> addOwnerNames(names, optional));
        names.add(segment.getIdentifier().getValue());
        return new SqlIdentifier(names, SqlParserPos.ZERO);
    }
    
    /**
     * 添加归属对象名称集合.
     *
     * @param names 名称集合
     * @param owner 限定该名称的对象
     */
    private static void addOwnerNames(final List<String> names, final OwnerSegment owner) {
        owner.getOwner().ifPresent(optional -> addOwnerNames(names, optional));
        names.add(owner.getIdentifier().getValue());
    }
}

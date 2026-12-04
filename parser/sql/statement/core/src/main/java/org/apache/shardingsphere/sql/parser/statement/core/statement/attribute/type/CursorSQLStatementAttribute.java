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

package org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.cursor.CursorNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttribute;

import java.util.Optional;

/**
 * SQL 解析中的{@code CursorSQLStatementAttribute}，保存{@code cursorName}。
 * Cursor SQL statement attribute.
 */
@RequiredArgsConstructor
public final class CursorSQLStatementAttribute implements SQLStatementAttribute {
    
    private final CursorNameSegment cursorName;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get cursor name segment.
     *
     * @return cursor name segment
     */
    public Optional<CursorNameSegment> getCursorName() {
        return Optional.ofNullable(cursorName);
    }
}

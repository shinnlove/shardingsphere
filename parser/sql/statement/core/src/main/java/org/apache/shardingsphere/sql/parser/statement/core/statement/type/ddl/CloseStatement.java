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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.cursor.CursorNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.CursorSQLStatementAttribute;

/**
 * 解析器通过 {@code CloseStatement} 表示该类语句。解析结果中的{@code cursorName}、{@code closeAll}、{@code attributes} 由这个节点保存。
 * Close statement.
 */
@Getter
public final class CloseStatement extends DDLStatement {
    
    private final CursorNameSegment cursorName;
    
    private final boolean closeAll;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param cursorName cursor name
     * @param closeAll close all
     */
    public CloseStatement(final DatabaseType databaseType, final CursorNameSegment cursorName, final boolean closeAll) {
        super(databaseType);
        this.cursorName = cursorName;
        this.closeAll = closeAll;
        attributes = new SQLStatementAttributes(new CursorSQLStatementAttribute(cursorName));
    }
}

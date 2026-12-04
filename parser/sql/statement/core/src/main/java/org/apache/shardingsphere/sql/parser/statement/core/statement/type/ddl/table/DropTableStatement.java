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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.Collection;

/**
 * 表示 {@code DROP TABLE} 的语句模型。解析结果中的{@code tables}、{@code ifExists}、{@code temporary} 由这个节点保存。
 * Drop table statement.
 */
@Getter
public final class DropTableStatement extends DDLStatement {
    
    private final Collection<SimpleTableSegment> tables;
    
    private final boolean ifExists;
    
    private final boolean temporary;
    
    private final boolean containsCascade;
    
    private final SQLStatementAttributes attributes;
    
    public DropTableStatement(final DatabaseType databaseType, final Collection<SimpleTableSegment> tables, final boolean ifExists, final boolean containsCascade) {
        this(databaseType, tables, ifExists, false, containsCascade);
    }
    
    /**
     * 初始化 {@code attributes}，由 {@code SQLStatementAttributes} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param tables 表集合
     * @param ifExists if exists
     * @param temporary temporary
     * @param containsCascade contains cascade
     */
    public DropTableStatement(final DatabaseType databaseType, final Collection<SimpleTableSegment> tables, final boolean ifExists, final boolean temporary, final boolean containsCascade) {
        super(databaseType);
        this.tables = tables;
        this.ifExists = ifExists;
        this.temporary = temporary;
        this.containsCascade = containsCascade;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(tables));
    }
}

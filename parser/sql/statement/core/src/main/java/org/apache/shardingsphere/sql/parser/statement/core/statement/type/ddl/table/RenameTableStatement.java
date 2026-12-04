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
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.table.RenameTableDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 解析器通过 {@code RenameTableStatement} 表示该类语句。解析结果中的{@code renameTables}、{@code attributes} 由这个节点保存。
 * Rename table statement.
 */
@Getter
public final class RenameTableStatement extends DDLStatement {
    
    private final Collection<RenameTableDefinitionSegment> renameTables;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param renameTables rename tables
     */
    public RenameTableStatement(final DatabaseType databaseType, final Collection<RenameTableDefinitionSegment> renameTables) {
        super(databaseType);
        this.renameTables = renameTables;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(getTables(renameTables)));
    }
    
    /**
     * 取得表集合.
     *
     * @param renameTables rename tables
     * @return 表集合
     */
    private Collection<SimpleTableSegment> getTables(final Collection<RenameTableDefinitionSegment> renameTables) {
        Collection<SimpleTableSegment> result = new LinkedList<>();
        for (RenameTableDefinitionSegment each : renameTables) {
            result.add(each.getTable());
            result.add(each.getRenameTable());
        }
        return result;
    }
}

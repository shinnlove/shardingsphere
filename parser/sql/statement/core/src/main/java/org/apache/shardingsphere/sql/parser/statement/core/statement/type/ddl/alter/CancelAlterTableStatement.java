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

package org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.alter;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.Collection;
import java.util.List;

/**
 * 解析器通过 {@code CancelAlterTableStatement} 表示该类语句。解析结果中的{@code table}、{@code alterType}、{@code jobIds} 由这个节点保存。
 * Cancel alter table statement.
 */
@Getter
public final class CancelAlterTableStatement extends DDLStatement {
    
    private final SimpleTableSegment table;
    
    private final String alterType;
    
    private final Collection<String> jobIds;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 初始化 {@code attributes}，由 {@code SQLStatementAttributes} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param alterType 变更类型
     * @param jobIds job ids
     */
    public CancelAlterTableStatement(final DatabaseType databaseType, final SimpleTableSegment table, final String alterType, final List<String> jobIds) {
        super(databaseType);
        this.table = table;
        this.alterType = alterType;
        this.jobIds = jobIds;
        attributes = new SQLStatementAttributes(new TableSQLStatementAttribute(table));
    }
}

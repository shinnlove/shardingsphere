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

package org.apache.shardingsphere.sql.parser.statement.doris.dal.show;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.FromTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.DatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.AllowNotUseDatabaseSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.DatabaseSelectRequiredSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TablelessDataSourceBroadcastRouteSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;

import java.util.Optional;

/**
 * 解析器通过 {@code DorisShowQueryStatsStatement} 表示该类语句。解析结果中的{@code database}、{@code fromTable}、{@code all} 由这个节点保存。
 * Show query stats statement for Doris.
 */
@Getter
public final class DorisShowQueryStatsStatement extends DALStatement {
    
    private final DatabaseSegment database;
    
    private final FromTableSegment fromTable;
    
    private final boolean all;
    
    private final boolean verbose;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DALStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param database 数据库
     * @param fromTable 来源于表
     * @param all all
     * @param verbose verbose
     */
    public DorisShowQueryStatsStatement(final DatabaseType databaseType, final DatabaseSegment database, final FromTableSegment fromTable, final boolean all, final boolean verbose) {
        super(databaseType);
        this.database = database;
        this.fromTable = fromTable;
        this.all = all;
        this.verbose = verbose;
        attributes = new SQLStatementAttributes(
                new DatabaseSelectRequiredSQLStatementAttribute(),
                new TableSQLStatementAttribute(null == fromTable ? null : fromTable.getTable()),
                new TablelessDataSourceBroadcastRouteSQLStatementAttribute(),
                new AllowNotUseDatabaseSQLStatementAttribute(true, null == database ? null : database.getIdentifier().getValue()));
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get database.
     *
     * @return database
     */
    public Optional<DatabaseSegment> getDatabase() {
        return Optional.ofNullable(database);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get from table.
     *
     * @return from table
     */
    public Optional<FromTableSegment> getFromTable() {
        return Optional.ofNullable(fromTable);
    }
    
    /**
     * 取得表。
     * Get table.
     *
     * @return table
     */
    public Optional<SimpleTableSegment> getTable() {
        return null == fromTable ? Optional.empty() : Optional.ofNullable(fromTable.getTable());
    }
}

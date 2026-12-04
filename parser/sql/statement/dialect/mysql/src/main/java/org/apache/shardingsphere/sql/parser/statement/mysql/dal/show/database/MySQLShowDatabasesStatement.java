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

package org.apache.shardingsphere.sql.parser.statement.mysql.dal.show.database;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.ShowFilterSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.AllowNotUseDatabaseSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TablelessDataSourceBroadcastRouteSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;

import java.util.Optional;

/**
 * 解析器通过 {@code MySQLShowDatabasesStatement} 表示该类语句。解析结果中的{@code filter}、{@code catalogName}、{@code attributes} 由这个节点保存。
 * Show databases statement for MySQL.
 */
@Getter
public final class MySQLShowDatabasesStatement extends DALStatement {
    
    private final ShowFilterSegment filter;
    
    private final String catalogName;
    
    private final SQLStatementAttributes attributes;
    
    public MySQLShowDatabasesStatement(final DatabaseType databaseType, final ShowFilterSegment filter) {
        this(databaseType, filter, null);
    }
    
    /**
     * 将数据库方言传给 {@code DALStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param filter 筛选
     * @param catalogName catalog name
     */
    public MySQLShowDatabasesStatement(final DatabaseType databaseType, final ShowFilterSegment filter, final String catalogName) {
        super(databaseType);
        this.filter = filter;
        this.catalogName = catalogName;
        attributes = new SQLStatementAttributes(new TablelessDataSourceBroadcastRouteSQLStatementAttribute(), new AllowNotUseDatabaseSQLStatementAttribute(true));
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get filter segment.
     *
     * @return filter segment
     */
    public Optional<ShowFilterSegment> getFilter() {
        return Optional.ofNullable(filter);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get catalog name.
     *
     * @return catalog name
     */
    public Optional<String> getCatalogName() {
        return Optional.ofNullable(catalogName);
    }
}

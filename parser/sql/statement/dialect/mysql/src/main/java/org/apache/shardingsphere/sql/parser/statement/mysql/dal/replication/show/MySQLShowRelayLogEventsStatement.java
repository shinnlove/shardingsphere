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

package org.apache.shardingsphere.sql.parser.statement.mysql.dal.replication.show;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.limit.LimitSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.SQLStatementAttributes;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.AllowNotUseDatabaseSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;

/**
 * 解析器通过 {@code MySQLShowRelayLogEventsStatement} 表示该类语句。解析结果中的{@code logName}、{@code limit}、{@code channel} 由这个节点保存。
 * Show relay log events statement for MySQL.
 */
@Getter
public final class MySQLShowRelayLogEventsStatement extends DALStatement {
    
    private final String logName;
    
    private final LimitSegment limit;
    
    private final String channel;
    
    private final SQLStatementAttributes attributes;
    
    /**
     * 将数据库方言传给 {@code DALStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param logName 日志名称
     * @param limit 数量上限
     * @param channel 通信通道
     */
    public MySQLShowRelayLogEventsStatement(final DatabaseType databaseType, final String logName, final LimitSegment limit, final String channel) {
        super(databaseType);
        this.logName = logName;
        this.limit = limit;
        this.channel = channel;
        attributes = new SQLStatementAttributes(new AllowNotUseDatabaseSQLStatementAttribute(true));
    }
}

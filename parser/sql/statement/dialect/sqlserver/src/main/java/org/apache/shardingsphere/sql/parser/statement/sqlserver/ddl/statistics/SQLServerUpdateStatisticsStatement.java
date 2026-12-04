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

package org.apache.shardingsphere.sql.parser.statement.sqlserver.ddl.statistics;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.statistics.StatisticsStrategySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.List;

/**
 * 解析器通过 {@code SQLServerUpdateStatisticsStatement} 表示该类语句。解析结果中的{@code table}、{@code indexes}、{@code strategy} 由这个节点保存。
 * Update statistics statement for SQLServer.
 */
@Getter
public final class SQLServerUpdateStatisticsStatement extends DDLStatement {
    
    private final SimpleTableSegment table;
    
    private final List<IndexSegment> indexes;
    
    private final StatisticsStrategySegment strategy;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param indexes 索引集合
     * @param strategy 策略
     */
    public SQLServerUpdateStatisticsStatement(final DatabaseType databaseType, final SimpleTableSegment table, final List<IndexSegment> indexes, final StatisticsStrategySegment strategy) {
        super(databaseType);
        this.table = table;
        this.indexes = indexes;
        this.strategy = strategy;
    }
}

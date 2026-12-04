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

package org.apache.shardingsphere.sql.parser.statement.doris.dal;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.PartitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;

import java.util.Collection;

/**
 * 解析器通过 {@code DorisAdminCancelRepairStatement} 表示该类语句。解析结果中的{@code table}、{@code partitions} 由这个节点保存。
 * Admin cancel repair statement for Doris.
 */
@Getter
public final class DorisAdminCancelRepairStatement extends DALStatement {
    
    private final SimpleTableSegment table;
    
    private final Collection<PartitionSegment> partitions;
    
    /**
     * 将数据库方言传给 {@code DALStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param table 表
     * @param partitions 分区集合
     */
    public DorisAdminCancelRepairStatement(final DatabaseType databaseType, final SimpleTableSegment table, final Collection<PartitionSegment> partitions) {
        super(databaseType);
        this.table = table;
        this.partitions = partitions;
    }
}

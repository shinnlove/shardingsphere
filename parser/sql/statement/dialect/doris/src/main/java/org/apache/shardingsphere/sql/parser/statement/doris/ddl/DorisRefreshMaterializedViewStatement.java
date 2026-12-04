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

package org.apache.shardingsphere.sql.parser.statement.doris.ddl;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;

import java.util.List;

/**
 * 解析器通过 {@code DorisRefreshMaterializedViewStatement} 表示该类语句。解析结果中的{@code mvName}、{@code auto}、{@code complete} 由这个节点保存。
 * Refresh materialized view statement for Doris.
 */
@Getter
public final class DorisRefreshMaterializedViewStatement extends DDLStatement {
    
    private final String mvName;
    
    private final boolean auto;
    
    private final boolean complete;
    
    private final List<String> partitionNames;
    
    /**
     * 将数据库方言传给 {@code DDLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param mvName mv name
     * @param auto 自动
     * @param complete complete
     * @param partitionNames 分区名称集合
     */
    public DorisRefreshMaterializedViewStatement(final DatabaseType databaseType, final String mvName, final boolean auto, final boolean complete, final List<String> partitionNames) {
        super(databaseType);
        this.mvName = mvName;
        this.auto = auto;
        this.complete = complete;
        this.partitionNames = partitionNames;
    }
}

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
import lombok.Setter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.FromDatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.ShowLikeSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;

import java.util.Optional;

/**
 * 解析器通过 {@code DorisShowFunctionsStatement} 表示该类语句。解析结果中的{@code global}、{@code full}、{@code builtin} 由这个节点保存。
 * Show functions statement for Doris.
 */
@Getter
@Setter
public final class DorisShowFunctionsStatement extends DALStatement {
    
    private boolean global;
    
    private boolean full;
    
    private boolean builtin;
    
    private FromDatabaseSegment fromDatabase;
    
    private ShowLikeSegment likeSegment;
    
    /**
     * 将数据库方言传给 {@code DALStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     */
    public DorisShowFunctionsStatement(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get from database segment.
     *
     * @return from database segment
     */
    public Optional<FromDatabaseSegment> getFromDatabase() {
        return Optional.ofNullable(fromDatabase);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get like segment.
     *
     * @return like segment
     */
    public Optional<ShowLikeSegment> getLike() {
        return Optional.ofNullable(likeSegment);
    }
}

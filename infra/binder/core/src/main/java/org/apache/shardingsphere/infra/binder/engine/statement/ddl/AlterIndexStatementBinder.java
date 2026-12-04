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

package org.apache.shardingsphere.infra.binder.engine.statement.ddl;

import com.google.common.collect.LinkedHashMultimap;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.type.SimpleTableSegmentBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.AlterIndexStatement;

/**
 * 为 {@code AlterIndexStatement} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。可在 {@link org.apache.shardingsphere.infra.binder.engine.type.DDLStatementBindEngine#bind} 查看构造位置。
 * Alter index statement binder.
 */
public final class AlterIndexStatementBinder implements SQLStatementBinder<AlterIndexStatement> {
    
    /**
     * 满足 {@code !sqlStatement.getSimpleTable().isPresent()}时返回 {@code sqlStatement}.
     *
     * @see SQLStatementBinder#bind
     */
    @Override
    public AlterIndexStatement bind(final AlterIndexStatement sqlStatement, final SQLStatementBinderContext binderContext) {
        if (!sqlStatement.getSimpleTable().isPresent()) {
            return sqlStatement;
        }
        SimpleTableSegment boundTable = SimpleTableSegmentBinder.bind(sqlStatement.getSimpleTable().get(), binderContext, LinkedHashMultimap.create());
        return copy(sqlStatement, boundTable);
    }
    
    /**
     * 创建 {@link AlterIndexStatement} 作为返回值.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param boundTable 绑定后的表
     * @return {@code AlterIndexStatement} 类型的结果
     */
    private AlterIndexStatement copy(final AlterIndexStatement sqlStatement, final SimpleTableSegment boundTable) {
        return new AlterIndexStatement(sqlStatement.getDatabaseType(), sqlStatement.getIndex().orElse(null), sqlStatement.getRenameIndex().orElse(null), boundTable);
    }
}

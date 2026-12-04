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

package org.apache.shardingsphere.infra.binder.engine.statement.dal;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.type.SimpleTableSegmentBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementCopyUtils;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.FlushStatement;

import java.util.ArrayList;
import java.util.Collection;

/**
 * 为 {@code FlushStatement} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。可在 {@link org.apache.shardingsphere.infra.binder.engine.type.DALStatementBindEngine#bind} 查看构造位置。
 * Flush statement binder.
 */
public final class FlushStatementBinder implements SQLStatementBinder<FlushStatement> {
    
    /**
     * {@code tables}为空时返回 {@code sqlStatement}.
     *
     * @see SQLStatementBinder#bind
     */
    @Override
    public FlushStatement bind(final FlushStatement sqlStatement, final SQLStatementBinderContext binderContext) {
        Collection<SimpleTableSegment> tables = sqlStatement.getTables();
        if (tables.isEmpty()) {
            return sqlStatement;
        }
        Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts = LinkedHashMultimap.create();
        Collection<SimpleTableSegment> boundTables = new ArrayList<>();
        for (SimpleTableSegment each : tables) {
            boundTables.add(SimpleTableSegmentBinder.bind(each, binderContext, tableBinderContexts));
        }
        return copyFlushStatement(sqlStatement, boundTables);
    }
    
    /**
     * 满足 {@code tables.equals(sqlStatement.getTables())}时返回 {@code sqlStatement}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param tables 表集合
     * @return {@code FlushStatement} 类型的结果
     */
    private FlushStatement copyFlushStatement(final FlushStatement sqlStatement, final Collection<SimpleTableSegment> tables) {
        if (tables.equals(sqlStatement.getTables())) {
            return sqlStatement;
        }
        try {
            FlushStatement result = sqlStatement.getClass()
                    .getDeclaredConstructor(DatabaseType.class, Collection.class, boolean.class)
                    .newInstance(sqlStatement.getDatabaseType(), tables, sqlStatement.isFlushTable());
            SQLStatementCopyUtils.copyAttributes(sqlStatement, result);
            return result;
        } catch (final ReflectiveOperationException ex) {
            return sqlStatement;
        }
    }
}

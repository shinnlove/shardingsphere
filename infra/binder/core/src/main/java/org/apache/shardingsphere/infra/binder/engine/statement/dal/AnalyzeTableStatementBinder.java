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
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.type.SimpleTableSegmentBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementCopyUtils;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.AnalyzeTableStatement;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 为 {@code AnalyzeTableStatement} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。可在 {@link org.apache.shardingsphere.infra.binder.engine.type.DALStatementBindEngine#bind} 查看构造位置。
 * Analyze table statement binder.
 */
public final class AnalyzeTableStatementBinder implements SQLStatementBinder<AnalyzeTableStatement> {
    
    /**
     * 结合绑定上下文处理 {@code AnalyzeTableStatement}，为下游补齐能够从元数据取得的语义信息.
     *
     * @see SQLStatementBinder#bind
     */
    @Override
    public AnalyzeTableStatement bind(final AnalyzeTableStatement sqlStatement, final SQLStatementBinderContext binderContext) {
        Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts = LinkedHashMultimap.create();
        Collection<SimpleTableSegment> boundTables = sqlStatement.getTables()
                .stream()
                .map(each -> SimpleTableSegmentBinder.bind(each, binderContext, tableBinderContexts))
                .collect(Collectors.toList());
        return copy(sqlStatement, boundTables);
    }
    
    /**
     * 在处理过程中构造 {@link AnalyzeTableStatement}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param tables 表集合
     * @return 结果
     */
    private AnalyzeTableStatement copy(final AnalyzeTableStatement sqlStatement, final Collection<SimpleTableSegment> tables) {
        AnalyzeTableStatement result = new AnalyzeTableStatement(sqlStatement.getDatabaseType(), tables);
        SQLStatementCopyUtils.copyAttributes(sqlStatement, result);
        return result;
    }
}

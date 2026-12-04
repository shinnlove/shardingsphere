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

package org.apache.shardingsphere.infra.binder.engine.statement;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.CaseInsensitiveSet;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;

/**
 * 由 {@link org.apache.shardingsphere.infra.binder.engine.SQLBindEngine#bindSQLStatement} 创建，用于在该次处理过程中传递上下文。
 * SQL statement binder context.
 */
@Getter
public final class SQLStatementBinderContext {
    
    private final ShardingSphereMetaData metaData;
    
    private final String currentDatabaseName;
    
    private final HintValueContext hintValueContext;
    
    private final SQLStatement sqlStatement;
    
    private final Collection<IdentifierValue> currentSchema;
    
    private final Collection<String> commonTableExpressionsSegmentsUniqueAliases = new CaseInsensitiveSet<>();
    
    private final Collection<String> usingColumnNames = new CaseInsensitiveSet<>();
    
    private final Collection<ProjectionSegment> joinTableProjectionSegments = new LinkedList<>();
    
    private final Multimap<CaseInsensitiveString, TableSegmentBinderContext> externalTableBinderContexts = LinkedHashMultimap.create();
    
    @Setter
    @Nullable
    private Multimap<CaseInsensitiveString, TableSegmentBinderContext> orderByFromTableBinderContexts;
    
    private final Collection<String> pivotColumnNames = new CaseInsensitiveSet<>();
    
    private final Collection<String> modelColumnNames = new CaseInsensitiveSet<>();
    
    public SQLStatementBinderContext(final ShardingSphereMetaData metaData, final String currentDatabaseName, final HintValueContext hintValueContext, final SQLStatement sqlStatement) {
        this(metaData, currentDatabaseName, hintValueContext, sqlStatement, Collections.emptyList());
    }
    
    /**
     * 构造时同时保存元数据与会话当前选用的数据库名.
     *
     * @param metaData 元数据
     * @param currentDatabaseName 会话当前选用的数据库名
     * @param hintValueContext 从 SQL 提取的 Hint 信息
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentSchema 当前Schema
     */
    public SQLStatementBinderContext(final ShardingSphereMetaData metaData, final String currentDatabaseName, final HintValueContext hintValueContext, final SQLStatement sqlStatement,
                                     final Collection<IdentifierValue> currentSchema) {
        this.metaData = metaData;
        this.currentDatabaseName = currentDatabaseName;
        this.hintValueContext = hintValueContext;
        this.sqlStatement = sqlStatement;
        this.currentSchema = null == currentSchema ? Collections.emptyList() : currentSchema;
    }
}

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

import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementCopyUtils;
import org.apache.shardingsphere.infra.binder.engine.statement.dml.DeleteStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.dml.InsertStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.dml.SelectStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.dml.UpdateStatementBinder;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.PrepareStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DeleteStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.InsertStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.UpdateStatement;

/**
 * 为 {@code PrepareStatement} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。可在 {@link org.apache.shardingsphere.infra.binder.engine.type.DDLStatementBindEngine#bind} 查看构造位置。
 * Prepare statement binder.
 */
public final class PrepareStatementBinder implements SQLStatementBinder<PrepareStatement> {
    
    /**
     * 结合绑定上下文处理 {@code PrepareStatement}，为下游补齐能够从元数据取得的语义信息.
     *
     * @see SQLStatementBinder#bind
     */
    @Override
    public PrepareStatement bind(final PrepareStatement sqlStatement, final SQLStatementBinderContext binderContext) {
        SelectStatement boundSelect = sqlStatement.getSelect().map(optional -> new SelectStatementBinder().bind(optional, binderContext)).orElse(null);
        InsertStatement boundInsert = sqlStatement.getInsert().map(optional -> new InsertStatementBinder().bind(optional, binderContext)).orElse(null);
        UpdateStatement boundUpdate = sqlStatement.getUpdate().map(optional -> new UpdateStatementBinder().bind(optional, binderContext)).orElse(null);
        DeleteStatement boundDelete = sqlStatement.getDelete().map(optional -> new DeleteStatementBinder().bind(optional, binderContext)).orElse(null);
        return copy(sqlStatement, boundSelect, boundInsert, boundUpdate, boundDelete);
    }
    
    private PrepareStatement copy(final PrepareStatement sqlStatement, final SelectStatement boundSelect, final InsertStatement boundInsert,
                                  final UpdateStatement boundUpdate, final DeleteStatement boundDelete) {
        PrepareStatement result = PrepareStatement.builder()
                .databaseType(sqlStatement.getDatabaseType())
                .select(boundSelect)
                .insert(boundInsert)
                .update(boundUpdate)
                .delete(boundDelete)
                .merge(sqlStatement.getMerge().orElse(null))
                .build();
        SQLStatementCopyUtils.copyAttributes(sqlStatement, result);
        return result;
    }
}

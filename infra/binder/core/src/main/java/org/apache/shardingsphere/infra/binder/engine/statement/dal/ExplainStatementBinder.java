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

import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementCopyUtils;
import org.apache.shardingsphere.infra.binder.engine.type.DMLStatementBindEngine;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.ExplainStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;

/**
 * 为 {@code ExplainStatement} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。可在 {@link org.apache.shardingsphere.infra.binder.engine.type.DALStatementBindEngine#bind} 查看构造位置。
 * Explain statement binder.
 */
public final class ExplainStatementBinder implements SQLStatementBinder<ExplainStatement> {
    
    /**
     * 结合绑定上下文处理 {@code ExplainStatement}，为下游补齐能够从元数据取得的语义信息.
     *
     * @see SQLStatementBinder#bind
     */
    @Override
    public ExplainStatement bind(final ExplainStatement sqlStatement, final SQLStatementBinderContext binderContext) {
        SQLStatement boundSQLStatement = sqlStatement.getExplainableSQLStatement() instanceof DMLStatement
                ? new DMLStatementBindEngine().bind((DMLStatement) sqlStatement.getExplainableSQLStatement(), binderContext)
                : sqlStatement.getExplainableSQLStatement();
        return copy(sqlStatement, boundSQLStatement);
    }
    
    /**
     * 在处理过程中构造 {@link ExplainStatement}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param boundSQLStatement 绑定后的SQL语句
     * @return 结果
     */
    private ExplainStatement copy(final ExplainStatement sqlStatement, final SQLStatement boundSQLStatement) {
        ExplainStatement result = new ExplainStatement(sqlStatement.getDatabaseType(), boundSQLStatement);
        SQLStatementCopyUtils.copyAttributes(sqlStatement, result);
        return result;
    }
}

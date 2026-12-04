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

import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

/**
 * 为 {@link SQLStatement} 的子类型建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。
 * SQL statement binder.
 * 
 * @param <T> type of SQL statement
 */
public interface SQLStatementBinder<T extends SQLStatement> {
    
    /**
     * 结合名称绑定上下文处理传入的 {@link SQLStatement}，为下游补齐能够从元数据取得的语义信息。
     * Bind SQL statement.
     *
     * @param sqlStatement 语法解析得到的语句对象 (SQL statement)
     * @param binderContext 名称绑定上下文 (SQL statement binder context)
     * @return bound SQL statement
     */
    T bind(T sqlStatement, SQLStatementBinderContext binderContext);
}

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

package org.apache.shardingsphere.infra.rewrite.sql.token.common.generator;

import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;

/**
 * 识别 {@code SQL} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。
 * SQL token generator.
 */
public interface SQLTokenGenerator {
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记。
     * Judge whether need to generate SQL token.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (SQL statement context)
     * @return is generate SQL token or not
     */
    boolean isGenerateSQLToken(SQLStatementContext sqlStatementContext);
}

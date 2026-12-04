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

package org.apache.shardingsphere.distsql.parser.core.utility;

import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.engine.core.ParseASTNode;
import org.apache.shardingsphere.sql.parser.engine.core.SQLParserFactory;
import org.apache.shardingsphere.sql.parser.engine.exception.SQLParsingException;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

/**
 * 由 {@link org.apache.shardingsphere.distsql.parser.engine.api.DistSQLStatementParserEngine#parse} 构造。
 * SQL statement parser engine for utility DistSQL.
 */
public final class UtilityDistSQLStatementParserEngine {
    
    /**
     * 完成 {@code parse} 后返回 {@code getSQLStatement(sql, (ParseASTNode) astNode)}.
     * Parse SQL.
     *
     * @param sql SQL (SQL to be parsed)
     * @return SQL statement
     */
    public SQLStatement parse(final String sql) {
        ASTNode astNode = parseToASTNode(sql);
        return getSQLStatement(sql, (ParseASTNode) astNode);
    }
    
    /**
     * 使用 Utility DistSQL 的词法和语法分析器构造 AST，解析失败时按 SQL 解析异常报告.
     *
     * @param sql SQL
     * @return {@code ASTNode} 类型的结果
     * @throws SQLParsingException 命中方法体中的异常分支
     */
    private ASTNode parseToASTNode(final String sql) {
        try {
            return SQLParserFactory.newInstance(sql, UtilityDistSQLLexer.class, UtilityDistSQLParser.class).parse();
        } catch (final ParseCancellationException ignored) {
            throw new SQLParsingException(sql);
        }
    }
    
    /**
     * 满足 {@code parseASTNode.getRootNode() instanceof ErrorNode}时抛出 {@code SQLParsingException}.
     *
     * @param sql SQL
     * @param parseASTNode 解析AST节点
     * @return 已解析的 SQL 语句
     * @throws SQLParsingException 命中方法体中的异常分支
     */
    private SQLStatement getSQLStatement(final String sql, final ParseASTNode parseASTNode) {
        if (parseASTNode.getRootNode() instanceof ErrorNode) {
            throw new SQLParsingException(sql);
        }
        return (SQLStatement) (new UtilityDistSQLStatementVisitor()).visit(parseASTNode.getRootNode());
    }
}

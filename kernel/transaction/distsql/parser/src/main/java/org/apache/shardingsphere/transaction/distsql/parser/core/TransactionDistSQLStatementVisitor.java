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

package org.apache.shardingsphere.transaction.distsql.parser.core;

import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementBaseVisitor;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementParser.AlterTransactionRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementParser.PropertiesDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementParser.PropertyContext;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementParser.ProviderDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementParser.ShowTransactionRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.TransactionDistSQLStatementParser.TransactionRuleDefinitionContext;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.SQLVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.util.IdentifierValueUtils;
import org.apache.shardingsphere.transaction.distsql.segment.TransactionProviderSegment;
import org.apache.shardingsphere.transaction.distsql.statement.queryable.ShowTransactionRuleStatement;
import org.apache.shardingsphere.transaction.distsql.statement.updatable.AlterTransactionRuleStatement;

import java.util.Properties;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitShowTransactionRule} 处理 {@code ShowTransactionRule} 语法分支。
 * SQL statement visitor for transaction DistSQL.
 */
public final class TransactionDistSQLStatementVisitor extends TransactionDistSQLStatementBaseVisitor<ASTNode> implements SQLVisitor<ASTNode> {
    
    /**
     * 访问 {@code ShowTransactionRule} 语法节点，构造 {@code ShowTransactionRuleStatement}.
     */
    @Override
    public ASTNode visitShowTransactionRule(final ShowTransactionRuleContext ctx) {
        return new ShowTransactionRuleStatement();
    }
    
    /**
     * 将 {@code AlterTransactionRule} 分支交给 {@code visit} 处理.
     */
    @Override
    public ASTNode visitAlterTransactionRule(final AlterTransactionRuleContext ctx) {
        return visit(ctx.transactionRuleDefinition());
    }
    
    /**
     * 访问 {@code TransactionRuleDefinition} 语法节点。本方法内可定位到 {@code AlterTransactionRuleStatement}、{@code TransactionProviderSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitTransactionRuleDefinition(final TransactionRuleDefinitionContext ctx) {
        return null == ctx.providerDefinition() ? new AlterTransactionRuleStatement(IdentifierValueUtils.getValue(ctx.defaultType()), new TransactionProviderSegment(null, null))
                : new AlterTransactionRuleStatement(IdentifierValueUtils.getValue(ctx.defaultType()), (TransactionProviderSegment) visit(ctx.providerDefinition()));
    }
    
    /**
     * 访问 {@code ProviderDefinition} 语法节点，构造 {@code TransactionProviderSegment}.
     */
    @Override
    public ASTNode visitProviderDefinition(final ProviderDefinitionContext ctx) {
        return new TransactionProviderSegment(IdentifierValueUtils.getValue(ctx.providerName()), getProperties(ctx.propertiesDefinition()));
    }
    
    /**
     * 满足 {@code null == ctx || null == ctx.properties()}时返回 {@code result}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 配置属性
     */
    private Properties getProperties(final PropertiesDefinitionContext ctx) {
        Properties result = new Properties();
        if (null == ctx || null == ctx.properties()) {
            return result;
        }
        for (PropertyContext each : ctx.properties().property()) {
            result.setProperty(QuoteCharacter.unwrapText(each.key.getText()), QuoteCharacter.unwrapText(each.value.getText()));
        }
        return result;
    }
}

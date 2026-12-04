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

package org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.type;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.TCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.BeginDistributedTransactionContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.BeginTransactionContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.CommitContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.CommitWorkContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.IsolationLevelContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.RollbackContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.RollbackWorkContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.SavepointContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.SetImplicitTransactionsContext;
import org.apache.shardingsphere.sql.parser.autogen.SQLServerStatementParser.SetTransactionContext;
import org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.SQLServerStatementVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionIsolationLevel;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.BeginTransactionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.CommitStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.RollbackStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SavepointStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SetAutoCommitStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SetTransactionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XABeginStatement;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitSetTransaction} 处理 {@code SetTransaction} 语法分支。
 * TCL statement visitor for SQLServer.
 */
public final class SQLServerTCLStatementVisitor extends SQLServerStatementVisitor implements TCLStatementVisitor {
    
    public SQLServerTCLStatementVisitor(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 访问 {@code SetTransaction} 语法节点，构造 {@code SetTransactionStatement}.
     */
    @Override
    public ASTNode visitSetTransaction(final SetTransactionContext ctx) {
        return new SetTransactionStatement(getDatabaseType(), null, getTransactionIsolationLevel(ctx.isolationLevel()), null);
    }
    
    /**
     * 满足 {@code null != ctx.UNCOMMITTED()}时返回 {@code TransactionIsolationLevel.READ_UNCOMMITTED}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code TransactionIsolationLevel} 类型的结果
     */
    private TransactionIsolationLevel getTransactionIsolationLevel(final IsolationLevelContext ctx) {
        if (null != ctx.UNCOMMITTED()) {
            return TransactionIsolationLevel.READ_UNCOMMITTED;
        }
        if (null != ctx.COMMITTED()) {
            return TransactionIsolationLevel.READ_COMMITTED;
        }
        if (null != ctx.REPEATABLE()) {
            return TransactionIsolationLevel.REPEATABLE_READ;
        }
        if (null != ctx.SNAPSHOT()) {
            return TransactionIsolationLevel.SNAPSHOT;
        }
        return TransactionIsolationLevel.SERIALIZABLE;
    }
    
    /**
     * 访问 {@code SetImplicitTransactions} 语法节点，构造 {@code SetAutoCommitStatement}.
     */
    @Override
    public ASTNode visitSetImplicitTransactions(final SetImplicitTransactionsContext ctx) {
        return new SetAutoCommitStatement(getDatabaseType(), "ON".equalsIgnoreCase(ctx.implicitTransactionsValue().getText()));
    }
    
    /**
     * 访问 {@code BeginTransaction} 语法节点，构造 {@code BeginTransactionStatement}.
     */
    @Override
    public ASTNode visitBeginTransaction(final BeginTransactionContext ctx) {
        return new BeginTransactionStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Commit} 语法节点，构造 {@code CommitStatement}.
     */
    @Override
    public ASTNode visitCommit(final CommitContext ctx) {
        return new CommitStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CommitWork} 语法节点，构造 {@code CommitStatement}.
     */
    @Override
    public ASTNode visitCommitWork(final CommitWorkContext ctx) {
        return new CommitStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Rollback} 语法节点，构造 {@code RollbackStatement}.
     */
    @Override
    public ASTNode visitRollback(final RollbackContext ctx) {
        return new RollbackStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code RollbackWork} 语法节点，构造 {@code RollbackStatement}.
     */
    @Override
    public ASTNode visitRollbackWork(final RollbackWorkContext ctx) {
        return new RollbackStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Savepoint} 语法节点，构造 {@code SavepointStatement}.
     */
    @Override
    public ASTNode visitSavepoint(final SavepointContext ctx) {
        return new SavepointStatement(getDatabaseType(), null);
    }
    
    /**
     * 访问 {@code BeginDistributedTransaction} 语法节点。本方法内可定位到 {@code XABeginStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitBeginDistributedTransaction(final BeginDistributedTransactionContext ctx) {
        String xid = null;
        if (null != ctx.transactionName()) {
            xid = ctx.transactionName().getText();
        } else if (null != ctx.transactionVariableName()) {
            xid = ctx.transactionVariableName().getText();
        }
        return new XABeginStatement(getDatabaseType(), xid);
    }
}

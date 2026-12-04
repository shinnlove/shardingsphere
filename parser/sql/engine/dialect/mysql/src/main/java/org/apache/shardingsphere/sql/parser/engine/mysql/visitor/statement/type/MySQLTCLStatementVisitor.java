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

package org.apache.shardingsphere.sql.parser.engine.mysql.visitor.statement.type;

import org.antlr.v4.runtime.Token;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.TCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.BeginTransactionContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.CommitContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.IsolationTypesContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.OptionTypeContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.ReleaseSavepointContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.RollbackContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.SavepointContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.SetAutoCommitContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.SetTransactionContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.TransactionAccessModeContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.XaBeginContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.XaCommitContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.XaEndContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.XaPrepareContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.XaRecoveryContext;
import org.apache.shardingsphere.sql.parser.autogen.MySQLStatementParser.XaRollbackContext;
import org.apache.shardingsphere.sql.parser.engine.mysql.visitor.statement.MySQLStatementVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.enums.OperationScope;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionAccessType;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionIsolationLevel;
import org.apache.shardingsphere.sql.parser.statement.core.segment.tcl.AutoCommitSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.BeginTransactionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.CommitStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.ReleaseSavepointStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.RollbackStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SavepointStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SetAutoCommitStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.SetTransactionStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XABeginStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XACommitStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XAEndStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XAPrepareStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XARecoveryStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.tcl.xa.XARollbackStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitSetTransaction} 处理 {@code SetTransaction} 语法分支。
 * TCL statement visitor for MySQL.
 */
public final class MySQLTCLStatementVisitor extends MySQLStatementVisitor implements TCLStatementVisitor {
    
    public MySQLTCLStatementVisitor(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 访问 {@code SetTransaction} 语法节点。本方法内可定位到 {@code SetTransactionStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitSetTransaction(final SetTransactionContext ctx) {
        return new SetTransactionStatement(getDatabaseType(), getOperationScope(ctx.optionType()),
                getTransactionIsolationLevel(null == ctx.transactionCharacteristics().isolationLevel() ? null : ctx.transactionCharacteristics().isolationLevel().isolationTypes()),
                getTransactionAccessType(ctx.transactionCharacteristics().transactionAccessMode()));
    }
    
    /**
     * 当前语法规则的解析上下文为空时返回 {@code null}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code OperationScope} 类型的结果
     */
    private OperationScope getOperationScope(final OptionTypeContext ctx) {
        if (null == ctx) {
            return null;
        }
        if (null != ctx.SESSION()) {
            return OperationScope.SESSION;
        }
        if (null != ctx.GLOBAL()) {
            return OperationScope.GLOBAL;
        }
        return null;
    }
    
    /**
     * 当前语法规则的解析上下文为空时返回 {@code null}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code TransactionIsolationLevel} 类型的结果
     */
    private TransactionIsolationLevel getTransactionIsolationLevel(final IsolationTypesContext ctx) {
        if (null == ctx) {
            return null;
        }
        if (null != ctx.SERIALIZABLE()) {
            return TransactionIsolationLevel.SERIALIZABLE;
        }
        if (null != ctx.COMMITTED()) {
            return TransactionIsolationLevel.READ_COMMITTED;
        }
        if (null != ctx.UNCOMMITTED()) {
            return TransactionIsolationLevel.READ_UNCOMMITTED;
        }
        if (null != ctx.REPEATABLE()) {
            return TransactionIsolationLevel.REPEATABLE_READ;
        }
        return null;
    }
    
    /**
     * 当前语法规则的解析上下文为空时返回 {@code null}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 事务访问类型
     */
    private TransactionAccessType getTransactionAccessType(final TransactionAccessModeContext ctx) {
        if (null == ctx) {
            return null;
        }
        if (null != ctx.ONLY()) {
            return TransactionAccessType.READ_ONLY;
        }
        if (null != ctx.WRITE()) {
            return TransactionAccessType.READ_WRITE;
        }
        return null;
    }
    
    /**
     * 访问 {@code SetAutoCommit} 语法节点，构造 {@code SetAutoCommitStatement}.
     */
    @Override
    public ASTNode visitSetAutoCommit(final SetAutoCommitContext ctx) {
        return new SetAutoCommitStatement(getDatabaseType(), generateAutoCommitSegment(ctx.autoCommitValue).isAutoCommit());
    }
    
    /**
     * 处理 {@code generateAutoCommitSegment} 时使用 {@link AutoCommitSegment}.
     *
     * @param ctx 当前位置的语法词元
     * @return {@code AutoCommitSegment} 类型的结果
     */
    private AutoCommitSegment generateAutoCommitSegment(final Token ctx) {
        boolean autoCommit = "1".equals(ctx.getText()) || "ON".equals(ctx.getText());
        return new AutoCommitSegment(ctx.getStartIndex(), ctx.getStopIndex(), autoCommit);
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
     * 访问 {@code Rollback} 语法节点。本方法内可定位到 {@code RollbackStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitRollback(final RollbackContext ctx) {
        return null == ctx.identifier() ? new RollbackStatement(getDatabaseType()) : new RollbackStatement(getDatabaseType(), ((IdentifierValue) visit(ctx.identifier())).getValue());
    }
    
    /**
     * 访问 {@code Savepoint} 语法节点，构造 {@code SavepointStatement}.
     */
    @Override
    public ASTNode visitSavepoint(final SavepointContext ctx) {
        return new SavepointStatement(getDatabaseType(), ((IdentifierValue) visit(ctx.identifier())).getValue());
    }
    
    /**
     * 访问 {@code ReleaseSavepoint} 语法节点，构造 {@code ReleaseSavepointStatement}.
     */
    @Override
    public ASTNode visitReleaseSavepoint(final ReleaseSavepointContext ctx) {
        return new ReleaseSavepointStatement(getDatabaseType(), ((IdentifierValue) visit(ctx.identifier())).getValue());
    }
    
    /**
     * 访问 {@code XaBegin} 语法节点，构造 {@code XABeginStatement}.
     */
    @Override
    public ASTNode visitXaBegin(final XaBeginContext ctx) {
        return new XABeginStatement(getDatabaseType(), ctx.xid().getText());
    }
    
    /**
     * 访问 {@code XaPrepare} 语法节点，构造 {@code XAPrepareStatement}.
     */
    @Override
    public ASTNode visitXaPrepare(final XaPrepareContext ctx) {
        return new XAPrepareStatement(getDatabaseType(), ctx.xid().getText());
    }
    
    /**
     * 访问 {@code XaCommit} 语法节点，构造 {@code XACommitStatement}.
     */
    @Override
    public ASTNode visitXaCommit(final XaCommitContext ctx) {
        return new XACommitStatement(getDatabaseType(), ctx.xid().getText());
    }
    
    /**
     * 访问 {@code XaRollback} 语法节点，构造 {@code XARollbackStatement}.
     */
    @Override
    public ASTNode visitXaRollback(final XaRollbackContext ctx) {
        return new XARollbackStatement(getDatabaseType(), ctx.xid().getText());
    }
    
    /**
     * 访问 {@code XaEnd} 语法节点，构造 {@code XAEndStatement}.
     */
    @Override
    public ASTNode visitXaEnd(final XaEndContext ctx) {
        return new XAEndStatement(getDatabaseType(), ctx.xid().getText());
    }
    
    /**
     * 访问 {@code XaRecovery} 语法节点，构造 {@code XARecoveryStatement}.
     */
    @Override
    public ASTNode visitXaRecovery(final XaRecoveryContext ctx) {
        return new XARecoveryStatement(getDatabaseType());
    }
}

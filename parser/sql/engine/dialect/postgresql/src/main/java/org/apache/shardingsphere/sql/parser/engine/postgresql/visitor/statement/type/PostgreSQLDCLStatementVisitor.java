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

package org.apache.shardingsphere.sql.parser.engine.postgresql.visitor.statement.type;

import org.antlr.v4.runtime.ParserRuleContext;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterRoleContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AlterUserContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AnyNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AttrsContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateGroupContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateRoleContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CreateUserContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropRoleContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.DropUserContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.FuncNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.FunctionWithArgtypesContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.GrantContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.IndirectionContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NameListContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.NumericOnlyContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.OnObjectClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.PrivilegeClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.PrivilegeLevelContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.QualifiedNameContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.QualifiedNameListContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ReassignOwnedContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.RevokeContext;
import org.apache.shardingsphere.sql.parser.engine.postgresql.visitor.statement.PostgreSQLStatementVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dcl.PrivilegeObjectSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.GrantStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.RevokeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.role.AlterRoleStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.role.CreateRoleStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.role.DropRoleStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.user.AlterUserStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.user.CreateUserStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.user.DropUserStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.collection.CollectionValue;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dcl.PostgreSQLCreateGroupStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dcl.PostgreSQLReassignOwnedStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitGrant} 处理 {@code Grant} 语法分支。
 * DCL statement visitor for PostgreSQL.
 */
public final class PostgreSQLDCLStatementVisitor extends PostgreSQLStatementVisitor implements DCLStatementVisitor {
    
    public PostgreSQLDCLStatementVisitor(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 访问 {@code Grant} 语法节点。本方法内可定位到 {@code GrantStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitGrant(final GrantContext ctx) {
        GrantStatement result = new GrantStatement(getDatabaseType(), containsTableSegment(ctx.privilegeClause()) ? getTableSegments(ctx.privilegeClause()) : Collections.emptyList());
        fillPrivilegeObjects(result.getPrivilegeObjects(), ctx.privilegeClause());
        return result;
    }
    
    /**
     * 访问 {@code Revoke} 语法节点。本方法内可定位到 {@code RevokeStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitRevoke(final RevokeContext ctx) {
        RevokeStatement result = new RevokeStatement(getDatabaseType(), containsTableSegment(ctx.privilegeClause()) ? getTableSegments(ctx.privilegeClause()) : Collections.emptyList());
        fillPrivilegeObjects(result.getPrivilegeObjects(), ctx.privilegeClause());
        return result;
    }
    
    /**
     * 检查是否包含表片段.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 条件满足时返回 true
     */
    private boolean containsTableSegment(final PrivilegeClauseContext ctx) {
        return null != ctx && null != ctx.onObjectClause() && null != ctx.onObjectClause().privilegeLevel() && null != ctx.onObjectClause().privilegeLevel().tableNames();
    }
    
    /**
     * 取得表片段集合.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 表片段集合
     */
    @SuppressWarnings("unchecked")
    private Collection<SimpleTableSegment> getTableSegments(final PrivilegeClauseContext ctx) {
        return ((CollectionValue<SimpleTableSegment>) visit(ctx.onObjectClause().privilegeLevel().tableNames())).getValue();
    }
    
    /**
     * 满足 {@code null == ctx || null == ctx.onObjectClause()}时提前结束本次处理.
     *
     * @param result 结果
     * @param ctx 当前语法规则的解析上下文
     */
    private void fillPrivilegeObjects(final Collection<PrivilegeObjectSegment> result, final PrivilegeClauseContext ctx) {
        if (null == ctx || null == ctx.onObjectClause()) {
            return;
        }
        OnObjectClauseContext onObjectClause = ctx.onObjectClause();
        String objectType = getObjectType(onObjectClause);
        if (null != onObjectClause.nameList()) {
            fillNamePrivilegeObjects(result, objectType, onObjectClause.nameList());
        } else if (null != onObjectClause.anyNameList()) {
            for (AnyNameContext each : onObjectClause.anyNameList().anyName()) {
                addPrivilegeObject(result, objectType, each, getAnyNameIdentifiers(each));
            }
        } else if (null != onObjectClause.functionWithArgtypesList()) {
            for (FunctionWithArgtypesContext each : onObjectClause.functionWithArgtypesList().functionWithArgtypes()) {
                addPrivilegeObject(result, objectType, each, getFunctionIdentifiers(each));
            }
        } else if (null != onObjectClause.numericOnlyList()) {
            for (NumericOnlyContext each : onObjectClause.numericOnlyList().numericOnly()) {
                addPrivilegeObject(result, objectType, each, Collections.singletonList(new IdentifierValue(each.getText())));
            }
        } else if (null != onObjectClause.qualifiedNameList()) {
            fillQualifiedNamePrivilegeObjects(result, objectType, onObjectClause.qualifiedNameList());
        } else {
            fillPrivilegeLevelObjects(result, objectType, onObjectClause.privilegeLevel());
        }
    }
    
    /**
     * 取得对象类型.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 对象类型
     */
    private String getObjectType(final OnObjectClauseContext ctx) {
        if (null != ctx.ALL() || null != ctx.SCHEMA()) {
            return "SCHEMA";
        }
        if (null != ctx.DATABASE()) {
            return "DATABASE";
        }
        if (null != ctx.DOMAIN()) {
            return "DOMAIN";
        }
        if (null != ctx.FUNCTION()) {
            return "FUNCTION";
        }
        if (null != ctx.PROCEDURE()) {
            return "PROCEDURE";
        }
        if (null != ctx.ROUTINE()) {
            return "ROUTINE";
        }
        if (null != ctx.LANGUAGE()) {
            return "LANGUAGE";
        }
        if (null != ctx.LARGE()) {
            return "LARGE OBJECT";
        }
        if (null != ctx.TABLESPACE()) {
            return "TABLESPACE";
        }
        if (null != ctx.TYPE()) {
            return "TYPE";
        }
        if (null != ctx.SEQUENCE()) {
            return "SEQUENCE";
        }
        if (null != ctx.FOREIGN()) {
            return null == ctx.DATA() ? "FOREIGN SERVER" : "FOREIGN DATA WRAPPER";
        }
        return "TABLE";
    }
    
    /**
     * 上层入口见 {@link #fillPrivilegeObjects}.
     *
     * @param result 结果
     * @param objectType 对象类型
     * @param ctx 当前语法规则的解析上下文
     */
    private void fillNamePrivilegeObjects(final Collection<PrivilegeObjectSegment> result, final String objectType,
                                          final NameListContext ctx) {
        if (null != ctx.nameList()) {
            fillNamePrivilegeObjects(result, objectType, ctx.nameList());
        }
        NameContext name = ctx.name();
        addPrivilegeObject(result, objectType, name, Collections.singletonList(createIdentifierValue(name.getText())));
    }
    
    /**
     * 上层入口见 {@link #fillPrivilegeObjects}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private List<IdentifierValue> getAnyNameIdentifiers(final AnyNameContext ctx) {
        List<IdentifierValue> result = new LinkedList<>();
        result.add(createIdentifierValue(ctx.colId().getText()));
        if (null != ctx.attrs()) {
            fillAttrsIdentifiers(result, ctx.attrs());
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #getAnyNameIdentifiers}.
     *
     * @param result 结果
     * @param ctx 当前语法规则的解析上下文
     */
    private void fillAttrsIdentifiers(final Collection<IdentifierValue> result, final AttrsContext ctx) {
        if (null != ctx.attrs()) {
            fillAttrsIdentifiers(result, ctx.attrs());
        }
        result.add(createIdentifierValue(ctx.attrName().getText()));
    }
    
    /**
     * 处理 {@code getFunctionIdentifiers} 时使用 {@link IdentifierValue}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private List<IdentifierValue> getFunctionIdentifiers(final FunctionWithArgtypesContext ctx) {
        if (null != ctx.funcName()) {
            return getFunctionIdentifiers(ctx.funcName());
        }
        List<IdentifierValue> result = new LinkedList<>();
        if (null != ctx.typeFuncNameKeyword()) {
            result.add(new IdentifierValue(ctx.typeFuncNameKeyword().getText()));
        } else {
            result.add(createIdentifierValue(ctx.colId().getText()));
            fillIndirectionIdentifiers(result, ctx.indirection());
        }
        return result;
    }
    
    /**
     * 完成 {@code getFunctionIdentifiers} 后返回 {@code result}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 结果
     */
    private List<IdentifierValue> getFunctionIdentifiers(final FuncNameContext ctx) {
        List<IdentifierValue> result = new LinkedList<>();
        if (null == ctx.typeFunctionName()) {
            result.add(createIdentifierValue(ctx.colId().getText()));
            fillIndirectionIdentifiers(result, ctx.indirection());
            return result;
        }
        if (null != ctx.owner()) {
            result.add(createIdentifierValue(ctx.owner().getText()));
        }
        result.add(createIdentifierValue(ctx.typeFunctionName().getText()));
        return result;
    }
    
    /**
     * 当前语法规则的解析上下文为空时提前结束本次处理.
     *
     * @param result 结果
     * @param ctx 当前语法规则的解析上下文
     */
    private void fillIndirectionIdentifiers(final Collection<IdentifierValue> result, final IndirectionContext ctx) {
        if (null == ctx) {
            return;
        }
        if (null != ctx.indirection()) {
            fillIndirectionIdentifiers(result, ctx.indirection());
        }
        if (null != ctx.indirectionEl().attrName()) {
            result.add(createIdentifierValue(ctx.indirectionEl().attrName().getText()));
        }
    }
    
    /**
     * 上层入口见 {@link #fillPrivilegeObjects}.
     *
     * @param result 结果
     * @param objectType 对象类型
     * @param ctx 当前语法规则的解析上下文
     */
    private void fillQualifiedNamePrivilegeObjects(final Collection<PrivilegeObjectSegment> result, final String objectType, final QualifiedNameListContext ctx) {
        if (null != ctx.qualifiedNameList()) {
            fillQualifiedNamePrivilegeObjects(result, objectType, ctx.qualifiedNameList());
        }
        QualifiedNameContext qualifiedName = ctx.qualifiedName();
        addSimpleTablePrivilegeObject(result, objectType, (SimpleTableSegment) visit(qualifiedName));
    }
    
    /**
     * 处理 {@code fillPrivilegeLevelObjects} 时使用 {@link IdentifierValue}.
     *
     * @param result 结果
     * @param objectType 对象类型
     * @param ctx 当前语法规则的解析上下文
     */
    @SuppressWarnings("unchecked")
    private void fillPrivilegeLevelObjects(final Collection<PrivilegeObjectSegment> result, final String objectType, final PrivilegeLevelContext ctx) {
        if (null != ctx.tableNames()) {
            for (SimpleTableSegment each : ((CollectionValue<SimpleTableSegment>) visit(ctx.tableNames())).getValue()) {
                addSimpleTablePrivilegeObject(result, objectType, each);
            }
            return;
        }
        List<IdentifierValue> identifiers = new LinkedList<>();
        if (null != ctx.identifier()) {
            identifiers.add((IdentifierValue) visit(ctx.identifier()));
            identifiers.add(new IdentifierValue("*"));
        } else if (null != ctx.schemaName()) {
            identifiers.add((IdentifierValue) visit(ctx.schemaName()));
            identifiers.add(createIdentifierValue(ctx.routineName().getText()));
        } else {
            identifiers.add(new IdentifierValue("*"));
            if (null != ctx.DOT_ASTERISK_()) {
                identifiers.add(new IdentifierValue("*"));
            }
        }
        addPrivilegeObject(result, objectType, ctx, identifiers);
    }
    
    /**
     * 处理 {@code addSimpleTablePrivilegeObject} 时使用 {@link PrivilegeObjectSegment}.
     *
     * @param result 结果
     * @param objectType 对象类型
     * @param table 表
     */
    private void addSimpleTablePrivilegeObject(final Collection<PrivilegeObjectSegment> result, final String objectType, final SimpleTableSegment table) {
        List<IdentifierValue> identifiers = new LinkedList<>();
        table.getOwner().ifPresent(owner -> fillOwnerIdentifiers(identifiers, owner));
        identifiers.add(table.getTableName().getIdentifier());
        PrivilegeObjectSegment privilegeObject = new PrivilegeObjectSegment(table.getStartIndex(), table.getStopIndex(), objectType);
        privilegeObject.getIdentifiers().addAll(identifiers);
        result.add(privilegeObject);
    }
    
    /**
     * 上层入口见 {@link #addSimpleTablePrivilegeObject}.
     *
     * @param result 结果
     * @param owner 限定该名称的对象
     */
    private void fillOwnerIdentifiers(final Collection<IdentifierValue> result, final OwnerSegment owner) {
        owner.getOwner().ifPresent(each -> fillOwnerIdentifiers(result, each));
        result.add(owner.getIdentifier());
    }
    
    /**
     * 添加权限对象.
     *
     * @param result 结果
     * @param objectType 对象类型
     * @param ctx 当前语法规则的解析上下文
     * @param identifiers identifiers
     */
    private void addPrivilegeObject(final Collection<PrivilegeObjectSegment> result, final String objectType, final ParserRuleContext ctx,
                                    final Collection<IdentifierValue> identifiers) {
        PrivilegeObjectSegment privilegeObject = new PrivilegeObjectSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(), objectType);
        privilegeObject.getIdentifiers().addAll(identifiers);
        result.add(privilegeObject);
    }
    
    /**
     * 访问 {@code CreateUser} 语法节点，构造 {@code CreateUserStatement}.
     */
    @Override
    public ASTNode visitCreateUser(final CreateUserContext ctx) {
        return new CreateUserStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropUser} 语法节点，构造 {@code DropUserStatement}.
     */
    @Override
    public ASTNode visitDropUser(final DropUserContext ctx) {
        return new DropUserStatement(getDatabaseType(), Collections.emptyList());
    }
    
    /**
     * 访问 {@code AlterUser} 语法节点，构造 {@code AlterUserStatement}.
     */
    @Override
    public ASTNode visitAlterUser(final AlterUserContext ctx) {
        return new AlterUserStatement(getDatabaseType(), null);
    }
    
    /**
     * 访问 {@code CreateRole} 语法节点，构造 {@code CreateRoleStatement}.
     */
    @Override
    public ASTNode visitCreateRole(final CreateRoleContext ctx) {
        return new CreateRoleStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code AlterRole} 语法节点，构造 {@code AlterRoleStatement}.
     */
    @Override
    public ASTNode visitAlterRole(final AlterRoleContext ctx) {
        return new AlterRoleStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code DropRole} 语法节点，构造 {@code DropRoleStatement}.
     */
    @Override
    public ASTNode visitDropRole(final DropRoleContext ctx) {
        return new DropRoleStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code ReassignOwned} 语法节点，构造 {@code PostgreSQLReassignOwnedStatement}.
     */
    @Override
    public ASTNode visitReassignOwned(final ReassignOwnedContext ctx) {
        return new PostgreSQLReassignOwnedStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code CreateGroup} 语法节点，构造 {@code PostgreSQLCreateGroupStatement}.
     */
    @Override
    public ASTNode visitCreateGroup(final CreateGroupContext ctx) {
        return new PostgreSQLCreateGroupStatement(getDatabaseType());
    }
}

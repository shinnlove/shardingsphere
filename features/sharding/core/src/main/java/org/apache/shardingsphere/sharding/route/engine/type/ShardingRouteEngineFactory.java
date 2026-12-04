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

package org.apache.shardingsphere.sharding.route.engine.type;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingCondition;
import org.apache.shardingsphere.sharding.route.engine.condition.ShardingConditions;
import org.apache.shardingsphere.sharding.route.engine.type.broadcast.ShardingDatabaseBroadcastRouteEngine;
import org.apache.shardingsphere.sharding.route.engine.type.broadcast.ShardingInstanceBroadcastRouteEngine;
import org.apache.shardingsphere.sharding.route.engine.type.broadcast.ShardingTableBroadcastRouteEngine;
import org.apache.shardingsphere.sharding.route.engine.type.complex.ShardingComplexRouteEngine;
import org.apache.shardingsphere.sharding.route.engine.type.ignore.ShardingIgnoreRouteEngine;
import org.apache.shardingsphere.sharding.route.engine.type.standard.ShardingStandardRouteEngine;
import org.apache.shardingsphere.sharding.route.engine.type.unicast.ShardingUnicastRouteEngine;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.CursorSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableBroadcastRouteSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.DCLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.AlterProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.CreateProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.DropProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;

import java.util.Collection;

/**
 * 按语句种类、表拓扑和条件选择路由引擎。普通单分片表或满足连接条件的绑定表可以走标准路由，多张独立分片表进入复合路由。
 * Sharding routing engine factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShardingRouteEngineFactory {
    
    /**
     * Create new instance of routing engine.
     *
     * @param rule sharding rule
     * @param database database
     * @param queryContext query context
     * @param shardingConditions shardingConditions
     * @param logicTableNames logic table names
     * @param props ShardingSphere properties
     * @return created instance
     */
    public static ShardingRouteEngine newInstance(final ShardingRule rule, final ShardingSphereDatabase database, final QueryContext queryContext,
                                                  final ShardingConditions shardingConditions, final Collection<String> logicTableNames, final ConfigurationProperties props) {
        SQLStatementContext sqlStatementContext = queryContext.getSqlStatementContext();
        SQLStatement sqlStatement = sqlStatementContext.getSqlStatement();
        if (sqlStatement instanceof DDLStatement) {
            return queryContext.getSqlStatementContext().getSqlStatement().getAttributes().findAttribute(CursorSQLStatementAttribute.class).isPresent()
                    ? getCursorRouteEngine(rule, sqlStatementContext, queryContext.getHintValueContext(), shardingConditions, logicTableNames, props)
                    : getDDLRouteEngine(database, sqlStatement, logicTableNames);
        }
        if (sqlStatement instanceof DALStatement) {
            SQLStatementContext routingSQLStatementContext = shardingConditions.getSqlStatementContext();
            return routingSQLStatementContext.getSqlStatement() instanceof DMLStatement
                    ? getDQLRouteEngine(rule, routingSQLStatementContext, queryContext, shardingConditions, logicTableNames, props)
                    : getDALRouteEngine(database, sqlStatementContext.getSqlStatement(), queryContext.getConnectionContext(), logicTableNames);
        }
        if (sqlStatement instanceof DCLStatement) {
            return getDCLRouteEngine(database, sqlStatementContext, logicTableNames);
        }
        return getDQLRouteEngine(rule, sqlStatementContext, queryContext, shardingConditions, logicTableNames, props);
    }
    
    /**
     * 取得DDL路由引擎.
     *
     * @param database 数据库
     * @param sqlStatement 语法解析得到的语句对象
     * @param logicTableNames 逻辑表名集合
     * @return DDL路由引擎
     */
    private static ShardingRouteEngine getDDLRouteEngine(final ShardingSphereDatabase database, final SQLStatement sqlStatement, final Collection<String> logicTableNames) {
        boolean procedureStatement = sqlStatement instanceof CreateProcedureStatement || sqlStatement instanceof AlterProcedureStatement || sqlStatement instanceof DropProcedureStatement;
        if (procedureStatement) {
            return new ShardingDatabaseBroadcastRouteEngine();
        }
        return new ShardingTableBroadcastRouteEngine(database, sqlStatement, logicTableNames);
    }
    
    /**
     * 处理 {@code getCursorRouteEngine} 时使用 {@link ShardingStandardRouteEngine}、{@link ShardingIgnoreRouteEngine}.
     *
     * @param rule 当前规则
     * @param sqlStatementContext 已绑定的语句上下文
     * @param hintValueContext 从 SQL 提取的 Hint 信息
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     * @param logicTableNames 逻辑表名集合
     * @param props 配置属性
     * @return {@code ShardingRouteEngine} 类型的结果
     */
    private static ShardingRouteEngine getCursorRouteEngine(final ShardingRule rule, final SQLStatementContext sqlStatementContext,
                                                            final HintValueContext hintValueContext, final ShardingConditions shardingConditions, final Collection<String> logicTableNames,
                                                            final ConfigurationProperties props) {
        boolean allBindingTables = logicTableNames.size() > 1 && rule.isBindingTablesUseShardingColumnsJoin(sqlStatementContext, logicTableNames);
        if (isShardingStandardQuery(rule, logicTableNames, allBindingTables)) {
            return new ShardingStandardRouteEngine(getLogicTableName(shardingConditions, logicTableNames), shardingConditions, sqlStatementContext, hintValueContext, props);
        }
        return new ShardingIgnoreRouteEngine();
    }
    
    /**
     * 取得DAL路由引擎.
     *
     * @param database 数据库
     * @param sqlStatement 语法解析得到的语句对象
     * @param connectionContext 连接级上下文
     * @param logicTableNames 逻辑表名集合
     * @return DAL路由引擎
     */
    private static ShardingRouteEngine getDALRouteEngine(final ShardingSphereDatabase database, final SQLStatement sqlStatement,
                                                         final ConnectionContext connectionContext, final Collection<String> logicTableNames) {
        if (sqlStatement.getAttributes().findAttribute(TableBroadcastRouteSQLStatementAttribute.class).isPresent()) {
            return new ShardingTableBroadcastRouteEngine(database, sqlStatement, logicTableNames);
        }
        return new ShardingUnicastRouteEngine(sqlStatement, logicTableNames, connectionContext);
    }
    
    /**
     * 取得DCL路由引擎.
     *
     * @param database 数据库
     * @param sqlStatementContext 已绑定的语句上下文
     * @param logicTableNames 逻辑表名集合
     * @return DCL路由引擎
     */
    private static ShardingRouteEngine getDCLRouteEngine(final ShardingSphereDatabase database, final SQLStatementContext sqlStatementContext, final Collection<String> logicTableNames) {
        return isDCLForSingleTable(sqlStatementContext) ? new ShardingTableBroadcastRouteEngine(database, sqlStatementContext.getSqlStatement(), logicTableNames)
                : new ShardingInstanceBroadcastRouteEngine(database.getResourceMetaData());
    }
    
    private static boolean isDCLForSingleTable(final SQLStatementContext sqlStatementContext) {
        return 1 == sqlStatementContext.getTablesContext().getSimpleTables().size()
                && !"*".equals(sqlStatementContext.getTablesContext().getSimpleTables().iterator().next().getTableName().getIdentifier().getValue());
    }
    
    /**
     * 恒假 DML 条件或无表查询采用单播路径，其余根据分片表关系选择目标引擎.
     *
     * @param rule 当前规则
     * @param sqlStatementContext 已绑定的语句上下文
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     * @param logicTableNames 逻辑表名集合
     * @param props 配置属性
     * @return DQL路由引擎
     */
    private static ShardingRouteEngine getDQLRouteEngine(final ShardingRule rule, final SQLStatementContext sqlStatementContext, final QueryContext queryContext,
                                                         final ShardingConditions shardingConditions, final Collection<String> logicTableNames, final ConfigurationProperties props) {
        Collection<String> tableNames = sqlStatementContext.getTablesContext().getTableNames();
        if (sqlStatementContext.getSqlStatement() instanceof DMLStatement && shardingConditions.isAlwaysFalse() || tableNames.isEmpty()) {
            return new ShardingUnicastRouteEngine(sqlStatementContext.getSqlStatement(), tableNames, queryContext.getConnectionContext());
        }
        return getDQLRouteEngineForShardingTable(rule, sqlStatementContext, queryContext.getHintValueContext(), shardingConditions, logicTableNames, props);
    }
    
    /**
     * 先判定绑定表的连接条件能否利用共置关系，满足标准路由条件则选择主逻辑表，否则保留多表进入复合路由.
     *
     * @param rule 当前规则
     * @param sqlStatementContext 已绑定的语句上下文
     * @param hintValueContext 从 SQL 提取的 Hint 信息
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     * @param logicTableNames 逻辑表名集合
     * @param props 配置属性
     * @return DQL路由引擎用于逻辑表的分片拓扑
     */
    private static ShardingRouteEngine getDQLRouteEngineForShardingTable(final ShardingRule rule, final SQLStatementContext sqlStatementContext, final HintValueContext hintValueContext,
                                                                         final ShardingConditions shardingConditions, final Collection<String> logicTableNames, final ConfigurationProperties props) {
        boolean allBindingTables = logicTableNames.size() > 1 && rule.isBindingTablesUseShardingColumnsJoin(sqlStatementContext, logicTableNames);
        if (isShardingStandardQuery(rule, logicTableNames, allBindingTables)) {
            return new ShardingStandardRouteEngine(getLogicTableName(shardingConditions, logicTableNames), shardingConditions, sqlStatementContext, hintValueContext, props);
        }
        // TODO config for cartesian set
        return new ShardingComplexRouteEngine(shardingConditions, sqlStatementContext, hintValueContext, props, logicTableNames);
    }
    
    /**
     * 取得SQL 中使用的逻辑表名.
     *
     * @param shardingConditions 从 SQL 和参数提取的分片条件
     * @param tableNames 参与语句的表名集合
     * @return SQL 中使用的逻辑表名
     */
    private static String getLogicTableName(final ShardingConditions shardingConditions, final Collection<String> tableNames) {
        if (shardingConditions.getConditions().isEmpty()) {
            return tableNames.iterator().next();
        }
        ShardingCondition shardingCondition = shardingConditions.getConditions().iterator().next();
        return shardingCondition.getValues().isEmpty() ? tableNames.iterator().next() : shardingCondition.getValues().iterator().next().getTableName();
    }
    
    /**
     * 由 {@link #getCursorRouteEngine} 和 {@link #getDQLRouteEngineForShardingTable} 复用该处理步骤.
     *
     * @param rule 当前规则
     * @param logicTableNames 逻辑表名集合
     * @param allBindingTables all binding tables
     * @return 条件满足时返回 true
     */
    private static boolean isShardingStandardQuery(final ShardingRule rule, final Collection<String> logicTableNames, final boolean allBindingTables) {
        return 1 == logicTableNames.size() && rule.isAllShardingTables(logicTableNames) || allBindingTables;
    }
}

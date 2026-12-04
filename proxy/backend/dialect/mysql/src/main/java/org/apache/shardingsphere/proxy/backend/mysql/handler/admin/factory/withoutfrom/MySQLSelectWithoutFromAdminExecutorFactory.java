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

package org.apache.shardingsphere.proxy.backend.mysql.handler.admin.factory.withoutfrom;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.proxy.backend.handler.admin.executor.DatabaseAdminExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.MySQLSystemVariableQueryExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.select.NoResourceShowExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.select.ShowConnectionIdExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.select.ShowCurrentDatabaseExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.select.ShowCurrentUserExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.select.ShowVersionExecutor;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.select.UnicastResourceShowExecutor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ExpressionProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;

import java.util.Collection;
import java.util.Iterator;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 从 {@link #newInstance} 可进入Proxy 后端执行的处理逻辑。
 * Select without from admin executor factory for MySQL.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MySQLSelectWithoutFromAdminExecutorFactory {
    
    private static final Pattern FUNCTION_PARENTHESES_WHITESPACE_PATTERN = Pattern.compile("\\s+\\(");
    
    /**
     * New instance of select without from admin executor factory for MySQL.
     *
     * @param selectStatementContext select statement context
     * @param sql SQL
     * @param databaseName database name
     * @param metaData meta data
     * @return created instance
     */
    public static Optional<DatabaseAdminExecutor> newInstance(final SelectStatementContext selectStatementContext, final String sql,
                                                              final String databaseName, final ShardingSphereMetaData metaData) {
        SelectStatement selectStatement = selectStatementContext.getSqlStatement();
        Optional<DatabaseAdminExecutor> result = MySQLSystemVariableQueryExecutor.tryGetSystemVariableQueryExecutor(selectStatement);
        return result.isPresent() ? result : getSelectFunctionOrVariableExecutor(selectStatement, sql, databaseName, metaData);
    }
    
    /**
     * 处理 {@code getSelectFunctionOrVariableExecutor} 时使用 {@link ShowConnectionIdExecutor}、{@link ShowVersionExecutor}.
     *
     * @param selectStatement 选择语句
     * @param sql SQL
     * @param databaseName 逻辑数据库名称
     * @param metaData 元数据
     * @return 本次调用返回的 {@code Optional<DatabaseAdminExecutor>}
     */
    private static Optional<DatabaseAdminExecutor> getSelectFunctionOrVariableExecutor(final SelectStatement selectStatement, final String sql,
                                                                                       final String databaseName, final ShardingSphereMetaData metaData) {
        if (isShowSpecialFunction(selectStatement, ShowConnectionIdExecutor.FUNCTION_NAME)) {
            return Optional.of(new ShowConnectionIdExecutor(selectStatement));
        }
        if (isShowSpecialFunction(selectStatement, ShowVersionExecutor.FUNCTION_NAME)) {
            return Optional.of(new ShowVersionExecutor(selectStatement));
        }
        if (isShowSpecialFunction(selectStatement, ShowCurrentUserExecutor.FUNCTION_NAME) || isShowSpecialFunction(selectStatement, ShowCurrentUserExecutor.FUNCTION_NAME_ALIAS)) {
            return Optional.of(new ShowCurrentUserExecutor());
        }
        if (isShowSpecialFunction(selectStatement, ShowCurrentDatabaseExecutor.FUNCTION_NAME)) {
            return Optional.of(new ShowCurrentDatabaseExecutor());
        }
        return mockExecutor(selectStatement, sql, databaseName, metaData);
    }
    
    /**
     * 为 {@link #getSelectFunctionOrVariableExecutor} 计算所需结果，返回路径使用 {@code functionName.equalsIgnoreCase(trimmedText)}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param functionName 函数名称
     * @return 条件满足时返回 true
     */
    private static boolean isShowSpecialFunction(final SelectStatement sqlStatement, final String functionName) {
        Iterator<ProjectionSegment> segmentIterator = sqlStatement.getProjections().getProjections().iterator();
        ProjectionSegment firstProjection = segmentIterator.next();
        if (segmentIterator.hasNext() || !(firstProjection instanceof ExpressionProjectionSegment)) {
            return false;
        }
        String projectionText = ((ExpressionProjectionSegment) firstProjection).getText();
        String trimmedText = FUNCTION_PARENTHESES_WHITESPACE_PATTERN.matcher(projectionText).replaceAll("(");
        return functionName.equalsIgnoreCase(trimmedText);
    }
    
    /**
     * 满足 {@code !isUseDatabase && hasMultipleProjections(sqlStatement)}时返回 {@code Optional.empty()}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param sql SQL
     * @param databaseName 逻辑数据库名称
     * @param metaData 元数据
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private static Optional<DatabaseAdminExecutor> mockExecutor(final SelectStatement sqlStatement, final String sql, final String databaseName, final ShardingSphereMetaData metaData) {
        if (isEmptyResource(metaData)) {
            return Optional.of(new NoResourceShowExecutor(sqlStatement));
        }
        boolean isUseDatabase = null != databaseName || sqlStatement.getFrom().isPresent();
        if (!isUseDatabase && hasMultipleProjections(sqlStatement)) {
            return Optional.empty();
        }
        return isUseDatabase ? Optional.empty() : Optional.of(new UnicastResourceShowExecutor(sqlStatement, sql));
    }
    
    private static boolean hasMultipleProjections(final SelectStatement sqlStatement) {
        Collection<ProjectionSegment> projections = sqlStatement.getProjections().getProjections();
        return projections.size() > 1;
    }
    
    /**
     * 判断空资源条件是否成立.
     *
     * @param metaData 元数据
     * @return 条件满足时返回 true
     */
    private static boolean isEmptyResource(final ShardingSphereMetaData metaData) {
        Collection<ShardingSphereDatabase> databases = metaData.getAllDatabases();
        return databases.isEmpty() || databases.stream().noneMatch(ShardingSphereDatabase::containsDataSource);
    }
}

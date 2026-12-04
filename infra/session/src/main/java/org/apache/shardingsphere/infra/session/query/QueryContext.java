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

package org.apache.shardingsphere.infra.session.query;

import com.google.common.base.Joiner;
import lombok.Getter;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.NoDatabaseSelectedException;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.UnknownDatabaseException;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.AllowNotUseDatabaseSQLStatementAttribute;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 一次 SQL 请求的输入边界，把语句上下文、文本、实参、Hint 和连接上下文放在一起。路由和改写从这里读取同一次执行的输入。
 * Query context.
 */
@HighFrequencyInvocation
@Getter
public final class QueryContext {
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    /** SQL.  */
    private final String sql;
    
    /** 参数列表.  */
    private final List<Object> parameters;
    
    /** 从 SQL 提取的 Hint 信息.  */
    private final HintValueContext hintValueContext;
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    private final Collection<String> usedDatabaseNames;
    
    /** 是否启用缓存.  */
    private final boolean useCache;
    
    public QueryContext(final SQLStatementContext sqlStatementContext, final String sql, final List<Object> params, final HintValueContext hintValueContext, final ConnectionContext connectionContext,
                        final ShardingSphereMetaData metaData) {
        this(sqlStatementContext, sql, params, hintValueContext, connectionContext, metaData, false);
    }
    
    /**
     * 构造时同时保存已绑定的语句上下文与SQL.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param sql SQL
     * @param params 当前调用的参数列表
     * @param hintValueContext 从 SQL 提取的 Hint 信息
     * @param connectionContext 连接级上下文
     * @param metaData 元数据
     * @param useCache 是否启用缓存
     */
    public QueryContext(final SQLStatementContext sqlStatementContext, final String sql, final List<Object> params, final HintValueContext hintValueContext, final ConnectionContext connectionContext,
                        final ShardingSphereMetaData metaData, final boolean useCache) {
        this.sqlStatementContext = sqlStatementContext;
        this.sql = sql;
        parameters = params;
        this.hintValueContext = hintValueContext;
        this.connectionContext = connectionContext;
        this.metaData = metaData;
        usedDatabaseNames = getUsedDatabaseNames(sqlStatementContext, connectionContext, metaData);
        this.useCache = useCache;
    }
    
    /**
     * 取得本次语句实际使用的逻辑数据库名称集合.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param connectionContext 连接级上下文
     * @param metaData 元数据
     * @return 本次语句实际使用的逻辑数据库名称集合
     */
    private Collection<String> getUsedDatabaseNames(final SQLStatementContext sqlStatementContext, final ConnectionContext connectionContext, final ShardingSphereMetaData metaData) {
        Collection<String> databaseNamesFromSQL = sqlStatementContext.getTablesContext().getDatabaseNames();
        return databaseNamesFromSQL.isEmpty()
                ? connectionContext.getCurrentDatabaseName().map(Collections::singletonList)
                        .orElseGet(() -> getUsedDatabaseNamesFromSQLStatementAttribute(sqlStatementContext.getSqlStatement(), metaData))
                : databaseNamesFromSQL;
    }
    
    /**
     * 为 {@link #getUsedDatabaseNames} 计算所需结果，返回路径使用 {@code Collections.emptyList()}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param metaData 元数据
     * @return 结果集合，元素类型为 {@code String}
     */
    private List<String> getUsedDatabaseNamesFromSQLStatementAttribute(final SQLStatement sqlStatement, final ShardingSphereMetaData metaData) {
        Optional<AllowNotUseDatabaseSQLStatementAttribute> attribute = sqlStatement.getAttributes().findAttribute(AllowNotUseDatabaseSQLStatementAttribute.class);
        if (attribute.isPresent() && attribute.get().isAllowNotUseDatabase()) {
            return attribute.get().findDatabaseName().map(Collections::singletonList).orElseGet(() -> findAnyDatabaseName(metaData).map(Collections::singletonList).orElse(Collections.emptyList()));
        }
        return Collections.emptyList();
    }
    
    /**
     * 为 {@link #getUsedDatabaseNamesFromSQLStatementAttribute} 计算所需结果，返回路径使用 {@code Optional.empty()}.
     *
     * @param metaData 元数据
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<String> findAnyDatabaseName(final ShardingSphereMetaData metaData) {
        for (ShardingSphereDatabase each : metaData.getAllDatabases()) {
            if (each.isComplete()) {
                return Optional.of(each.getName());
            }
        }
        return Optional.empty();
    }
    
    /**
     * 取得本次语句实际使用的逻辑数据库。
     * Get used database.
     *
     * @return 逻辑数据库 (used database)
     */
    public ShardingSphereDatabase getUsedDatabase() {
        ShardingSpherePreconditions.checkState(usedDatabaseNames.size() <= 1,
                () -> new UnsupportedSQLOperationException(String.format("Can not support multiple logic databases [%s]", Joiner.on(", ").join(usedDatabaseNames))));
        ShardingSpherePreconditions.checkState(usedDatabaseNames.size() == 1, NoDatabaseSelectedException::new);
        String databaseName = usedDatabaseNames.iterator().next();
        ShardingSphereDatabase result = metaData.getDatabase(databaseName);
        ShardingSpherePreconditions.checkState(null != result, () -> new UnknownDatabaseException(databaseName));
        return result;
    }
    
    /**
     * Get used databases.
     *
     * @return used databases
     */
    public Collection<ShardingSphereDatabase> getUsedDatabases() {
        Collection<ShardingSphereDatabase> result = new LinkedList<>();
        for (String each : usedDatabaseNames) {
            result.add(getDatabase(each));
        }
        return result;
    }
    
    /**
     * 取得数据库.
     *
     * @param databaseName 逻辑数据库名称
     * @return 逻辑数据库
     */
    private ShardingSphereDatabase getDatabase(final String databaseName) {
        ShardingSpherePreconditions.checkNotNull(databaseName, NoDatabaseSelectedException::new);
        ShardingSphereDatabase result = metaData.getDatabase(databaseName);
        ShardingSpherePreconditions.checkState(null != result, () -> new UnknownDatabaseException(databaseName));
        return result;
    }
}

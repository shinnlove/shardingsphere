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

package org.apache.shardingsphere.sharding.rewrite.token.pojo;

import lombok.Getter;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.infra.metadata.database.schema.util.IndexMetaDataUtils;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.RouteUnitAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.index.CreateIndexStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.sharding.rewrite.token.generator.impl.ShardingIndexTokenGenerator#generateSQLTokens} 构造。调用方可通过 {@link SQLToken} 的契约使用该实现。
 * Index token.
 */
public final class IndexToken extends SQLToken implements Substitutable, RouteUnitAware {
    
    /** 片段结束位置.  */
    @Getter
    private final int stopIndex;
    
    private final IdentifierValue identifier;
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    private final ShardingRule rule;
    
    private final ShardingSphereSchema schema;
    
    /**
     * 构造时同时保存片段结束位置与标识符.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param identifier 标识符
     * @param sqlStatementContext 已绑定的语句上下文
     * @param shardingRule 运行时分片规则
     * @param schema Schema
     */
    public IndexToken(final int startIndex, final int stopIndex, final IdentifierValue identifier,
                      final SQLStatementContext sqlStatementContext, final ShardingRule shardingRule, final ShardingSphereSchema schema) {
        super(startIndex);
        this.stopIndex = stopIndex;
        this.identifier = identifier;
        this.sqlStatementContext = sqlStatementContext;
        rule = shardingRule;
        this.schema = schema;
    }
    
    /**
     * 此方法实现 {@link RouteUnitAware#toString} 定义的契约.
     */
    @Override
    public String toString(final RouteUnit routeUnit) {
        String quotedIndexName = identifier.getQuoteCharacter().wrap(getIndexValue(routeUnit));
        return isGeneratedIndex() ? " " + quotedIndexName + " " : quotedIndexName;
    }
    
    private boolean isGeneratedIndex() {
        return sqlStatementContext.getSqlStatement() instanceof CreateIndexStatement && null == ((CreateIndexStatement) sqlStatementContext.getSqlStatement()).getIndex();
    }
    
    /**
     * 取得索引值.
     *
     * @param routeUnit 一个目标数据源及其表映射
     * @return 索引值
     */
    private String getIndexValue(final RouteUnit routeUnit) {
        Optional<String> logicTableName = findLogicTableNameFromMetaData(identifier.getValue());
        if (logicTableName.isPresent() && !rule.isShardingTable(logicTableName.get())) {
            return identifier.getValue();
        }
        Map<String, String> logicAndActualTables = ShardingTokenUtils.getLogicAndActualTableMap(routeUnit, sqlStatementContext, rule);
        String actualTableName = logicTableName.map(logicAndActualTables::get).orElseGet(() -> logicAndActualTables.isEmpty() ? null : logicAndActualTables.values().iterator().next());
        return IndexMetaDataUtils.getActualIndexName(identifier.getValue(), actualTableName, sqlStatementContext.getSqlStatement().getDatabaseType());
    }
    
    /**
     * 为 {@link #getIndexValue} 计算所需结果，返回路径使用 {@code Optional.empty()}.
     *
     * @param logicIndexName 逻辑索引名称
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<String> findLogicTableNameFromMetaData(final String logicIndexName) {
        for (ShardingSphereTable each : schema.getAllTables()) {
            if (each.containsIndex(logicIndexName)) {
                return Optional.of(each.getName());
            }
        }
        return Optional.empty();
    }
}

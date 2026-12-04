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
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.RouteUnitAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

/**
 * 标记原 SQL 中表标识符所在的区间。生成物理 SQL 时根据当前 RouteUnit 选择实际表名，允许同一段逻辑 SQL 面向多张物理表。
 * Sharding table token.
 */
public final class ShardingTableToken extends SQLToken implements Substitutable, RouteUnitAware {
    
    /** 片段结束位置.  */
    @Getter
    private final int stopIndex;
    
    /** 表名.  */
    private final IdentifierValue tableName;
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    /** 运行时分片规则.  */
    private final ShardingRule shardingRule;
    
    /**
     * 构造时同时保存片段结束位置与表名.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param tableSegment 表片段
     * @param sqlStatementContext 已绑定的语句上下文
     * @param shardingRule 运行时分片规则
     */
    public ShardingTableToken(final int startIndex, final int stopIndex, final IdentifierValue tableSegment, final SQLStatementContext sqlStatementContext, final ShardingRule shardingRule) {
        super(startIndex);
        this.stopIndex = stopIndex;
        tableName = tableSegment;
        this.sqlStatementContext = sqlStatementContext;
        this.shardingRule = shardingRule;
    }
    
    /**
     * 取 {@code getActualTableName} 的返回值作为本次调用结果.
     *
     * @param routeUnit 一个目标数据源及其表映射
     * @see RouteUnitAware#toString
     */
    @Override
    public String toString(final RouteUnit routeUnit) {
        return getActualTableName(routeUnit);
    }
    
    /**
     * 取得实际表名.
     *
     * @param routeUnit 一个目标数据源及其表映射
     * @return 实际表名
     */
    private String getActualTableName(final RouteUnit routeUnit) {
        String actualTableName = ShardingTokenUtils.getLogicAndActualTableMap(routeUnit, sqlStatementContext, shardingRule).get(tableName.getValue());
        actualTableName = null == actualTableName ? tableName.getValue() : actualTableName;
        return tableName.getQuoteCharacter().wrap(actualTableName);
    }
}

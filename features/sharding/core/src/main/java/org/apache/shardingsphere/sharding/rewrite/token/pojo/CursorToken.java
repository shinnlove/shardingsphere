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

import com.google.common.base.Strings;
import lombok.Getter;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.RouteUnitAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.sharding.rewrite.token.generator.impl.ShardingCursorTokenGenerator#generateSQLToken} 构造。调用方可通过 {@link SQLToken} 的契约使用该实现。
 * Cursor token.
 */
public final class CursorToken extends SQLToken implements Substitutable, RouteUnitAware {
    
    /** 片段结束位置.  */
    @Getter
    private final int stopIndex;
    
    private final IdentifierValue identifier;
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    private final ShardingRule rule;
    
    /**
     * 构造时同时保存片段结束位置与标识符.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param identifier 标识符
     * @param sqlStatementContext 已绑定的语句上下文
     * @param rule 当前规则
     */
    public CursorToken(final int startIndex, final int stopIndex, final IdentifierValue identifier, final SQLStatementContext sqlStatementContext, final ShardingRule rule) {
        super(startIndex);
        this.stopIndex = stopIndex;
        this.identifier = identifier;
        this.sqlStatementContext = sqlStatementContext;
        this.rule = rule;
    }
    
    /**
     * 此方法实现 {@link RouteUnitAware#toString} 定义的契约.
     */
    @Override
    public String toString(final RouteUnit routeUnit) {
        return identifier.getQuoteCharacter().wrap(getCursorValue(routeUnit));
    }
    
    /**
     * 上层入口见 {@link #toString}.
     *
     * @param routeUnit 一个目标数据源及其表映射
     * @return {@code String} 类型的结果
     */
    private String getCursorValue(final RouteUnit routeUnit) {
        Map<String, String> logicAndActualTables = ShardingTokenUtils.getLogicAndActualTableMap(routeUnit, sqlStatementContext, rule);
        String actualTableName = logicAndActualTables.values().stream().sorted().findFirst().orElse(null);
        return Strings.isNullOrEmpty(actualTableName) ? identifier.getValue() : identifier.getValue() + "_" + actualTableName;
    }
}

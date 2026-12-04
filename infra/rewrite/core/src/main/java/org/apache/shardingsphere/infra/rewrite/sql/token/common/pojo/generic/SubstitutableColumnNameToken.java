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

package org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ColumnProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.DerivedProjection;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.RouteUnitAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.route.context.RouteMapper;
import org.apache.shardingsphere.infra.route.context.RouteUnit;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * SQL 改写中的{@code SubstitutableColumnNameToken}，保存片段结束位置、{@code projections}、{@code quoteCharacter}。
 * Substitutable column name token.
 */
public final class SubstitutableColumnNameToken extends SQLToken implements Substitutable, RouteUnitAware {
    
    private static final String COLUMN_NAME_SPLITTER = ", ";
    
    /** 片段结束位置.  */
    @Getter
    private final int stopIndex;
    
    @Getter
    private final Collection<Projection> projections;
    
    private final QuoteCharacter quoteCharacter;
    
    @Getter
    private final DatabaseType databaseType;
    
    @Getter
    private final boolean tableShorthand;
    
    public SubstitutableColumnNameToken(final int startIndex, final int stopIndex, final Collection<Projection> projections, final DatabaseType databaseType) {
        this(startIndex, stopIndex, projections, databaseType, false);
    }
    
    /**
     * 构造时同时保存片段结束位置与数据库方言类型.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param projections projections
     * @param databaseType 数据库方言类型
     * @param tableShorthand table shorthand
     */
    public SubstitutableColumnNameToken(final int startIndex, final int stopIndex, final Collection<Projection> projections, final DatabaseType databaseType, final boolean tableShorthand) {
        super(startIndex);
        this.stopIndex = stopIndex;
        quoteCharacter = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getQuoteCharacter();
        this.projections = projections;
        this.databaseType = databaseType;
        this.tableShorthand = tableShorthand;
    }
    
    /**
     * 返回值取自 {@code toString} 的调用结果，类型为 {@code String}.
     *
     * @see RouteUnitAware#toString
     */
    @Override
    public String toString(final RouteUnit routeUnit) {
        StringBuilder result = new StringBuilder();
        appendProjections(routeUnit, result);
        return result.toString();
    }
    
    /**
     * 上层入口见 {@link #toString}.
     *
     * @param routeUnit 一个目标数据源及其表映射
     * @param result 结果
     */
    private void appendProjections(final RouteUnit routeUnit, final StringBuilder result) {
        Map<String, String> logicAndActualTables = getLogicAndActualTables(routeUnit);
        int index = 0;
        for (Projection each : projections) {
            if (index > 0) {
                result.append(COLUMN_NAME_SPLITTER);
            }
            result.append(getColumnExpression(each, logicAndActualTables));
            index++;
        }
    }
    
    /**
     * 一个目标数据源及其表映射为空时返回 {@code Collections.emptyMap()}.
     *
     * @param routeUnit 一个目标数据源及其表映射
     * @return 逻辑和实际表集合
     */
    private Map<String, String> getLogicAndActualTables(final RouteUnit routeUnit) {
        if (null == routeUnit) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new CaseInsensitiveMap<>();
        for (RouteMapper each : routeUnit.getTableMappers()) {
            result.put(each.getLogicName(), each.getActualName());
        }
        return result;
    }
    
    /**
     * 取得列表达式.
     *
     * @param projection 投影
     * @param logicActualTableNames 逻辑实际参与语句的表名集合
     * @return 列表达式
     */
    private String getColumnExpression(final Projection projection, final Map<String, String> logicActualTableNames) {
        StringBuilder builder = new StringBuilder();
        if (projection instanceof ColumnProjection) {
            appendColumnProjection((ColumnProjection) projection, logicActualTableNames, builder);
        } else if (projection instanceof DerivedProjection) {
            builder.append(projection.getExpression());
        } else {
            builder.append(quoteCharacter.wrap(projection.getColumnLabel()));
        }
        if (projection.getAlias().isPresent()) {
            builder.append(" AS ").append(getValueWithQuoteCharacters(projection.getAlias().get()));
        }
        return builder.toString();
    }
    
    /**
     * 处理 {@code appendColumnProjection} 时使用 {@link IdentifierValue}.
     *
     * @param columnProjection 列投影
     * @param logicActualTableNames 逻辑实际参与语句的表名集合
     * @param builder 构建器
     */
    private void appendColumnProjection(final ColumnProjection columnProjection, final Map<String, String> logicActualTableNames, final StringBuilder builder) {
        columnProjection.getLeftParentheses().ifPresent(optional -> builder.append("("));
        if (columnProjection.getOwner().isPresent()) {
            IdentifierValue owner = columnProjection.getOwner().get();
            String actualTableOwner = logicActualTableNames.getOrDefault(owner.getValue(), owner.getValue());
            IdentifierValue actualOwner = Objects.equals(actualTableOwner, owner.getValue()) ? owner : new IdentifierValue(actualTableOwner, owner.getQuoteCharacter());
            builder.append(getValueWithQuoteCharacters(actualOwner)).append('.');
        }
        builder.append(getValueWithQuoteCharacters(columnProjection.getName()));
        columnProjection.getRightParentheses().ifPresent(optional -> builder.append(")"));
    }
    
    /**
     * 由 {@link #getColumnExpression} 和 {@link #appendColumnProjection} 复用该处理步骤.
     *
     * @param identifierValue 标识符值
     * @return {@code String} 类型的结果
     */
    private String getValueWithQuoteCharacters(final IdentifierValue identifierValue) {
        if (QuoteCharacter.NONE == identifierValue.getQuoteCharacter()) {
            return identifierValue.getValue();
        }
        return quoteCharacter == identifierValue.getQuoteCharacter() ? identifierValue.getValueWithQuoteCharacters() : quoteCharacter.wrap(identifierValue.getValue());
    }
}

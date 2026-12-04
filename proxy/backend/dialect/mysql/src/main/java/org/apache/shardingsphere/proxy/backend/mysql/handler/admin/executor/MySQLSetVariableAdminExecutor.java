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

package org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.exception.core.exception.data.InvalidParameterValueException;
import org.apache.shardingsphere.database.exception.mysql.exception.CollationCharsetMismatchException;
import org.apache.shardingsphere.database.exception.mysql.exception.UnknownSystemVariableException;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLCharacterSets;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLConstants;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.engine.SQLBindEngine;
import org.apache.shardingsphere.infra.hint.HintValueContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.parser.rule.SQLParserRule;
import org.apache.shardingsphere.proxy.backend.connector.DatabaseProxyConnectorFactory;
import org.apache.shardingsphere.proxy.backend.handler.admin.executor.DatabaseAdminUpdateExecutor;
import org.apache.shardingsphere.proxy.backend.handler.admin.executor.variable.session.SessionVariableRecordExecutor;
import org.apache.shardingsphere.proxy.backend.handler.data.DatabaseProxyBackendHandler;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.sysvar.MySQLSystemVariable;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.sysvar.MySQLSystemVariableScope;
import org.apache.shardingsphere.proxy.backend.mysql.handler.admin.executor.variable.charset.MySQLSessionCharsetContext;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.VariableAssignSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.VariableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.VariableSegment.VariableType;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.SetStatement;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 由 {@link org.apache.shardingsphere.proxy.backend.mysql.handler.admin.MySQLAdminExecutorCreator#create} 构造。调用方可通过 {@link DatabaseAdminUpdateExecutor} 的契约使用该实现。
 * Set variable admin executor for MySQL.
 */
@RequiredArgsConstructor
public final class MySQLSetVariableAdminExecutor implements DatabaseAdminUpdateExecutor {
    
    private static final String CHARACTER_SET_CLIENT = "character_set_client";
    
    private static final String CHARACTER_SET_RESULTS = "character_set_results";
    
    private static final String CHARACTER_SET_CONNECTION = "character_set_connection";
    
    private static final String COLLATION_CONNECTION = "collation_connection";
    
    private static final Collection<String> IMPERMISSIBLE_CLIENT_CHARACTER_SETS = Arrays.asList("ucs2", "utf16", "utf16le", "utf32");
    
    private final SetStatement sqlStatement;
    
    /**
     * 可在本方法内定位到 {@link SessionVariableRecordExecutor} 的构造表达式.
     *
     * @see org.apache.shardingsphere.proxy.backend.handler.admin.executor.DatabaseAdminExecutor#execute
     */
    @Override
    public void execute(final ConnectionSession connectionSession, final ShardingSphereMetaData metaData) throws SQLException {
        List<VariableAssignSegment> sessionVariableAssigns = extractSessionVariableAssigns();
        validateSessionVariables(sessionVariableAssigns.stream().map(VariableAssignSegment::getVariable).collect(Collectors.toList()));
        boolean setNamesWithCollation = isSetNamesWithCollation(sessionVariableAssigns);
        MySQLSessionCharsetContext charsetContext = setNamesWithCollation ? MySQLSessionCharsetContext.create(MySQLConstants.DEFAULT_CHARSET) : null;
        Map<String, String> replayedSessionVariables = new LinkedHashMap<>();
        String connectionCollationReplayValue = null;
        for (int i = 0; i < sessionVariableAssigns.size(); i++) {
            VariableAssignSegment each = sessionVariableAssigns.get(i);
            String variableName = each.getVariable().getVariable();
            if (!isCharsetVariable(variableName)) {
                replayedSessionVariables.put(variableName, each.getAssignValue());
                continue;
            }
            if (null == charsetContext) {
                charsetContext = MySQLSessionCharsetContext.get(connectionSession.getAttributeMap());
            }
            charsetContext = updateCharsetContext(charsetContext, each, setNamesWithCollation && i < 4);
            if (CHARACTER_SET_CONNECTION.equalsIgnoreCase(variableName) || COLLATION_CONNECTION.equalsIgnoreCase(variableName)) {
                connectionCollationReplayValue = String.format("'%s'", charsetContext.getConnectionCollationName());
            }
        }
        if (null != charsetContext) {
            charsetContext.apply(connectionSession.getAttributeMap());
        }
        SessionVariableRecordExecutor sessionVariableRecordExecutor = new SessionVariableRecordExecutor(sqlStatement.getDatabaseType(), connectionSession);
        sessionVariableRecordExecutor.recordVariable(replayedSessionVariables);
        if (null != connectionCollationReplayValue) {
            sessionVariableRecordExecutor.recordVariable(COLLATION_CONNECTION, connectionCollationReplayValue);
        }
        executeSetGlobalVariablesIfPresent(connectionSession, metaData);
    }
    
    private List<VariableAssignSegment> extractSessionVariableAssigns() {
        return sqlStatement.getVariableAssigns().stream().filter(each -> !"global".equalsIgnoreCase(each.getVariable().getScope().orElse(""))).collect(Collectors.toList());
    }
    
    private void validateSessionVariables(final Collection<VariableSegment> variables) {
        for (VariableSegment each : variables) {
            if (VariableType.USER == each.getVariableType()) {
                continue;
            }
            MySQLSystemVariable systemVariable = MySQLSystemVariable.findSystemVariable(each.getVariable()).orElseThrow(() -> new UnknownSystemVariableException(each.getVariable()));
            systemVariable.validateSetTargetScope(MySQLSystemVariableScope.SESSION);
        }
    }
    
    /**
     * 满足 {@code variableAssigns.size() < 4}时返回 {@code false}.
     *
     * @param variableAssigns variable assigns
     * @return 条件满足时返回 true
     */
    private boolean isSetNamesWithCollation(final List<VariableAssignSegment> variableAssigns) {
        if (variableAssigns.size() < 4) {
            return false;
        }
        VariableAssignSegment first = variableAssigns.get(0);
        if (!CHARACTER_SET_CLIENT.equalsIgnoreCase(first.getVariable().getVariable())
                || !CHARACTER_SET_RESULTS.equalsIgnoreCase(variableAssigns.get(1).getVariable().getVariable())
                || !CHARACTER_SET_CONNECTION.equalsIgnoreCase(variableAssigns.get(2).getVariable().getVariable())
                || !COLLATION_CONNECTION.equalsIgnoreCase(variableAssigns.get(3).getVariable().getVariable())) {
            return false;
        }
        return variableAssigns.subList(1, 4).stream().allMatch(each -> first.getStartIndex() == each.getStartIndex() && first.getStopIndex() == each.getStopIndex());
    }
    
    /**
     * 更新字符集上下文.
     *
     * @param context 上下文
     * @param variableAssign variable assign
     * @param setNamesWithCollationAssignment set names with collation assignment
     * @return {@code MySQLSessionCharsetContext} 类型的结果
     * @throws CollationCharsetMismatchException 命中方法体中的异常分支
     */
    private MySQLSessionCharsetContext updateCharsetContext(final MySQLSessionCharsetContext context, final VariableAssignSegment variableAssign,
                                                            final boolean setNamesWithCollationAssignment) {
        String variableName = variableAssign.getVariable().getVariable().toLowerCase(Locale.ROOT);
        switch (variableName) {
            case CHARACTER_SET_CLIENT:
                return context.withClientCharacterSet(setNamesWithCollationAssignment
                        ? parseCharacterSet(variableAssign.getAssignValue())
                        : parseClientCharacterSet(variableAssign.getAssignValue()));
            case CHARACTER_SET_RESULTS:
                return updateResultCharacterSet(context, variableAssign.getAssignValue());
            case CHARACTER_SET_CONNECTION:
                return context.withConnectionCollation(parseConnectionCharacterSet(variableAssign.getAssignValue()));
            case COLLATION_CONNECTION:
                MySQLCharacterSets collation = parseCollation(variableAssign.getAssignValue());
                if (setNamesWithCollationAssignment && !context.getConnectionCharacterSetName().equals(collation.getCharacterSetName())) {
                    throw new CollationCharsetMismatchException(collation.getCollationName(), context.getConnectionCharacterSetName());
                }
                if (setNamesWithCollationAssignment) {
                    validateClientCharacterSet(context.getClientCharacterSetName());
                }
                return context.withConnectionCollation(collation);
            default:
                return context;
        }
    }
    
    /**
     * 解析客户端字符集.
     *
     * @param value 值
     * @return {@code MySQLCharacterSets} 类型的结果
     */
    private MySQLCharacterSets parseClientCharacterSet(final String value) {
        String normalizedValue = formatVariableValue(value).toLowerCase(Locale.ROOT);
        validateClientCharacterSet(normalizedValue);
        return parseCharacterSet(value);
    }
    
    /**
     * 满足 {@code IMPERMISSIBLE_CLIENT_CHARACTER_SETS.contains(characterSet)}时抛出 {@code InvalidParameterValueException}.
     *
     * @param characterSet 字符集
     * @throws InvalidParameterValueException 命中方法体中的异常分支
     */
    private void validateClientCharacterSet(final String characterSet) {
        if (IMPERMISSIBLE_CLIENT_CHARACTER_SETS.contains(characterSet)) {
            throw new InvalidParameterValueException(CHARACTER_SET_CLIENT, characterSet);
        }
    }
    
    /**
     * 更新结果字符集.
     *
     * @param context 上下文
     * @param value 值
     * @return {@code MySQLSessionCharsetContext} 类型的结果
     */
    private MySQLSessionCharsetContext updateResultCharacterSet(final MySQLSessionCharsetContext context, final String value) {
        if (isKeyword(value, "null")) {
            return context.withoutResultConversion();
        }
        String normalizedValue = formatVariableValue(value).toLowerCase(Locale.ROOT);
        return "binary".equals(normalizedValue) ? context.withBinaryResult() : context.withResultCharacterSet(parseCharacterSet(value));
    }
    
    /**
     * 解析字符集.
     *
     * @param value 值
     * @return {@code MySQLCharacterSets} 类型的结果
     */
    private MySQLCharacterSets parseCharacterSet(final String value) {
        String normalizedValue = formatVariableValue(value);
        return isKeyword(value, "default") ? MySQLConstants.DEFAULT_CHARSET : MySQLCharacterSets.findByCharacterSetName(normalizedValue);
    }
    
    /**
     * 解析连接字符集.
     *
     * @param value 值
     * @return {@code MySQLCharacterSets} 类型的结果
     */
    private MySQLCharacterSets parseConnectionCharacterSet(final String value) {
        if (isKeyword(value, "default")) {
            return parseCollation(value);
        }
        MySQLCharacterSets result = parseCharacterSet(value);
        return "utf8mb4".equals(result.getCharacterSetName())
                ? MySQLCharacterSets.findByCollationName(MySQLSystemVariable.DEFAULT_COLLATION_FOR_UTF8MB4.getDefaultValue())
                : result;
    }
    
    /**
     * 由 {@link #updateCharsetContext} 和 {@link #parseConnectionCharacterSet} 复用该处理步骤.
     *
     * @param value 值
     * @return {@code MySQLCharacterSets} 类型的结果
     */
    private MySQLCharacterSets parseCollation(final String value) {
        if (isKeyword(value, "@@collation_database")) {
            return MySQLCharacterSets.findByCollationName(MySQLSystemVariable.COLLATION_DATABASE.getDefaultValue());
        }
        String normalizedValue = formatVariableValue(value);
        return isKeyword(value, "default")
                ? MySQLCharacterSets.findByCollationName(MySQLSystemVariable.COLLATION_CONNECTION.getDefaultValue())
                : MySQLCharacterSets.findByCollationName(normalizedValue);
    }
    
    /**
     * 由 {@link #updateResultCharacterSet} 和 {@link #parseCharacterSet} 复用该处理步骤.
     *
     * @param value 值
     * @param keyword keyword
     * @return 条件满足时返回 true
     */
    private boolean isKeyword(final String value, final String keyword) {
        return keyword.equalsIgnoreCase(value.trim());
    }
    
    /**
     * 由 {@link #parseClientCharacterSet} 和 {@link #updateResultCharacterSet} 复用该处理步骤.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private String formatVariableValue(final String value) {
        return QuoteCharacter.SINGLE_QUOTE.isWrapped(value) || QuoteCharacter.QUOTE.isWrapped(value) ? value.substring(1, value.length() - 1) : value.trim();
    }
    
    private boolean isCharsetVariable(final String variableName) {
        return CHARACTER_SET_CLIENT.equalsIgnoreCase(variableName) || CHARACTER_SET_RESULTS.equalsIgnoreCase(variableName)
                || CHARACTER_SET_CONNECTION.equalsIgnoreCase(variableName) || COLLATION_CONNECTION.equalsIgnoreCase(variableName);
    }
    
    /**
     * 满足 {@code null == connectionSession.getUsedDatabaseName()}时提前结束本次处理.
     *
     * @param connectionSession 客户端连接会话
     * @param metaData 元数据
     * @throws SQLException 处理过程中抛出此异常
     */
    private void executeSetGlobalVariablesIfPresent(final ConnectionSession connectionSession, final ShardingSphereMetaData metaData) throws SQLException {
        if (null == connectionSession.getUsedDatabaseName()) {
            return;
        }
        String concatenatedGlobalVariables = extractGlobalVariables().entrySet().stream().map(entry -> String.format("@@GLOBAL.%s = %s", entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(", "));
        if (concatenatedGlobalVariables.isEmpty()) {
            return;
        }
        String sql = "SET " + concatenatedGlobalVariables;
        SQLParserRule sqlParserRule = metaData.getGlobalRuleMetaData().getSingleRule(SQLParserRule.class);
        SQLStatement sqlStatement = sqlParserRule.getSQLParserEngine(this.sqlStatement.getDatabaseType()).parse(sql, false);
        SQLStatementContext sqlStatementContext = new SQLBindEngine(metaData,
                connectionSession.getCurrentDatabaseName(), new HintValueContext()).bind(sqlStatement);
        DatabaseProxyBackendHandler databaseProxyBackendHandler = DatabaseProxyConnectorFactory.newInstance(
                new QueryContext(sqlStatementContext, sql, Collections.emptyList(), new HintValueContext(), connectionSession.getConnectionContext(), metaData),
                connectionSession.getDatabaseConnectionManager(), false);
        try {
            databaseProxyBackendHandler.execute();
        } finally {
            databaseProxyBackendHandler.close();
        }
    }
    
    private Map<String, String> extractGlobalVariables() {
        return sqlStatement.getVariableAssigns().stream().filter(each -> "global".equalsIgnoreCase(each.getVariable().getScope().orElse("")))
                .collect(Collectors.toMap(each -> each.getVariable().getVariable(), VariableAssignSegment::getAssignValue, (oldValue, newValue) -> newValue, LinkedHashMap::new));
    }
}

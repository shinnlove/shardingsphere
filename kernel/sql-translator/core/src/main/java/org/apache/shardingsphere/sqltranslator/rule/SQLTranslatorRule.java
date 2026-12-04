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

package org.apache.shardingsphere.sqltranslator.rule;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.rule.scope.GlobalRule;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.sqltranslator.config.SQLTranslatorRuleConfiguration;
import org.apache.shardingsphere.sqltranslator.constant.SQLTranslatorOrder;
import org.apache.shardingsphere.sqltranslator.context.SQLTranslatorContext;
import org.apache.shardingsphere.sqltranslator.exception.SQLTranslationException;
import org.apache.shardingsphere.sqltranslator.spi.SQLTranslator;

import java.util.List;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.sqltranslator.rule.builder.SQLTranslatorRuleBuilder#build} 构造。调用方可通过 {@link GlobalRule} 的契约使用该实现。
 * SQL translator rule.
 */
public final class SQLTranslatorRule implements GlobalRule {
    
    @Getter
    private final SQLTranslatorRuleConfiguration configuration;
    
    private final SQLTranslator translator;
    
    private final boolean useOriginalSQLWhenTranslatingFailed;
    
    /**
     * 由 {@code ruleConfig.isUseOriginalSQLWhenTranslatingFailed()} 初始化 {@code useOriginalSQLWhenTranslatingFailed}.
     *
     * @param ruleConfig 规则配置
     */
    public SQLTranslatorRule(final SQLTranslatorRuleConfiguration ruleConfig) {
        configuration = ruleConfig;
        translator = TypedSPILoader.findService(SQLTranslator.class, ruleConfig.getType(), ruleConfig.getProps()).orElse(null);
        useOriginalSQLWhenTranslatingFailed = ruleConfig.isUseOriginalSQLWhenTranslatingFailed();
    }
    
    /**
     * {@code translator}为空时返回 {@code Optional.empty()}。
     * Translate SQL.
     *
     * @param sql SQL (to be translated SQL)
     * @param parameters 参数列表 (to be translated parameters)
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @param storageType 存储类型 (storage type)
     * @param database 数据库 (database)
     * @param globalRuleMetaData 全局规则元数据 (global rule meta data)
     * @return translated SQL context
     */
    public Optional<SQLTranslatorContext> translate(final String sql, final List<Object> parameters, final QueryContext queryContext,
                                                    final DatabaseType storageType, final ShardingSphereDatabase database, final RuleMetaData globalRuleMetaData) {
        if (null == translator) {
            return Optional.empty();
        }
        DatabaseType sqlParserType = queryContext.getSqlStatementContext().getSqlStatement().getDatabaseType();
        if (sqlParserType.equals(storageType) || null == storageType) {
            return Optional.empty();
        }
        try {
            return Optional.of(translator.translate(sql, parameters, queryContext, storageType, database, globalRuleMetaData));
        } catch (final SQLTranslationException ex) {
            if (useOriginalSQLWhenTranslatingFailed) {
                return Optional.empty();
            }
            throw ex;
        }
    }
    
    /**
     * 排序值为 {@code SQLTranslatorOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.rule.ShardingSphereRule#getOrder
     */
    @Override
    public int getOrder() {
        return SQLTranslatorOrder.ORDER;
    }
}

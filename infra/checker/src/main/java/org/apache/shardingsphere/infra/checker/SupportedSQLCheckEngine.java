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

package org.apache.shardingsphere.infra.checker;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;

import java.util.Collection;
import java.util.Map.Entry;

/**
 * 从 {@link #checkSQL} 可进入该类型的处理逻辑。
 * Supported SQL check engine.
 */
@HighFrequencyInvocation
public final class SupportedSQLCheckEngine {
    
    /**
     * 检查SQL。
     * Check SQL.
     *
     * @param rules 本次处理的规则集合 (rules)
     * @param sqlStatementContext 已绑定的语句上下文 (to be checked SQL statement context)
     * @param database 数据库 (database)
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void checkSQL(final Collection<ShardingSphereRule> rules, final SQLStatementContext sqlStatementContext, final ShardingSphereDatabase database) {
        ShardingSphereSchema currentSchema = getCurrentSchema(sqlStatementContext, database);
        for (Entry<ShardingSphereRule, SupportedSQLCheckersBuilder> entry : OrderedSPILoader.getServices(SupportedSQLCheckersBuilder.class, rules).entrySet()) {
            Collection<SupportedSQLChecker> checkers = entry.getValue().getSupportedSQLCheckers();
            for (SupportedSQLChecker each : checkers) {
                if (each.isCheck(sqlStatementContext)) {
                    each.check(entry.getKey(), database, currentSchema, sqlStatementContext);
                }
            }
        }
    }
    
    /**
     * 取得当前Schema.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @param database 数据库
     * @return 当前Schema
     */
    private ShardingSphereSchema getCurrentSchema(final SQLStatementContext sqlStatementContext, final ShardingSphereDatabase database) {
        ShardingSphereSchema defaultSchema = database.findDefaultSchema().orElse(null);
        return sqlStatementContext.getTablesContext().getIdentifierSchemaName().map(database::getSchema).orElse(defaultSchema);
    }
}

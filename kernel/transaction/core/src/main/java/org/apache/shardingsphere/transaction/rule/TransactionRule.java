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

package org.apache.shardingsphere.transaction.rule;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.attribute.RuleAttributes;
import org.apache.shardingsphere.infra.rule.scope.GlobalRule;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.transaction.ConnectionTransaction;
import org.apache.shardingsphere.transaction.ShardingSphereTransactionManagerEngine;
import org.apache.shardingsphere.transaction.api.TransactionType;
import org.apache.shardingsphere.transaction.config.TransactionRuleConfiguration;
import org.apache.shardingsphere.transaction.constant.TransactionOrder;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 由 {@link org.apache.shardingsphere.transaction.rule.builder.TransactionRuleBuilder#build} 构造。调用方可通过 {@link GlobalRule} 的契约使用该实现。
 * Transaction rule.
 */
@Getter
@Slf4j
public final class TransactionRule implements GlobalRule, AutoCloseable {
    
    private final TransactionRuleConfiguration configuration;
    
    private final TransactionType defaultType;
    
    private final String providerType;
    
    /** 配置属性.  */
    private final Properties props;
    
    @Getter(AccessLevel.NONE)
    private final AtomicReference<ShardingSphereTransactionManagerEngine> resource;
    
    private final RuleAttributes attributes;
    
    /**
     * 初始化 {@code resource}，由 {@code AtomicReference<>} 承担该对象内的相应职责.
     *
     * @param ruleConfig 规则配置
     * @param databases 数据库集合
     */
    public TransactionRule(final TransactionRuleConfiguration ruleConfig, final Collection<ShardingSphereDatabase> databases) {
        configuration = ruleConfig;
        defaultType = TransactionType.valueOf(ruleConfig.getDefaultType().toUpperCase());
        providerType = ruleConfig.getProviderType();
        props = ruleConfig.getProps();
        resource = new AtomicReference<>(createTransactionManagerEngine(databases));
        attributes = new RuleAttributes();
    }
    
    /**
     * {@code databases}为空时返回 {@code result}.
     *
     * @param databases 数据库集合
     * @return 结果
     */
    private synchronized ShardingSphereTransactionManagerEngine createTransactionManagerEngine(final Collection<ShardingSphereDatabase> databases) {
        ShardingSphereTransactionManagerEngine result = new ShardingSphereTransactionManagerEngine(defaultType);
        if (databases.isEmpty()) {
            return result;
        }
        Map<String, DatabaseType> databaseTypes = new LinkedHashMap<>(databases.size(), 1F);
        Map<String, DataSource> dataSourceMap = new LinkedHashMap<>(databases.size(), 1F);
        for (ShardingSphereDatabase each : databases) {
            each.getResourceMetaData().getStorageUnits().forEach((key, value) -> {
                databaseTypes.put(each.getName() + "." + key, value.getStorageType());
                dataSourceMap.put(each.getName() + "." + key, value.getDataSource());
            });
        }
        result.init(databaseTypes, dataSourceMap, providerType);
        return result;
    }
    
    /**
     * 取 {@code resource.get} 的返回值作为本次调用结果。
     * Get resource.
     *
     * @return got resource
     */
    public ShardingSphereTransactionManagerEngine getResource() {
        return resource.get();
    }
    
    /**
     * 满足 {@code !isAutoCommit}时返回 {@code false}。
     * Judge whether to implicit commit transaction.
     *
     * @param sqlStatement 语法解析得到的语句对象 (sql statement)
     * @param multiExecutionUnits is multiple execution units
     * @param connectionTransaction 连接事务 (connection transaction)
     * @param isAutoCommit is auto commit
     * @return is implicit commit transaction or not
     */
    public boolean isImplicitCommitTransaction(final SQLStatement sqlStatement, final boolean multiExecutionUnits, final ConnectionTransaction connectionTransaction, final boolean isAutoCommit) {
        if (!isAutoCommit) {
            return false;
        }
        if (!TransactionType.isDistributedTransaction(defaultType) || connectionTransaction.isInDistributedTransaction()) {
            return false;
        }
        return isWriteDMLStatement(sqlStatement) && multiExecutionUnits;
    }
    
    /**
     * 以 {@code sqlStatement instanceof DMLStatement && !(sqlStatement instanceof SelectStatement)} 的结果判断当前条件.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isWriteDMLStatement(final SQLStatement sqlStatement) {
        return sqlStatement instanceof DMLStatement && !(sqlStatement instanceof SelectStatement);
    }
    
    /**
     * 满足 {@code GlobalRuleChangedType.DATABASE_CHANGED != changedType}时提前结束本次处理.
     *
     * @see GlobalRule#refresh
     */
    @Override
    public void refresh(final Collection<ShardingSphereDatabase> databases, final GlobalRuleChangedType changedType) {
        if (GlobalRuleChangedType.DATABASE_CHANGED != changedType) {
            return;
        }
        ShardingSphereTransactionManagerEngine previousEngine = resource.get();
        close(previousEngine);
        resource.set(createTransactionManagerEngine(databases));
    }
    
    /**
     * 关闭本对象所管理的底层资源.
     */
    @Override
    public void close() {
        // TODO Consider shutting down the transaction manager gracefully
        ShardingSphereTransactionManagerEngine engine = resource.get();
        if (null != engine) {
            resource.set(null);
            close(engine);
        }
    }
    
    /**
     * 关闭本对象所管理的底层资源.
     *
     * @param engine 执行引擎
     */
    private void close(final ShardingSphereTransactionManagerEngine engine) {
        try {
            engine.close();
            // CHECKSTYLE:OFF
        } catch (final RuntimeException ex) {
            // CHECKSTYLE:ON
            log.error("Close transaction engine failed.", ex);
        }
    }
    
    /**
     * 排序值为 {@code TransactionOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.rule.ShardingSphereRule#getOrder
     */
    @Override
    public int getOrder() {
        return TransactionOrder.ORDER;
    }
}

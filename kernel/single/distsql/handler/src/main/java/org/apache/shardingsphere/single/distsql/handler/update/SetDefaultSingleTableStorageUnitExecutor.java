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

package org.apache.shardingsphere.single.distsql.handler.update;

import com.google.common.base.Strings;
import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.type.DatabaseRuleAlterExecutor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.MissingRequiredStorageUnitsException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.attribute.datasource.DataSourceMapperRuleAttribute;
import org.apache.shardingsphere.single.config.SingleRuleConfiguration;
import org.apache.shardingsphere.single.distsql.statement.rdl.SetDefaultSingleTableStorageUnitStatement;
import org.apache.shardingsphere.single.rule.SingleRule;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.stream.Collectors;

/**
 * 执行与 {@link SetDefaultSingleTableStorageUnitStatement} 对应的 DistSQL 更新操作。通过 {@link org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor} 的 SPI
 * 描述文件注册。
 * Set default single table storage unit executor.
 */
@Setter
public final class SetDefaultSingleTableStorageUnitExecutor implements DatabaseRuleAlterExecutor<SetDefaultSingleTableStorageUnitStatement, SingleRule, SingleRuleConfiguration> {
    
    private ShardingSphereDatabase database;
    
    private SingleRule rule;
    
    /**
     * 执行更新前的规则约束检查.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#checkBeforeUpdate
     */
    @Override
    public void checkBeforeUpdate(final SetDefaultSingleTableStorageUnitStatement sqlStatement) {
        checkDefaultStorageUnitExist(sqlStatement);
    }
    
    /**
     * 校验失败的分支使用 {@code MissingRequiredStorageUnitsException} 说明失败原因.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void checkDefaultStorageUnitExist(final SetDefaultSingleTableStorageUnitStatement sqlStatement) {
        if (!Strings.isNullOrEmpty(sqlStatement.getDefaultStorageUnit())) {
            ShardingSpherePreconditions.checkContains(getAllStorageUnitNames(), sqlStatement.getDefaultStorageUnit(),
                    () -> new MissingRequiredStorageUnitsException(database.getName(), Collections.singleton(sqlStatement.getDefaultStorageUnit())));
        }
    }
    
    /**
     * 上层入口见 {@link #checkDefaultStorageUnitExist}.
     *
     * @return 结果
     */
    private Collection<String> getAllStorageUnitNames() {
        Collection<String> result = new HashSet<>(database.getResourceMetaData().getStorageUnits().keySet());
        result.addAll(
                database.getRuleMetaData().getAttributes(DataSourceMapperRuleAttribute.class).stream().flatMap(each -> each.getDataSourceMapper().keySet().stream()).collect(Collectors.toSet()));
        return result;
    }
    
    /**
     * 收集这条管理语句要求变更的规则配置.
     *
     * @see DatabaseRuleAlterExecutor#buildToBeAlteredRuleConfiguration
     */
    @Override
    public SingleRuleConfiguration buildToBeAlteredRuleConfiguration(final SetDefaultSingleTableStorageUnitStatement sqlStatement) {
        return new SingleRuleConfiguration(new LinkedList<>(), sqlStatement.getDefaultStorageUnit());
    }
    
    /**
     * 计算该管理语句要求移除的规则配置.
     *
     * @see DatabaseRuleAlterExecutor#buildToBeDroppedRuleConfiguration
     */
    @Override
    public SingleRuleConfiguration buildToBeDroppedRuleConfiguration(final SingleRuleConfiguration toBeAlteredRuleConfig) {
        return toBeAlteredRuleConfig.getDefaultDataSource().isPresent() ? null : new SingleRuleConfiguration(new LinkedList<>(), rule.getConfiguration().getDefaultDataSource().orElse(null));
    }
    
    /**
     * 适用的规则类型为 {@code SingleRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<SingleRule> getRuleClass() {
        return SingleRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code SetDefaultSingleTableStorageUnitStatement.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#getType
     */
    @Override
    public Class<SetDefaultSingleTableStorageUnitStatement> getType() {
        return SetDefaultSingleTableStorageUnitStatement.class;
    }
}

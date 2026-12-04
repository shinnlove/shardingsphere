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

package org.apache.shardingsphere.mask.distsql.handler.update;

import com.cedarsoftware.util.CaseInsensitiveSet;
import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.type.DatabaseRuleCreateExecutor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.rule.DuplicateRuleException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.mask.config.MaskRuleConfiguration;
import org.apache.shardingsphere.mask.config.rule.MaskTableRuleConfiguration;
import org.apache.shardingsphere.mask.distsql.handler.converter.MaskRuleStatementConverter;
import org.apache.shardingsphere.mask.distsql.segment.MaskColumnSegment;
import org.apache.shardingsphere.mask.distsql.segment.MaskRuleSegment;
import org.apache.shardingsphere.mask.distsql.statement.CreateMaskRuleStatement;
import org.apache.shardingsphere.mask.rule.MaskRule;
import org.apache.shardingsphere.mask.spi.MaskAlgorithm;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.stream.Collectors;

/**
 * 执行与 {@link CreateMaskRuleStatement} 对应的 DistSQL 更新操作。通过 {@link org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor} 的 SPI 描述文件注册。
 * Create mask rule executor.
 */
@Setter
public final class CreateMaskRuleExecutor implements DatabaseRuleCreateExecutor<CreateMaskRuleStatement, MaskRule, MaskRuleConfiguration> {
    
    private ShardingSphereDatabase database;
    
    private MaskRule rule;
    
    private boolean ifNotExists;
    
    /**
     * 执行更新前的规则约束检查.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#checkBeforeUpdate
     */
    @Override
    public void checkBeforeUpdate(final CreateMaskRuleStatement sqlStatement) {
        ifNotExists = sqlStatement.isIfNotExists();
        if (!ifNotExists) {
            checkDuplicatedRuleNames(sqlStatement);
        }
        checkAlgorithms(sqlStatement);
    }
    
    /**
     * 校验失败的分支使用 {@code DuplicateRuleException} 说明失败原因.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void checkDuplicatedRuleNames(final CreateMaskRuleStatement sqlStatement) {
        Collection<String> duplicatedRuleNames = getDuplicatedRuleNames(sqlStatement);
        ShardingSpherePreconditions.checkMustEmpty(duplicatedRuleNames, () -> new DuplicateRuleException("mask", database.getName(), duplicatedRuleNames));
    }
    
    /**
     * 当前规则为空时返回 {@code Collections.emptyList()}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 结果集合，元素类型为 {@code String}
     */
    private Collection<String> getDuplicatedRuleNames(final CreateMaskRuleStatement sqlStatement) {
        if (null == rule) {
            return Collections.emptyList();
        }
        Collection<String> currentRuleNames = rule.getConfiguration().getTables().stream().map(MaskTableRuleConfiguration::getName).collect(Collectors.toCollection(CaseInsensitiveSet::new));
        return sqlStatement.getRules().stream().map(MaskRuleSegment::getTableName).filter(currentRuleNames::contains).collect(Collectors.toList());
    }
    
    /**
     * 检查算法集合.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void checkAlgorithms(final CreateMaskRuleStatement sqlStatement) {
        Collection<MaskColumnSegment> columns = new LinkedList<>();
        sqlStatement.getRules().forEach(each -> columns.addAll(each.getColumns()));
        columns.forEach(each -> TypedSPILoader.checkService(MaskAlgorithm.class, each.getAlgorithm().getName(), each.getAlgorithm().getProps()));
    }
    
    /**
     * 此方法实现 {@link DatabaseRuleCreateExecutor#buildToBeCreatedRuleConfiguration} 定义的契约.
     */
    @Override
    public MaskRuleConfiguration buildToBeCreatedRuleConfiguration(final CreateMaskRuleStatement sqlStatement) {
        return MaskRuleStatementConverter.convert(getToBeCreatedRuleSegments(sqlStatement));
    }
    
    /**
     * 上层入口见 {@link #buildToBeCreatedRuleConfiguration}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 结果集合，元素类型为 {@code MaskRuleSegment}
     */
    private Collection<MaskRuleSegment> getToBeCreatedRuleSegments(final CreateMaskRuleStatement sqlStatement) {
        if (!ifNotExists) {
            return sqlStatement.getRules();
        }
        Collection<String> duplicatedRuleNames = getDuplicatedRuleNames(sqlStatement);
        return sqlStatement.getRules().stream().filter(each -> !duplicatedRuleNames.contains(each.getTableName())).collect(Collectors.toList());
    }
    
    /**
     * 适用的规则类型为 {@code MaskRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<MaskRule> getRuleClass() {
        return MaskRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code CreateMaskRuleStatement.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#getType
     */
    @Override
    public Class<CreateMaskRuleStatement> getType() {
        return CreateMaskRuleStatement.class;
    }
}

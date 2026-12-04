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

package org.apache.shardingsphere.single.config;

import com.cedarsoftware.util.CaseInsensitiveSet;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.infra.config.rule.function.EnhancedRuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.scope.DatabaseRuleConfiguration;
import org.apache.shardingsphere.infra.datanode.DataNode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 单表规则中的{@code SingleRuleConfiguration}，保存{@code tables}、{@code defaultDataSource}。
 * Single rule configuration.
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
public final class SingleRuleConfiguration implements DatabaseRuleConfiguration, EnhancedRuleConfiguration {
    
    @Getter
    @NotNull
    private Collection<@NotBlank String> tables = new LinkedList<>();
    
    private String defaultDataSource;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get default data source.
     *
     * @return default data source
     */
    public Optional<String> getDefaultDataSource() {
        return Optional.ofNullable(defaultDataSource);
    }
    
    /**
     * 取得逻辑表名集合.
     *
     * @see org.apache.shardingsphere.infra.config.rule.RuleConfiguration#getLogicTableNames
     */
    @Override
    public Collection<String> getLogicTableNames() {
        Collection<DataNode> dataNodes = tables.stream().map(DataNode::new).collect(Collectors.toList());
        return new CaseInsensitiveSet<>(dataNodes.stream().map(DataNode::getTableName).collect(Collectors.toList()));
    }
}

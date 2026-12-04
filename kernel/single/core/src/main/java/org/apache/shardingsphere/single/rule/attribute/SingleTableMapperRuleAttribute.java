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

package org.apache.shardingsphere.single.rule.attribute;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.attribute.table.TableMapperRuleAttribute;

import java.util.Collection;
import java.util.Collections;

/**
 * 单表规则中的{@code SingleTableMapperRuleAttribute}，保存{@code logicalTableNames}。
 * Single table mapper rule attribute.
 */
public final class SingleTableMapperRuleAttribute implements TableMapperRuleAttribute {
    
    private final Collection<String> logicalTableNames;
    
    /**
     * 由 {@code createLogicalTableNames(singleTableDataNodes)} 初始化 {@code logicalTableNames}.
     *
     * @param singleTableDataNodes single table data nodes
     */
    public SingleTableMapperRuleAttribute(final Collection<Collection<DataNode>> singleTableDataNodes) {
        logicalTableNames = createLogicalTableNames(singleTableDataNodes);
    }
    
    /**
     * 创建逻辑参与语句的表名集合.
     *
     * @param singleTableDataNodes single table data nodes
     * @return 结果
     */
    private Collection<String> createLogicalTableNames(final Collection<Collection<DataNode>> singleTableDataNodes) {
        Collection<String> result = new CaseInsensitiveSet<>(singleTableDataNodes.size(), 1F);
        singleTableDataNodes.forEach(each -> result.add(each.iterator().next().getTableName()));
        return result;
    }
    
    /**
     * 返回逻辑参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getLogicTableNames
     */
    @Override
    public Collection<String> getLogicTableNames() {
        return logicalTableNames;
    }
    
    /**
     * 取 {@code Collections.emptySet} 的返回值作为本次调用结果.
     *
     * @see TableMapperRuleAttribute#getDistributedTableNames
     */
    @Override
    public Collection<String> getDistributedTableNames() {
        return Collections.emptySet();
    }
    
    /**
     * 取 {@code Collections.emptySet} 的返回值作为本次调用结果.
     *
     * @see TableMapperRuleAttribute#getEnhancedTableNames
     */
    @Override
    public Collection<String> getEnhancedTableNames() {
        return Collections.emptySet();
    }
}

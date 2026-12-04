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

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.rule.attribute.exportable.ExportableRuleAttribute;
import org.apache.shardingsphere.infra.rule.attribute.exportable.constant.ExportableConstants;

import java.util.Collections;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.single.rule.SingleRule#createAttributes} 构造。调用方可通过 {@link ExportableRuleAttribute} 的契约使用该实现。
 * Single exportable rule attribute.
 */
@RequiredArgsConstructor
public final class SingleExportableRuleAttribute implements ExportableRuleAttribute {
    
    private final SingleTableMapperRuleAttribute tableMapperRuleAttribute;
    
    /**
     * 此方法实现 {@link ExportableRuleAttribute#getExportData} 定义的契约.
     */
    @Override
    public Map<String, Object> getExportData() {
        return Collections.singletonMap(ExportableConstants.EXPORT_SINGLE_TABLES, tableMapperRuleAttribute.getLogicTableNames());
    }
}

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

package org.apache.shardingsphere.infra.metadata.database.schema.reviser.schema;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.metadata.data.model.IndexMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.data.model.SchemaMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.data.model.TableMetaData;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereIndex;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.infra.metadata.database.schema.reviser.MetaDataReviseEntry;
import org.apache.shardingsphere.infra.metadata.database.schema.reviser.table.TableMetaDataReviseEngine;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;

import java.util.Collection;
import java.util.Collections;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 由 {@link org.apache.shardingsphere.infra.metadata.database.schema.reviser.MetaDataReviseEngine#revise} 构造。
 * Schema meta data revise engine.
 */
@RequiredArgsConstructor
public final class SchemaMetaDataReviseEngine {
    
    private final Collection<ShardingSphereRule> rules;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    private final Collection<ShardingSphereSchema> revisionCandidateSchemas;
    
    /**
     * Revise schema meta data.
     *
     * @param originalMetaData original schema meta data
     * @return revised schema meta data
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public SchemaMetaData revise(final SchemaMetaData originalMetaData) {
        SchemaMetaData result = originalMetaData;
        for (Entry<ShardingSphereRule, MetaDataReviseEntry> entry : OrderedSPILoader.getServices(MetaDataReviseEntry.class, rules).entrySet()) {
            result = revise(result, entry.getKey(), entry.getValue());
        }
        return result;
    }
    
    /**
     * 处理 {@code revise} 时使用 {@link TableMetaDataReviseEngine}、{@link SchemaMetaData}.
     *
     * @param originalMetaData 原始元数据
     * @param rule 当前规则
     * @param reviseEntry revise entry
     * @param <T> 此调用使用的类型参数
     * @return {@code SchemaMetaData} 类型的结果
     */
    private <T extends ShardingSphereRule> SchemaMetaData revise(final SchemaMetaData originalMetaData, final T rule, final MetaDataReviseEntry<T> reviseEntry) {
        TableMetaDataReviseEngine<T> tableMetaDataReviseEngine = new TableMetaDataReviseEngine<>(rule, reviseEntry);
        Collection<TableMetaData> revisionCandidateTableMetaDataList = createRevisionCandidateTableMetaDataList(originalMetaData);
        Optional<? extends SchemaTableAggregationReviser<T>> aggregationReviser = reviseEntry.getSchemaTableAggregationReviser(props);
        if (!aggregationReviser.isPresent()) {
            return new SchemaMetaData(originalMetaData.getName(), originalMetaData.getTables().stream()
                    .map(each -> tableMetaDataReviseEngine.revise(each, originalMetaData.getTables(), revisionCandidateTableMetaDataList)).collect(Collectors.toList()));
        }
        for (TableMetaData each : originalMetaData.getTables()) {
            aggregationReviser.get().add(tableMetaDataReviseEngine.revise(each, originalMetaData.getTables(), revisionCandidateTableMetaDataList));
        }
        return new SchemaMetaData(originalMetaData.getName(), aggregationReviser.get().aggregate(rule));
    }
    
    private Collection<TableMetaData> createRevisionCandidateTableMetaDataList(final SchemaMetaData originalMetaData) {
        return revisionCandidateSchemas.stream().filter(each -> each.getName().equalsIgnoreCase(originalMetaData.getName()))
                .flatMap(each -> each.getAllTables().stream()).map(SchemaMetaDataReviseEngine::convertToTableMetaData).collect(Collectors.toList());
    }
    
    /**
     * 创建 {@link TableMetaData} 作为返回值.
     *
     * @param table 表
     * @return {@code TableMetaData} 类型的结果
     */
    private static TableMetaData convertToTableMetaData(final ShardingSphereTable table) {
        return new TableMetaData(table.getName(), Collections.emptyList(), convertToIndexMetaData(table.getAllIndexes()), Collections.emptyList(), table.getType());
    }
    
    /**
     * 转换到索引元数据.
     *
     * @param indexes 索引集合
     * @return 结果集合，元素类型为 {@code IndexMetaData}
     */
    private static Collection<IndexMetaData> convertToIndexMetaData(final Collection<ShardingSphereIndex> indexes) {
        return indexes.stream().map(each -> {
            IndexMetaData result = new IndexMetaData(each.getName(), each.getColumns());
            result.setUnique(each.isUnique());
            return result;
        }).collect(Collectors.toList());
    }
}

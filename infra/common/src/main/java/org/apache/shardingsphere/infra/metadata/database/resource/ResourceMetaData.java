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

package org.apache.shardingsphere.infra.metadata.database.resource;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.jdbcurl.judger.DatabaseInstanceJudgeEngine;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionProperties;
import org.apache.shardingsphere.infra.datasource.pool.props.creator.DataSourcePoolPropertiesCreator;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.metadata.database.resource.node.StorageNode;
import org.apache.shardingsphere.infra.metadata.database.resource.node.StorageNodeAggregator;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

/**
 * 由 {@link org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabaseFactory#createWithRevisionCandidateSchemas} 构造。
 * Resource meta data.
 */
@RequiredArgsConstructor
@Getter
public final class ResourceMetaData {
    
    private final Map<StorageNode, DataSource> dataSources;
    
    private final Map<String, StorageUnit> storageUnits;
    
    /**
     * 由 {@code StorageNodeAggregator.aggregateDataSources(dataSources)} 初始化 {@code dataSources}.
     *
     * @param dataSources 数据源集合
     */
    public ResourceMetaData(final Map<String, DataSource> dataSources) {
        this.dataSources = StorageNodeAggregator.aggregateDataSources(dataSources);
        Map<String, StorageNode> storageUnitNodeMap = dataSources.keySet().stream()
                .collect(Collectors.toMap(each -> each, StorageNode::new, (oldValue, currentValue) -> oldValue, LinkedHashMap::new));
        Map<String, DataSourcePoolProperties> dataSourcePoolPropsMap = dataSources.entrySet().stream().collect(
                Collectors.toMap(Entry::getKey, entry -> DataSourcePoolPropertiesCreator.create(entry.getValue()), (oldValue, currentValue) -> oldValue, LinkedHashMap::new));
        storageUnits = createStorageUnits(storageUnitNodeMap, dataSourcePoolPropsMap, dataSources);
    }
    
    /**
     * 创建存储单元集合.
     *
     * @param storageUnitNodeMap 存储单元节点映射
     * @param dataSourcePoolPropsMap 按名称索引的连接池属性
     * @param dataSources 数据源集合
     * @return 按键组织的结果映射
     */
    private Map<String, StorageUnit> createStorageUnits(final Map<String, StorageNode> storageUnitNodeMap,
                                                        final Map<String, DataSourcePoolProperties> dataSourcePoolPropsMap, final Map<String, DataSource> dataSources) {
        return storageUnitNodeMap.entrySet().stream().collect(Collectors.toMap(Entry::getKey,
                entry -> new StorageUnit(entry.getValue(), dataSourcePoolPropsMap.get(entry.getKey()), dataSources.get(entry.getValue().getName())),
                (oldValue, currentValue) -> oldValue, CaseInsensitiveMap::new));
    }
    
    /**
     * Get all instance data source names.
     *
     * @return instance data source names
     */
    public Collection<String> getAllInstanceDataSourceNames() {
        Collection<String> result = new LinkedList<>();
        for (String each : storageUnits.keySet()) {
            if (!isExisted(each, result)) {
                result.add(each);
            }
        }
        return result;
    }
    
    /**
     * 处理 {@code isExisted} 时使用 {@link DatabaseInstanceJudgeEngine}.
     *
     * @param dataSourceName 数据源名称
     * @param existedDataSourceNames existed data source names
     * @return 条件满足时返回 true
     */
    private boolean isExisted(final String dataSourceName, final Collection<String> existedDataSourceNames) {
        DatabaseInstanceJudgeEngine judgeEngine = new DatabaseInstanceJudgeEngine(storageUnits.get(dataSourceName).getStorageType());
        ConnectionProperties connectionProps = storageUnits.get(dataSourceName).getConnectionProperties();
        return existedDataSourceNames.stream().anyMatch(each -> judgeEngine.isInSameDatabaseInstance(connectionProps, storageUnits.get(each).getConnectionProperties()));
    }
    
    /**
     * Get not existed resource name.
     *
     * @param resourceNames resource names to be judged
     * @return not existed resource names
     */
    public Collection<String> getNotExistedDataSources(final Collection<String> resourceNames) {
        return resourceNames.stream().filter(each -> !storageUnits.containsKey(each)).collect(Collectors.toSet());
    }
    
    /**
     * 取得按名称索引的数据源。
     * Get data source map.
     *
     * @return data source map
     */
    public Map<String, DataSource> getDataSourceMap() {
        return storageUnits.entrySet().stream().collect(Collectors.toMap(Entry::getKey, entry -> entry.getValue().getDataSource(), (oldValue, currentValue) -> oldValue, LinkedHashMap::new));
    }
}

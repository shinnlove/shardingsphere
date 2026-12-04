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

package org.apache.shardingsphere.mode.metadata;

import com.google.errorprone.annotations.ThreadSafe;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.statistics.ShardingSphereStatistics;
import org.apache.shardingsphere.infra.metadata.statistics.builder.ShardingSphereStatisticsFactory;
import org.apache.shardingsphere.mode.metadata.persist.MetaDataPersistFacade;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 由 {@link org.apache.shardingsphere.mode.manager.ContextManager#createMetaDataContexts} 构造。
 * Meta data contexts.
 */
@ThreadSafe
public final class MetaDataContexts {
    
    private final AtomicReference<ShardingSphereMetaData> metaData = new AtomicReference<>();
    
    private final AtomicReference<ShardingSphereStatistics> statistics = new AtomicReference<>();
    
    public MetaDataContexts(final ShardingSphereMetaData metaData, final ShardingSphereStatistics statistics) {
        this.metaData.set(metaData);
        this.statistics.set(statistics);
    }
    
    /**
     * 取 {@code metaData.get} 的返回值作为本次调用结果。
     * Get ShardingSphere meta data.
     *
     * @return got meta data
     */
    public ShardingSphereMetaData getMetaData() {
        return metaData.get();
    }
    
    /**
     * 取 {@code statistics.get} 的返回值作为本次调用结果。
     * Get ShardingSphere statistics.
     *
     * @return got statistics
     */
    public ShardingSphereStatistics getStatistics() {
        return statistics.get();
    }
    
    /**
     * 对 {@code metaData} 执行更新取值操作。
     * Update meta data contexts.
     *
     * @param newMetaDataContexts 新元数据上下文集合 (new meta data contexts)
     */
    public void update(final MetaDataContexts newMetaDataContexts) {
        metaData.set(newMetaDataContexts.getMetaData());
        statistics.set(newMetaDataContexts.getStatistics());
    }
    
    /**
     * 对 {@code statistics} 执行更新取值操作。
     * Update meta data contexts.
     *
     * @param metaData 元数据 (meta data)
     * @param metaDataPersistFacade meta data persist facade
     */
    public void update(final ShardingSphereMetaData metaData, final MetaDataPersistFacade metaDataPersistFacade) {
        this.metaData.set(metaData);
        statistics.set(ShardingSphereStatisticsFactory.create(metaData, metaDataPersistFacade.getStatisticsService().load(metaData)));
    }
}

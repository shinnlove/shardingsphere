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

package org.apache.shardingsphere.data.pipeline.core.job.api;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.concurrent.ConcurrentException;
import org.apache.commons.lang3.concurrent.LazyInitializer;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineContextKey;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineContextManager;
import org.apache.shardingsphere.data.pipeline.core.metadata.node.PipelineMetaDataNode;
import org.apache.shardingsphere.data.pipeline.core.registrycenter.repository.PipelineGovernanceFacade;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.api.JobConfigurationAPI;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.api.JobOperateAPI;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.api.JobStatisticsAPI;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.api.ShardingStatisticsAPI;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.internal.operate.JobOperateAPIImpl;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.internal.settings.JobConfigurationAPIImpl;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.internal.statistics.JobStatisticsAPIImpl;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.internal.statistics.ShardingStatisticsAPIImpl;
import org.apache.shardingsphere.elasticjob.reg.base.CoordinatorRegistryCenter;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepository;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepositoryConfiguration;
import org.apache.shardingsphere.schedule.spi.CoordinatorRegistryCenterProvider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 从 {@link #getPipelineGovernanceFacade} 可进入数据管道的处理逻辑。
 * Pipeline API factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PipelineAPIFactory {
    
    private static final Map<PipelineContextKey, LazyInitializer<PipelineGovernanceFacade>> GOVERNANCE_FACADE_MAP = new ConcurrentHashMap<>();
    
    /**
     * Get pipeline governance facade.
     *
     * @param contextKey context key
     * @return pipeline governance facade
     */
    @SneakyThrows(ConcurrentException.class)
    public static PipelineGovernanceFacade getPipelineGovernanceFacade(final PipelineContextKey contextKey) {
        return GOVERNANCE_FACADE_MAP.computeIfAbsent(contextKey, key -> new LazyInitializer<PipelineGovernanceFacade>() {
            
            @Override
            protected PipelineGovernanceFacade initialize() {
                return new PipelineGovernanceFacade((ClusterPersistRepository) PipelineContextManager.getContext(contextKey).getPersistServiceFacade().getRepository());
            }
        }).get();
    }
    
    /**
     * 从 {@code ElasticJobAPIHolder.getInstance(contextKey).jobStatisticsAPI} 取得结果。
     * Get job statistics API.
     *
     * @param contextKey 上下文键 (context key)
     * @return job statistics API
     */
    public static JobStatisticsAPI getJobStatisticsAPI(final PipelineContextKey contextKey) {
        return ElasticJobAPIHolder.getInstance(contextKey).jobStatisticsAPI;
    }
    
    /**
     * 从 {@code ElasticJobAPIHolder.getInstance(contextKey).jobConfigurationAPI} 取得结果。
     * Get job configuration API.
     *
     * @param contextKey 上下文键 (context key)
     * @return job configuration API
     */
    public static JobConfigurationAPI getJobConfigurationAPI(final PipelineContextKey contextKey) {
        return ElasticJobAPIHolder.getInstance(contextKey).jobConfigurationAPI;
    }
    
    /**
     * 从 {@code ElasticJobAPIHolder.getInstance(contextKey).jobOperateAPI} 取得结果。
     * Get job operate API.
     *
     * @param contextKey 上下文键 (context key)
     * @return job operate API
     */
    public static JobOperateAPI getJobOperateAPI(final PipelineContextKey contextKey) {
        return ElasticJobAPIHolder.getInstance(contextKey).jobOperateAPI;
    }
    
    /**
     * 从 {@code ElasticJobAPIHolder.getInstance(contextKey).shardingStatisticsAPI} 取得结果。
     * Get sharding statistics API.
     *
     * @param contextKey 上下文键 (context key)
     * @return sharding statistics API
     */
    public static ShardingStatisticsAPI getShardingStatisticsAPI(final PipelineContextKey contextKey) {
        return ElasticJobAPIHolder.getInstance(contextKey).shardingStatisticsAPI;
    }
    
    /**
     * 从 {@code RegistryCenterHolder.getInstance(contextKey).registryCenter} 取得结果。
     * Get registry center.
     *
     * @param contextKey 上下文键 (context key)
     * @return Coordinator registry center
     */
    public static CoordinatorRegistryCenter getRegistryCenter(final PipelineContextKey contextKey) {
        return RegistryCenterHolder.getInstance(contextKey).registryCenter;
    }
    
    /**
     * 对 {@code GOVERNANCE_FACADE_MAP} 执行移除对应条目操作。
     * Close pipeline APIs.
     *
     * @param contextKey 上下文键 (context key)
     */
    public static void close(final PipelineContextKey contextKey) {
        ElasticJobAPIHolder.INSTANCE_MAP.remove(contextKey);
        GOVERNANCE_FACADE_MAP.remove(contextKey);
        RegistryCenterHolder registryCenterHolder = RegistryCenterHolder.INSTANCE_MAP.remove(contextKey);
        if (null != registryCenterHolder) {
            registryCenterHolder.registryCenter.close();
        }
    }
    
    /**
     * 数据管道中的{@code ElasticJobAPIHolder}，保存{@code jobStatisticsAPI}、{@code jobConfigurationAPI}、{@code jobOperateAPI}.
     */
    private static final class ElasticJobAPIHolder {
        
        private static final Map<PipelineContextKey, ElasticJobAPIHolder> INSTANCE_MAP = new ConcurrentHashMap<>();
        
        private final JobStatisticsAPI jobStatisticsAPI;
        
        private final JobConfigurationAPI jobConfigurationAPI;
        
        private final JobOperateAPI jobOperateAPI;
        
        private final ShardingStatisticsAPI shardingStatisticsAPI;
        
        /**
         * 初始化 {@code jobStatisticsAPI}，由 {@code JobStatisticsAPIImpl} 承担该对象内的相应职责.
         *
         * @param contextKey 上下文键
         */
        private ElasticJobAPIHolder(final PipelineContextKey contextKey) {
            CoordinatorRegistryCenter registryCenter = getRegistryCenter(contextKey);
            jobStatisticsAPI = new JobStatisticsAPIImpl(registryCenter);
            jobConfigurationAPI = new JobConfigurationAPIImpl(registryCenter);
            jobOperateAPI = new JobOperateAPIImpl(registryCenter);
            shardingStatisticsAPI = new ShardingStatisticsAPIImpl(registryCenter);
        }
        
        public static ElasticJobAPIHolder getInstance(final PipelineContextKey contextKey) {
            return INSTANCE_MAP.computeIfAbsent(contextKey, key -> new ElasticJobAPIHolder(contextKey));
        }
    }
    
    /**
     * 数据管道中的{@code RegistryCenterHolder}，保存{@code registryCenter}.
     */
    private static final class RegistryCenterHolder {
        
        private static final Map<PipelineContextKey, RegistryCenterHolder> INSTANCE_MAP = new ConcurrentHashMap<>();
        
        private final CoordinatorRegistryCenter registryCenter;
        
        /**
         * 由 {@code createRegistryCenter(contextKey)} 初始化 {@code registryCenter}.
         *
         * @param contextKey 上下文键
         */
        private RegistryCenterHolder(final PipelineContextKey contextKey) {
            registryCenter = createRegistryCenter(contextKey);
        }
        
        private CoordinatorRegistryCenter createRegistryCenter(final PipelineContextKey contextKey) {
            ClusterPersistRepositoryConfiguration repositoryConfig = (ClusterPersistRepositoryConfiguration) PipelineContextManager.getContext(contextKey)
                    .getComputeNodeInstanceContext().getModeConfiguration().getRepository();
            return TypedSPILoader.getService(CoordinatorRegistryCenterProvider.class, repositoryConfig.getType()).create(repositoryConfig, PipelineMetaDataNode.getElasticJobNamespace());
        }
        
        public static RegistryCenterHolder getInstance(final PipelineContextKey contextKey) {
            return INSTANCE_MAP.computeIfAbsent(contextKey, key -> new RegistryCenterHolder(contextKey));
        }
    }
}

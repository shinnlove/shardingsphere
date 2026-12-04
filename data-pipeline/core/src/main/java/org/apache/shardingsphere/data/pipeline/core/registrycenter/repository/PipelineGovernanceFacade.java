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

package org.apache.shardingsphere.data.pipeline.core.registrycenter.repository;

import lombok.AccessLevel;
import lombok.Getter;
import org.apache.shardingsphere.data.pipeline.core.metadata.node.PipelineNodePath;
import org.apache.shardingsphere.data.pipeline.core.registrycenter.repository.item.PipelineJobItemFacade;
import org.apache.shardingsphere.data.pipeline.core.registrycenter.repository.job.PipelineJobFacade;
import org.apache.shardingsphere.data.pipeline.core.registrycenter.repository.metadata.PipelineMetaDataFacade;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepository;
import org.apache.shardingsphere.mode.repository.cluster.listener.DataChangedEventListener;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.core.job.api.PipelineAPIFactory#getPipelineGovernanceFacade} 构造。
 * Pipeline governance facade.
 */
@Getter
public final class PipelineGovernanceFacade {
    
    @Getter(AccessLevel.NONE)
    private final ClusterPersistRepository repository;
    
    private final PipelineJobFacade jobFacade;
    
    private final PipelineJobItemFacade jobItemFacade;
    
    private final PipelineMetaDataFacade metaDataFacade;
    
    /**
     * 初始化 {@code jobFacade}，由 {@code PipelineJobFacade} 承担该对象内的相应职责.
     *
     * @param repository 持久化仓库
     */
    public PipelineGovernanceFacade(final ClusterPersistRepository repository) {
        this.repository = repository;
        jobFacade = new PipelineJobFacade(repository);
        jobItemFacade = new PipelineJobItemFacade(repository);
        metaDataFacade = new PipelineMetaDataFacade(repository);
    }
    
    /**
     * 将调用交给 {@code repository.watch}。
     * Watch pipeLine root path.
     *
     * @param listener 监听器 (data changed event listener)
     */
    public void watchPipeLineRootPath(final DataChangedEventListener listener) {
        repository.watch(PipelineNodePath.DATA_PIPELINE_ROOT, listener);
    }
}

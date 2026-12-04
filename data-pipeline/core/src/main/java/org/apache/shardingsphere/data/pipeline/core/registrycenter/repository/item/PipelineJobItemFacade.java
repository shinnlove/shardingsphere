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

package org.apache.shardingsphere.data.pipeline.core.registrycenter.repository.item;

import lombok.Getter;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepository;

/**
 * 数据管道中的{@code PipelineJobItemFacade}，保存{@code process}、{@code errorMessage}。
 * Pipeline job item facade.
 */
@Getter
public final class PipelineJobItemFacade {
    
    private final PipelineJobItemProcessGovernanceRepository process;
    
    private final PipelineJobItemErrorMessageGovernanceRepository errorMessage;
    
    /**
     * 初始化 {@code process}，由 {@code PipelineJobItemProcessGovernanceRepository} 承担该对象内的相应职责.
     *
     * @param repository 持久化仓库
     */
    public PipelineJobItemFacade(final ClusterPersistRepository repository) {
        process = new PipelineJobItemProcessGovernanceRepository(repository);
        errorMessage = new PipelineJobItemErrorMessageGovernanceRepository(repository);
    }
}

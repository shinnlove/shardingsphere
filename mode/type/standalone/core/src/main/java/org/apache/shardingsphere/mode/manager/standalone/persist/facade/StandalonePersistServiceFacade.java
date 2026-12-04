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

package org.apache.shardingsphere.mode.manager.standalone.persist.facade;

import lombok.Getter;
import org.apache.shardingsphere.mode.manager.standalone.persist.service.StandaloneComputeNodePersistService;
import org.apache.shardingsphere.mode.manager.standalone.persist.service.StandaloneMetaDataManagerPersistService;
import org.apache.shardingsphere.mode.manager.standalone.persist.service.StandaloneProcessPersistService;
import org.apache.shardingsphere.mode.metadata.manager.MetaDataContextManager;
import org.apache.shardingsphere.mode.persist.mode.ModePersistServiceFacade;
import org.apache.shardingsphere.mode.persist.service.MetaDataManagerPersistService;

/**
 * 由 {@link StandalonePersistServiceFacadeBuilder#build} 构造。调用方可通过 {@link ModePersistServiceFacade} 的契约使用该实现。
 * Standalone persist service facade.
 */
@Getter
public final class StandalonePersistServiceFacade implements ModePersistServiceFacade {
    
    private final MetaDataManagerPersistService metaDataManagerService;
    
    private final StandaloneComputeNodePersistService computeNodeService;
    
    private final StandaloneProcessPersistService processService;
    
    /**
     * 初始化 {@code metaDataManagerService}，由 {@code StandaloneMetaDataManagerPersistService} 承担该对象内的相应职责.
     *
     * @param metaDataContextManager meta data context manager
     */
    public StandalonePersistServiceFacade(final MetaDataContextManager metaDataContextManager) {
        metaDataManagerService = new StandaloneMetaDataManagerPersistService(metaDataContextManager);
        computeNodeService = new StandaloneComputeNodePersistService(metaDataContextManager.getComputeNodeInstanceContext().getInstance());
        processService = new StandaloneProcessPersistService();
    }
    
    /**
     * 此实现的关闭钩子为空，调用时不释放其他资源.
     */
    @Override
    public void close() {
    }
}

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

package org.apache.shardingsphere.shadow.plugin;

import org.apache.shardingsphere.infra.spi.type.typed.plugin.PluginTypeAndClassMapper;
import org.apache.shardingsphere.shadow.spi.ShadowAlgorithm;

/**
 * 通过 {@link PluginTypeAndClassMapper} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "SHADOW_ALGORITHM"}。
 * Shadow algorithm type and class mapper.
 */
public final class ShadowAlgorithmTypeAndClassMapper implements PluginTypeAndClassMapper {
    
    /**
     * 返回固定值 {@code ShadowAlgorithm.class}.
     *
     * @see PluginTypeAndClassMapper#getPluginClass
     */
    @Override
    public Class<ShadowAlgorithm> getPluginClass() {
        return ShadowAlgorithm.class;
    }
    
    /**
     * 此实现的类型标识为 {@code "SHADOW_ALGORITHM"}.
     *
     * @see PluginTypeAndClassMapper#getType
     */
    @Override
    public String getType() {
        return "SHADOW_ALGORITHM";
    }
}

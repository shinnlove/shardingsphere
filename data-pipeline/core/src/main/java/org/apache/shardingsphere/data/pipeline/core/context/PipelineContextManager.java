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

package org.apache.shardingsphere.data.pipeline.core.context;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.instance.metadata.InstanceType;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 从 {@link #getContext} 可进入数据管道的处理逻辑。
 * Pipeline context manager.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PipelineContextManager {
    
    private static final Map<PipelineContextKey, ContextManager> CONTEXT_MAP = new ConcurrentHashMap<>();
    
    /**
     * 取 {@code CONTEXT_MAP.get} 的返回值作为本次调用结果。
     * Get context.
     *
     * @param key 键 (key)
     * @return context
     */
    public static ContextManager getContext(final PipelineContextKey key) {
        return CONTEXT_MAP.get(key);
    }
    
    /**
     * Get context.
     *
     * @return context
     */
    public static ContextManager getProxyContext() {
        return CONTEXT_MAP.get(new PipelineContextKey(InstanceType.PROXY));
    }
    
    /**
     * 将调用交给 {@code CONTEXT_MAP.put}。
     * Put context.
     *
     * @param key 键 (key)
     * @param context 上下文 (context)
     */
    public static void putContext(final PipelineContextKey key, final ContextManager context) {
        CONTEXT_MAP.put(key, context);
    }
    
    /**
     * 将调用交给 {@code CONTEXT_MAP.remove}。
     * Remove ContextManager.
     * It's invoked on <code>ContextManager.close</code>, so removed context is not necessary to close.
     *
     * @param key 键 (key)
     */
    public static void removeContext(final PipelineContextKey key) {
        CONTEXT_MAP.remove(key);
    }
}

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

package org.apache.shardingsphere.agent.plugin.tracing.core.advice;

import org.apache.shardingsphere.agent.api.advice.TargetAdviceMethod;
import org.apache.shardingsphere.agent.api.advice.TargetAdviceObject;
import org.apache.shardingsphere.agent.plugin.core.advice.AbstractInstanceMethodAdvice;
import org.apache.shardingsphere.agent.plugin.tracing.core.RootSpanContext;

/**
 * 扩展 {@link AbstractInstanceMethodAdvice}，提供 {@code TracingRootSpanAdvice} 的专用实现。
 * Tracing root span advice.
 * 
 * @param <T> type of span
 */
public abstract class TracingRootSpanAdvice<T> extends AbstractInstanceMethodAdvice {
    
    protected static final String OPERATION_NAME = "/ShardingSphere/rootInvoke/";
    
    /**
     * 将调用交给 {@code RootSpanContext.set}.
     *
     * @see org.apache.shardingsphere.agent.api.advice.type.InstanceMethodAdvice#beforeMethod
     */
    @Override
    public final void beforeMethod(final TargetAdviceObject target, final TargetAdviceMethod method, final Object[] args, final String pluginType) {
        RootSpanContext.set(createRootSpan(target, method, args));
    }
    
    protected abstract T createRootSpan(TargetAdviceObject target, TargetAdviceMethod method, Object[] args);
    
    /**
     * 在此实现中调用 {@code finishRootSpan}.
     *
     * @see org.apache.shardingsphere.agent.api.advice.type.InstanceMethodAdvice#afterMethod
     */
    @Override
    public final void afterMethod(final TargetAdviceObject target, final TargetAdviceMethod method, final Object[] args, final Object result, final String pluginType) {
        finishRootSpan(RootSpanContext.get(), target);
    }
    
    protected abstract void finishRootSpan(T rootSpan, TargetAdviceObject target);
    
    /**
     * 在此实现中调用 {@code recordException}.
     *
     * @see org.apache.shardingsphere.agent.api.advice.type.InstanceMethodAdvice#onThrowing
     */
    @Override
    public final void onThrowing(final TargetAdviceObject target, final TargetAdviceMethod method, final Object[] args, final Throwable throwable, final String pluginType) {
        recordException(RootSpanContext.get(), target, throwable);
    }
    
    protected abstract void recordException(T rootSpan, TargetAdviceObject target, Throwable throwable);
}

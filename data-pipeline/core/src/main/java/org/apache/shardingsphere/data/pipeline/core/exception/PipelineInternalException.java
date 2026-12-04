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

package org.apache.shardingsphere.data.pipeline.core.exception;

import lombok.NoArgsConstructor;

/**
 * 在 数据管道 路径上报告 {@code PipelineInternal} 错误。可从 {@link org.apache.shardingsphere.data.pipeline.core.execute.PipelineExecuteEngine#trigger} 的构造位置查看触发条件。
 * Pipeline internal exception.
 */
@NoArgsConstructor
public final class PipelineInternalException extends RuntimeException {
    
    private static final long serialVersionUID = -7266072229011115447L;
    
    public PipelineInternalException(final String errorMessage, final Object... args) {
        super(String.format(errorMessage, args));
    }
    
    /**
     * 把原始异常传给 {@code RuntimeException}，使捕获方可读取这次失败的信息.
     *
     * @param cause cause
     */
    public PipelineInternalException(final Throwable cause) {
        super(cause);
    }
    
    /**
     * 把错误信息传给 {@code RuntimeException}，使捕获方可读取这次失败的信息.
     *
     * @param message 消息
     * @param cause cause
     */
    public PipelineInternalException(final String message, final Throwable cause) {
        super(message, cause);
    }
}

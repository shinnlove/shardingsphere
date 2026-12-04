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

package org.apache.shardingsphere.distsql.handler.executor.aware;

import org.apache.shardingsphere.distsql.handler.context.DistSQLConnectionContext;

/**
 * 定义 DistSQL 执行中的扩展契约。可从实现 {@link org.apache.shardingsphere.distsql.handler.executor.preview.PreviewExecutor} 进入具体处理。
 * DistSQL executor connection context aware.
 */
public interface DistSQLExecutorConnectionContextAware {
    
    /**
     * 设置连接上下文。
     * Set DistSQL connection context.
     *
     * @param connectionContext 连接级上下文 (connection context)
     */
    void setConnectionContext(DistSQLConnectionContext connectionContext);
}

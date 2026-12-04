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

package org.apache.shardingsphere.sharding.exception.data;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.sharding.exception.ShardingSQLException;

/**
 * 在 数据分片 路径上报告 {@code ShardingValueOffset} 错误。可从 {@link org.apache.shardingsphere.sharding.algorithm.sharding.mod.ModShardingAlgorithm#cutShardingValue} 的构造位置查看触发条件。
 * Sharding value offset exception.
 */
public final class ShardingValueOffsetException extends ShardingSQLException {
    
    private static final long serialVersionUID = 734610922729978886L;
    
    /**
     * 以 {@code XOpenSQLState.CHECK_OPTION_VIOLATION} 标记该异常所属的 SQL 错误类别.
     *
     * @param shardingValue 传给策略的分片值
     * @param startOffset 启动偏移量
     * @param stopOffset 停止偏移量
     */
    public ShardingValueOffsetException(final Comparable<?> shardingValue, final int startOffset, final int stopOffset) {
        super(XOpenSQLState.CHECK_OPTION_VIOLATION, 23, "Sharding value %s subtract stop offset %d can not be less than start offset %d.", shardingValue, stopOffset, startOffset);
    }
}

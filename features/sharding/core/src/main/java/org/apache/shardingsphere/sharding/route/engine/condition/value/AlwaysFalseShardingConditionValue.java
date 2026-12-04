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

package org.apache.shardingsphere.sharding.route.engine.condition.value;

import java.util.Collections;
import java.util.List;

/**
 * 由 {@link org.apache.shardingsphere.sharding.route.engine.condition.engine.WhereClauseShardingConditionEngine#mergeShardingConditionValues} 构造。调用方可通过
 * {@link ShardingConditionValue} 的契约使用该实现。
 * Always false sharding condition value.
 */
public final class AlwaysFalseShardingConditionValue implements ShardingConditionValue {
    
    /**
     * 返回固定值 {@code ""}.
     *
     * @see ShardingConditionValue#getColumnName
     */
    @Override
    public String getColumnName() {
        return "";
    }
    
    /**
     * 返回固定值 {@code ""}.
     *
     * @see ShardingConditionValue#getTableName
     */
    @Override
    public String getTableName() {
        return "";
    }
    
    /**
     * 取 {@code Collections.emptyList} 的返回值作为本次调用结果.
     *
     * @see ShardingConditionValue#getParameterMarkerIndexes
     */
    @Override
    public List<Integer> getParameterMarkerIndexes() {
        return Collections.emptyList();
    }
}

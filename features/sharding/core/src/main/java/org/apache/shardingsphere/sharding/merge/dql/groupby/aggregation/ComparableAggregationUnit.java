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

package org.apache.shardingsphere.sharding.merge.dql.groupby.aggregation;

import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * 由 {@link AggregationUnitFactory#create} 构造。调用方可通过 {@link AggregationUnit} 的契约使用该实现。
 * Comparable aggregation unit.
 */
@RequiredArgsConstructor
public final class ComparableAggregationUnit implements AggregationUnit {
    
    private final boolean asc;
    
    private Comparable<?> result;
    
    /**
     * 满足 {@code null == values || null == values.get(0)}时提前结束本次处理.
     *
     * @see AggregationUnit#merge
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void merge(final List<Comparable<?>> values) {
        if (null == values || null == values.get(0)) {
            return;
        }
        if (null == result) {
            result = values.get(0);
            return;
        }
        int comparedValue = ((Comparable) values.get(0)).compareTo(result);
        if (asc ? comparedValue < 0 : comparedValue > 0) {
            result = values.get(0);
        }
    }
    
    /**
     * 返回结果.
     *
     * @see AggregationUnit#getResult
     */
    @Override
    public Comparable<?> getResult() {
        return result;
    }
}

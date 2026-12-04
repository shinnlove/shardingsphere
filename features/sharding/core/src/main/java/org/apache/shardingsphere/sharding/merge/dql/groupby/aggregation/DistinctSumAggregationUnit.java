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

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

/**
 * 由 {@link AggregationUnitFactory#create} 构造。调用方可通过 {@link AggregationUnit} 的契约使用该实现。
 * Distinct sum aggregation unit.
 */
@RequiredArgsConstructor
public final class DistinctSumAggregationUnit implements AggregationUnit {
    
    private BigDecimal result;
    
    private final Collection<Comparable<?>> values = new HashSet<>();
    
    /**
     * 满足 {@code null == values || null == values.get(0)}时提前结束本次处理.
     *
     * @see AggregationUnit#merge
     */
    @Override
    public void merge(final List<Comparable<?>> values) {
        if (null == values || null == values.get(0)) {
            return;
        }
        if (this.values.add(values.get(0))) {
            if (null == result) {
                result = BigDecimal.ZERO;
            }
            result = result.add(new BigDecimal(values.get(0).toString()));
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

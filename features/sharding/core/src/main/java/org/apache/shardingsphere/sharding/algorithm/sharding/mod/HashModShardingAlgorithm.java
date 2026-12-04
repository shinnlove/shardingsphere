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

package org.apache.shardingsphere.sharding.algorithm.sharding.mod;

import org.apache.shardingsphere.infra.algorithm.core.exception.AlgorithmInitializationException;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.sharding.algorithm.sharding.ShardingAutoTableAlgorithmUtils;
import org.apache.shardingsphere.sharding.api.sharding.ShardingAutoTableAlgorithm;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;
import org.apache.shardingsphere.sharding.exception.data.NullShardingValueException;

import java.math.BigInteger;
import java.util.Collection;
import java.util.Properties;

/**
 * 通过 {@link org.apache.shardingsphere.sharding.spi.ShardingAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "HASH_MOD"}。
 * Hash sharding algorithm.
 */
public final class HashModShardingAlgorithm implements StandardShardingAlgorithm<Comparable<?>>, ShardingAutoTableAlgorithm {
    
    private static final String SHARDING_COUNT_KEY = "sharding-count";
    
    private static final String NORMALIZE_NUMERIC_INT_RANGE_KEY = "normalize-numeric-int-range";
    
    private static final BigInteger INTEGER_MIN_VALUE = BigInteger.valueOf(Integer.MIN_VALUE);
    
    private static final BigInteger INTEGER_MAX_VALUE = BigInteger.valueOf(Integer.MAX_VALUE);
    
    private int shardingCount;
    
    private boolean normalizeNumericIntRange;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        shardingCount = getShardingCount(props);
        normalizeNumericIntRange = isNormalizeNumericIntRange(props);
    }
    
    /**
     * 取得配置的分片数.
     *
     * @param props 配置属性
     * @return 配置的分片数
     */
    private int getShardingCount(final Properties props) {
        ShardingSpherePreconditions.checkContainsKey(props, SHARDING_COUNT_KEY, () -> new AlgorithmInitializationException(this, "Sharding count cannot be null."));
        int result = Integer.parseInt(String.valueOf(props.getProperty(SHARDING_COUNT_KEY)));
        ShardingSpherePreconditions.checkState(result > 0, () -> new AlgorithmInitializationException(this, "Sharding count must be a positive integer."));
        return result;
    }
    
    private boolean isNormalizeNumericIntRange(final Properties props) {
        return Boolean.parseBoolean(String.valueOf(props.getProperty(NORMALIZE_NUMERIC_INT_RANGE_KEY, Boolean.FALSE.toString())));
    }
    
    /**
     * 根据精确分片值计算命中的目标名称.
     */
    @Override
    public String doSharding(final Collection<String> availableTargetNames, final PreciseShardingValue<Comparable<?>> shardingValue) {
        ShardingSpherePreconditions.checkNotNull(shardingValue.getValue(), NullShardingValueException::new);
        String suffix = String.valueOf(hashShardingValue(shardingValue.getValue()) % shardingCount);
        return ShardingAutoTableAlgorithmUtils.findMatchedTargetName(availableTargetNames, suffix, shardingValue.getDataNodeInfo()).orElse(null);
    }
    
    /**
     * 为给定分片范围选择候选目标，是否支持范围取决于具体算法.
     */
    @Override
    public Collection<String> doSharding(final Collection<String> availableTargetNames, final RangeShardingValue<Comparable<?>> shardingValue) {
        return availableTargetNames;
    }
    
    private long hashShardingValue(final Object shardingValue) {
        if (normalizeNumericIntRange) {
            if (shardingValue instanceof Long && isIntegerRange((Long) shardingValue)) {
                return Math.abs((long) ((Long) shardingValue).intValue());
            }
            if (shardingValue instanceof BigInteger && isIntegerRange((BigInteger) shardingValue)) {
                return Math.abs((long) ((BigInteger) shardingValue).intValue());
            }
        }
        return Math.abs((long) shardingValue.hashCode());
    }
    
    /**
     * 最终按 {@code shardingValue >= Integer.MIN_VALUE && shardingValue <= Integer.MAX_VALUE} 判断.
     *
     * @param shardingValue 传给策略的分片值
     * @return 条件满足时返回 true
     */
    private boolean isIntegerRange(final long shardingValue) {
        return shardingValue >= Integer.MIN_VALUE && shardingValue <= Integer.MAX_VALUE;
    }
    
    private boolean isIntegerRange(final BigInteger shardingValue) {
        return shardingValue.compareTo(INTEGER_MIN_VALUE) >= 0 && shardingValue.compareTo(INTEGER_MAX_VALUE) <= 0;
    }
    
    /**
     * 返回配置的分片数.
     *
     * @see ShardingAutoTableAlgorithm#getAutoTablesAmount
     */
    @Override
    public int getAutoTablesAmount() {
        return shardingCount;
    }
    
    /**
     * 此实现的类型标识为 {@code "HASH_MOD"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "HASH_MOD";
    }
}

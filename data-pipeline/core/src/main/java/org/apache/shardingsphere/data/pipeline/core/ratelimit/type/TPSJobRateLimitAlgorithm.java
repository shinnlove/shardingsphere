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

package org.apache.shardingsphere.data.pipeline.core.ratelimit.type;

import com.google.common.base.Strings;
import com.google.common.util.concurrent.RateLimiter;
import org.apache.shardingsphere.data.pipeline.core.constant.PipelineSQLOperationType;
import org.apache.shardingsphere.data.pipeline.core.ratelimit.JobRateLimitAlgorithm;
import org.apache.shardingsphere.infra.algorithm.core.exception.AlgorithmInitializationException;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import java.util.Properties;

/**
 * 通过 {@link JobRateLimitAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "TPS"}。
 * TPS job rate limit algorithm.
 */
@SuppressWarnings("UnstableApiUsage")
public final class TPSJobRateLimitAlgorithm implements JobRateLimitAlgorithm {
    
    private static final String TPS_KEY = "tps";
    
    private int tps = 2000;
    
    private RateLimiter rateLimiter;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        String tpsValue = props.getProperty(TPS_KEY);
        if (!Strings.isNullOrEmpty(tpsValue)) {
            tps = Integer.parseInt(tpsValue);
            ShardingSpherePreconditions.checkState(tps > 0, () -> new AlgorithmInitializationException(this, "TPS must be a positive number"));
        }
        rateLimiter = RateLimiter.create(tps);
    }
    
    /**
     * 在此实现中调用 {@code acquire}.
     *
     * @see JobRateLimitAlgorithm#intercept
     */
    @Override
    public void intercept(final PipelineSQLOperationType type, final Number data) {
        if (type != PipelineSQLOperationType.SELECT) {
            rateLimiter.acquire(null == data ? 1 : data.intValue());
        }
    }
    
    /**
     * 此实现的类型标识为 {@code "TPS"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "TPS";
    }
}

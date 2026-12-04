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

package org.apache.shardingsphere.infra.algorithm.keygen.uuid;

import org.apache.shardingsphere.infra.algorithm.core.context.AlgorithmSQLContext;
import org.apache.shardingsphere.infra.algorithm.keygen.spi.KeyGenerateAlgorithm;

import java.util.Collection;
import java.util.LinkedList;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 通过 {@link KeyGenerateAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "UUID"}。
 * UUID key generate algorithm.
 */
public final class UUIDKeyGenerateAlgorithm implements KeyGenerateAlgorithm {
    
    /**
     * 生成键集合.
     *
     * @see KeyGenerateAlgorithm#generateKeys
     */
    @Override
    public Collection<String> generateKeys(final AlgorithmSQLContext context, final int keyGenerateCount) {
        Collection<String> result = new LinkedList<>();
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        for (int index = 0; index < keyGenerateCount; index++) {
            result.add(generateKey(threadLocalRandom));
        }
        return result;
    }
    
    /**
     * 从新建的 {@code UUID} 开始计算，返回表达式最终取 {@code replace} 的结果，类型为 {@code String}.
     *
     * @param threadLocalRandom thread local random
     * @return {@code String} 类型的结果
     */
    private String generateKey(final ThreadLocalRandom threadLocalRandom) {
        return new UUID(threadLocalRandom.nextLong(), threadLocalRandom.nextLong()).toString().replace("-", "");
    }
    
    /**
     * 此实现的类型标识为 {@code "UUID"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "UUID";
    }
}

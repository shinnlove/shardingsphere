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

package org.apache.shardingsphere.mask.algorithm.hash;

import org.apache.shardingsphere.infra.algorithm.messagedigest.core.MessageDigestAlgorithmEngine;
import org.apache.shardingsphere.infra.algorithm.messagedigest.spi.MessageDigestAlgorithm;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.mask.spi.MaskAlgorithm;

import java.util.Properties;

/**
 * 通过 {@link MaskAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MD5"}。
 * MD5 mask algorithm.
 */
public final class MD5MaskAlgorithm implements MaskAlgorithm<Object, String> {
    
    private static final String DEFAULT_MD5_ENCODER = "HEX";
    
    private MessageDigestAlgorithm digestAlgorithm;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        digestAlgorithm = TypedSPILoader.getService(MessageDigestAlgorithm.class, getType(), props);
    }
    
    /**
     * 此方法实现 {@link MaskAlgorithm#mask} 定义的契约.
     */
    @HighFrequencyInvocation
    @Override
    public String mask(final Object plainValue) {
        Object result = MessageDigestAlgorithmEngine.digest(digestAlgorithm, plainValue, DEFAULT_MD5_ENCODER, false);
        return null == result ? null : String.valueOf(result);
    }
    
    /**
     * 此实现的类型标识为 {@code "MD5"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "MD5";
    }
}

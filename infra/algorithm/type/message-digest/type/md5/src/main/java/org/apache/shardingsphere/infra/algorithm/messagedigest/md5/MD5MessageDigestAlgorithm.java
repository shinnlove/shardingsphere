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

package org.apache.shardingsphere.infra.algorithm.messagedigest.md5;

import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.algorithm.core.util.AlgorithmValueUtils;
import org.apache.shardingsphere.infra.algorithm.messagedigest.spi.MessageDigestAlgorithm;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;

import java.security.GeneralSecurityException;
import java.util.Properties;

/**
 * 通过 {@link MessageDigestAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MD5"}。
 * MD5 message digest algorithm.
 */
public final class MD5MessageDigestAlgorithm implements MessageDigestAlgorithm {
    
    private static final String SALT_KEY = "salt";
    
    private String salt;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        salt = props.getProperty(SALT_KEY, "");
    }
    
    /**
     * {@code plainValue}为空时返回 {@code null}.
     *
     * @see MessageDigestAlgorithm#digest
     */
    @HighFrequencyInvocation
    @SneakyThrows(GeneralSecurityException.class)
    @Override
    public byte[] digest(final Object plainValue) {
        if (null == plainValue) {
            return null;
        }
        String plainText = AlgorithmValueUtils.convertToUTF8Text(plainValue) + salt;
        return MD5MessageDigestEngine.digest(AlgorithmValueUtils.convertToBytes(plainText, null));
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

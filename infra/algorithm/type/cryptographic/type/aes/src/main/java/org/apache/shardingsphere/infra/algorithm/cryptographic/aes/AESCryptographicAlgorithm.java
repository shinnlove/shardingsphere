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

package org.apache.shardingsphere.infra.algorithm.cryptographic.aes;

import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.algorithm.cryptographic.core.CryptographicAlgorithmValueUtils;
import org.apache.shardingsphere.infra.algorithm.cryptographic.spi.CryptographicAlgorithm;
import org.apache.shardingsphere.infra.algorithm.cryptographic.spi.CryptographicContext;
import org.apache.shardingsphere.infra.algorithm.cryptographic.spi.CryptographicPropertiesProvider;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.util.Properties;

/**
 * 通过 {@link CryptographicAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "AES"}。
 * AES cryptographic algorithm.
 */
public final class AESCryptographicAlgorithm implements CryptographicAlgorithm {
    
    private CryptographicPropertiesProvider propsProvider;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        propsProvider = TypedSPILoader.getService(CryptographicPropertiesProvider.class, "DEFAULT", props);
    }
    
    /**
     * {@code plainValue}为空时返回 {@code null}.
     *
     * @see CryptographicAlgorithm#encrypt
     */
    @HighFrequencyInvocation
    @SneakyThrows(GeneralSecurityException.class)
    @Override
    public byte[] encrypt(final Object plainValue, final CryptographicContext cryptographicContext) {
        if (null == plainValue) {
            return null;
        }
        return getCipher(Cipher.ENCRYPT_MODE).doFinal(CryptographicAlgorithmValueUtils.convertToBytes(plainValue, cryptographicContext));
    }
    
    /**
     * {@code cipherValue}为空时返回 {@code null}.
     *
     * @see CryptographicAlgorithm#decrypt
     */
    @HighFrequencyInvocation
    @SneakyThrows(GeneralSecurityException.class)
    @Override
    public Object decrypt(final byte[] cipherValue, final CryptographicContext cryptographicContext) {
        if (null == cipherValue) {
            return null;
        }
        byte[] result = getCipher(Cipher.DECRYPT_MODE).doFinal(cipherValue);
        return CryptographicAlgorithmValueUtils.convertToPlainValue(result, cryptographicContext);
    }
    
    /**
     * 由 {@link #encrypt} 和 {@link #decrypt} 复用该处理步骤.
     *
     * @param decryptMode decrypt mode
     * @return 结果
     * @throws GeneralSecurityException 处理过程中抛出此异常
     */
    @HighFrequencyInvocation
    private Cipher getCipher(final int decryptMode) throws GeneralSecurityException {
        Cipher result = Cipher.getInstance(getType());
        result.init(decryptMode, new SecretKeySpec(propsProvider.getSecretKey(), getType()));
        return result;
    }
    
    /**
     * 此实现的类型标识为 {@code "AES"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "AES";
    }
}

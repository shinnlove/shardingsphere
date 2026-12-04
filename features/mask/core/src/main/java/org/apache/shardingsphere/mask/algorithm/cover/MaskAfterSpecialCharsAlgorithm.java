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

package org.apache.shardingsphere.mask.algorithm.cover;

import com.google.common.base.Strings;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.mask.algorithm.MaskAlgorithmPropertiesChecker;
import org.apache.shardingsphere.mask.spi.MaskAlgorithm;

import java.util.Properties;

/**
 * 通过 {@link MaskAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MASK_AFTER_SPECIAL_CHARS"}。
 * Mask after special-chars algorithm.
 */
public final class MaskAfterSpecialCharsAlgorithm implements MaskAlgorithm<Object, String> {
    
    private static final String SPECIAL_CHARS = "special-chars";
    
    private static final String REPLACE_CHAR = "replace-char";
    
    private String specialChars;
    
    private Character replaceChar;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        specialChars = createSpecialChars(props);
        replaceChar = createReplaceChar(props);
    }
    
    /**
     * 为 {@link #init} 计算所需结果，返回路径使用 {@code props.getProperty(SPECIAL_CHARS)}.
     *
     * @param props 配置属性
     * @return {@code String} 类型的结果
     */
    private String createSpecialChars(final Properties props) {
        MaskAlgorithmPropertiesChecker.checkAtLeastOneChar(props, SPECIAL_CHARS, this);
        return props.getProperty(SPECIAL_CHARS);
    }
    
    /**
     * 为 {@link #init} 计算所需结果，返回路径使用 {@code props.getProperty(REPLACE_CHAR).charAt(0)}.
     *
     * @param props 配置属性
     * @return {@code Character} 类型的结果
     */
    private Character createReplaceChar(final Properties props) {
        MaskAlgorithmPropertiesChecker.checkSingleChar(props, REPLACE_CHAR, this);
        return props.getProperty(REPLACE_CHAR).charAt(0);
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(result)}时返回 {@code result}.
     *
     * @see MaskAlgorithm#mask
     */
    @HighFrequencyInvocation
    @Override
    public String mask(final Object plainValue) {
        String result = null == plainValue ? null : String.valueOf(plainValue);
        if (Strings.isNullOrEmpty(result)) {
            return result;
        }
        int index = result.contains(specialChars) ? result.indexOf(specialChars) + specialChars.length() : -1;
        char[] chars = result.toCharArray();
        for (int i = index; i != -1 && i < chars.length; i++) {
            chars[i] = replaceChar;
        }
        return new String(chars);
    }
    
    /**
     * 此实现的类型标识为 {@code "MASK_AFTER_SPECIAL_CHARS"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "MASK_AFTER_SPECIAL_CHARS";
    }
}

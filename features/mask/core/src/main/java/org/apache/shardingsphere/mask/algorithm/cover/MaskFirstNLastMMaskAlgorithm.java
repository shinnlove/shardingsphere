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
 * 通过 {@link MaskAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MASK_FIRST_N_LAST_M"}。
 * Mask first n last m mask algorithm.
 */
public final class MaskFirstNLastMMaskAlgorithm implements MaskAlgorithm<Object, String> {
    
    private static final String FIRST_N = "first-n";
    
    private static final String LAST_M = "last-m";
    
    private static final String REPLACE_CHAR = "replace-char";
    
    private Integer firstN;
    
    private Integer lastM;
    
    private Character replaceChar;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        firstN = createFirstN(props);
        lastM = createLastM(props);
        replaceChar = createReplaceChar(props);
    }
    
    /**
     * 为 {@link #init} 计算所需结果，返回路径使用 {@code Integer.parseInt(props.getProperty(FIRST_N))}.
     *
     * @param props 配置属性
     * @return {@code Integer} 类型的结果
     */
    private Integer createFirstN(final Properties props) {
        MaskAlgorithmPropertiesChecker.checkPositiveInteger(props, FIRST_N, this);
        return Integer.parseInt(props.getProperty(FIRST_N));
    }
    
    /**
     * 为 {@link #init} 计算所需结果，返回路径使用 {@code Integer.parseInt(props.getProperty(LAST_M))}.
     *
     * @param props 配置属性
     * @return {@code Integer} 类型的结果
     */
    private Integer createLastM(final Properties props) {
        MaskAlgorithmPropertiesChecker.checkPositiveInteger(props, LAST_M, this);
        return Integer.parseInt(props.getProperty(LAST_M));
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
        char[] chars = result.toCharArray();
        for (int i = 0, len = Math.min(firstN, chars.length); i < len; i++) {
            chars[i] = replaceChar;
        }
        for (int i = chars.length - Math.min(lastM, chars.length); i < chars.length; i++) {
            chars[i] = replaceChar;
        }
        return new String(chars);
    }
    
    /**
     * 此实现的类型标识为 {@code "MASK_FIRST_N_LAST_M"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "MASK_FIRST_N_LAST_M";
    }
}

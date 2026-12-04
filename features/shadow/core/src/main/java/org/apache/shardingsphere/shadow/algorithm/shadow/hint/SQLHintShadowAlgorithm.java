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

package org.apache.shardingsphere.shadow.algorithm.shadow.hint;

import org.apache.shardingsphere.shadow.spi.ShadowOperationType;
import org.apache.shardingsphere.shadow.spi.hint.HintShadowAlgorithm;
import org.apache.shardingsphere.shadow.spi.hint.PreciseHintShadowValue;

import java.util.Collection;

/**
 * 通过 {@link org.apache.shardingsphere.shadow.spi.ShadowAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "SQL_HINT"}。
 * SQL hint shadow algorithm.
 */
public final class SQLHintShadowAlgorithm implements HintShadowAlgorithm<Boolean> {
    
    /**
     * 此方法实现 {@link HintShadowAlgorithm#isShadow} 定义的契约.
     */
    @Override
    public boolean isShadow(final Collection<String> shadowTableNames, final PreciseHintShadowValue<Boolean> hintShadowValue) {
        return (ShadowOperationType.HINT_MATCH == hintShadowValue.getShadowOperationType() || shadowTableNames.contains(hintShadowValue.getLogicTableName())) && hintShadowValue.getValue();
    }
    
    /**
     * 此实现的类型标识为 {@code "SQL_HINT"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "SQL_HINT";
    }
}

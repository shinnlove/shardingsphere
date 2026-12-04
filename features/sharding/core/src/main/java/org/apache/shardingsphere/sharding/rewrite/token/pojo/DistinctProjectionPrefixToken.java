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

package org.apache.shardingsphere.sharding.rewrite.token.pojo;

import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Attachable;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;

/**
 * 由 {@link org.apache.shardingsphere.sharding.rewrite.token.generator.impl.ShardingDistinctProjectionPrefixTokenGenerator#generateSQLToken} 构造。调用方可通过 {@link SQLToken} 的契约使用该实现。
 * Distinct projection prefix token.
 */
public final class DistinctProjectionPrefixToken extends SQLToken implements Attachable {
    
    public DistinctProjectionPrefixToken(final int startIndex) {
        super(startIndex);
    }
    
    /**
     * 取得片段结束位置.
     *
     * @see SQLToken#getStopIndex
     */
    @Override
    public int getStopIndex() {
        return getStartIndex();
    }
    
    /**
     * 返回固定值 {@code "DISTINCT "}.
     */
    @Override
    public String toString() {
        return "DISTINCT ";
    }
}

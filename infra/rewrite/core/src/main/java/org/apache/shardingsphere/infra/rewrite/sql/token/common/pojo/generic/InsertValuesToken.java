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

package org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic;

import lombok.Getter;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;

import java.util.LinkedList;
import java.util.List;

/**
 * SQL 改写中的{@code InsertValuesToken}，保存片段结束位置、{@code insertValues}。
 * Insert values token.
 */
@Getter
public abstract class InsertValuesToken extends SQLToken implements Substitutable {
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final List<InsertValue> insertValues;
    
    /**
     * 由 {@code new LinkedList<>()} 初始化 {@code insertValues}.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     */
    protected InsertValuesToken(final int startIndex, final int stopIndex) {
        super(startIndex);
        this.stopIndex = stopIndex;
        insertValues = new LinkedList<>();
    }
}

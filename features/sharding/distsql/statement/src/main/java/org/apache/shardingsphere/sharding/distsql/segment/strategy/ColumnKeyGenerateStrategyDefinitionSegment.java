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

package org.apache.shardingsphere.sharding.distsql.segment.strategy;

import lombok.Getter;
import org.apache.shardingsphere.distsql.segment.AlgorithmSegment;

/**
 * 数据分片中的{@code ColumnKeyGenerateStrategyDefinitionSegment}，保存表名、列名。
 * Column key generate strategy definition segment.
 */
@Getter
public final class ColumnKeyGenerateStrategyDefinitionSegment extends AbstractKeyGenerateStrategyDefinitionSegment {
    
    private final String tableName;
    
    private final String columnName;
    
    /**
     * 构造时同时保存表名与列名.
     *
     * @param tableName 表名
     * @param columnName 列名
     * @param keyGeneratorName 主键生成器名称
     * @param algorithmSegment 算法片段
     */
    public ColumnKeyGenerateStrategyDefinitionSegment(final String tableName, final String columnName, final String keyGeneratorName, final AlgorithmSegment algorithmSegment) {
        super(keyGeneratorName, algorithmSegment);
        this.tableName = tableName;
        this.columnName = columnName;
    }
}

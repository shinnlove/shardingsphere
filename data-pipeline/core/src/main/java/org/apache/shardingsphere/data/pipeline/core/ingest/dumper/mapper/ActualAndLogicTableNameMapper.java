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

package org.apache.shardingsphere.data.pipeline.core.ingest.dumper.mapper;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.infra.metadata.identifier.ShardingSphereIdentifier;

import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.core.datanode.JobDataNodeLineConvertUtils#buildTableNameMapper} 构造。
 * Actual table name and logic table name mapper.
 */
@RequiredArgsConstructor
@Getter
@ToString
public final class ActualAndLogicTableNameMapper {
    
    private final Map<ShardingSphereIdentifier, ShardingSphereIdentifier> tableNameMap;
    
    /**
     * 取得SQL 中使用的逻辑表名。
     * Get logic table name.
     *
     * @param actualTableName 实际表名 (actual table name)
     * @return logic table name
     */
    public ShardingSphereIdentifier getLogicTableName(final String actualTableName) {
        return tableNameMap.get(new ShardingSphereIdentifier(actualTableName));
    }
    
    /**
     * 检查是否包含表。
     * Whether contains table.
     *
     * @param actualTableName 实际表名 (actual table name)
     * @return contains or not
     */
    public boolean containsTable(final String actualTableName) {
        return tableNameMap.containsKey(new ShardingSphereIdentifier(actualTableName));
    }
}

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

package org.apache.shardingsphere.encrypt.rewrite.condition;

import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;

import java.util.Map;

/**
 * 定义 列加密中的扩展契约。可从实现 {@link org.apache.shardingsphere.encrypt.rewrite.condition.impl.EncryptInCondition} 进入具体处理。
 * Encrypt condition.
 */
public interface EncryptCondition {
    
    /**
     * 取得列片段。
     * Get column segment.
     *
     * @return column segment
     */
    ColumnSegment getColumnSegment();
    
    /**
     * 取得表名。
     * Get table name.
     *
     * @return table name
     */
    String getTableName();
    
    /**
     * 取得片段起始位置。
     * Get start index.
     *
     * @return start index
     */
    int getStartIndex();
    
    /**
     * 取得片段结束位置。
     * Get stop index.
     *
     * @return stop index
     */
    int getStopIndex();
    
    /**
     * 取得位置索引映射。
     * Get position index map.
     *
     * @return position index map
     */
    Map<Integer, Integer> getPositionIndexMap();
    
    /**
     * 取得位置值映射。
     * Get position value map.
     *
     * @return position value map
     */
    Map<Integer, Object> getPositionValueMap();
}

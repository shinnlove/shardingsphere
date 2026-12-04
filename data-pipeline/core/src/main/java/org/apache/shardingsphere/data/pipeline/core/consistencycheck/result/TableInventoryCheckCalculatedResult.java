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

package org.apache.shardingsphere.data.pipeline.core.consistencycheck.result;

import java.util.Optional;

/**
 * 定义 数据管道中的扩展契约。可从实现 {@link RecordTableInventoryCheckCalculatedResult} 进入具体处理。
 * Table inventory check calculated result.
 */
public interface TableInventoryCheckCalculatedResult {
    
    /**
     * 取得最大唯一键值。
     * Get max unique key value.
     *
     * @return max unique key value
     */
    Optional<Object> getMaxUniqueKeyValue();
    
    /**
     * 取得记录集合数量。
     * Get records count.
     *
     * @return records count
     */
    int getRecordsCount();
}

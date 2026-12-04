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

package org.apache.shardingsphere.data.pipeline.core.consistencycheck.table;

import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.TableInventoryCheckCalculatedResult;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.table.calculator.CRC32TableInventoryCheckCalculator;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.calculator.TableInventoryCalculator;
import org.apache.shardingsphere.data.pipeline.core.util.DatabaseTypeUtils;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.spi.annotation.SPIDescription;

import java.util.Collection;

/**
 * 通过 {@link TableDataConsistencyChecker} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "CRC32_MATCH"}。
 * CRC32 match table data consistency checker.
 */
@SPIDescription("Match CRC32 of records.")
public final class CRC32MatchTableDataConsistencyChecker implements TableDataConsistencyChecker {
    
    /**
     * 创建 {@code CRC32MatchTableInventoryChecker} 作为返回值.
     *
     * @see TableDataConsistencyChecker#buildTableInventoryChecker
     */
    @Override
    public TableInventoryChecker buildTableInventoryChecker(final TableInventoryCheckParameter param) {
        return new CRC32MatchTableInventoryChecker(param);
    }
    
    /**
     * 取 {@code DatabaseTypeUtils.getTypeAndBranchTypes} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseSupportedTypedSPI#getSupportedDatabaseTypes
     */
    @Override
    public Collection<DatabaseType> getSupportedDatabaseTypes() {
        return DatabaseTypeUtils.getTypeAndBranchTypes("MySQL");
    }
    
    /**
     * 此实现的关闭钩子为空，调用时不释放其他资源.
     */
    @Override
    public void close() {
    }
    
    /**
     * 此实现的类型标识为 {@code "CRC32_MATCH"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "CRC32_MATCH";
    }
    
    /**
     * 扩展 {@link MatchingTableInventoryChecker}，提供 {@code CRC32MatchTableInventoryChecker} 的专用实现.
     */
    private static final class CRC32MatchTableInventoryChecker extends MatchingTableInventoryChecker {
        
        CRC32MatchTableInventoryChecker(final TableInventoryCheckParameter param) {
            super(param);
        }
        
        /**
         * 创建 {@link CRC32TableInventoryCheckCalculator} 作为返回值.
         *
         * @see MatchingTableInventoryChecker#buildSingleTableInventoryCalculator
         */
        @Override
        protected TableInventoryCalculator<TableInventoryCheckCalculatedResult> buildSingleTableInventoryCalculator() {
            return new CRC32TableInventoryCheckCalculator();
        }
    }
}

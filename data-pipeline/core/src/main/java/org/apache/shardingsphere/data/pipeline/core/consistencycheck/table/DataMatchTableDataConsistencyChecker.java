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

import com.google.common.base.Strings;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.TableDataConsistencyCheckIgnoredType;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.TableDataConsistencyCheckResult;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.result.TableInventoryCheckCalculatedResult;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.table.calculator.RecordTableInventoryCheckCalculator;
import org.apache.shardingsphere.data.pipeline.core.exception.param.PipelineInvalidParameterException;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.StreamingRangeType;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.calculator.TableInventoryCalculator;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.infra.spi.annotation.SPIDescription;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.Properties;

/**
 * 通过 {@link TableDataConsistencyChecker} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "DATA_MATCH"}。
 * Data match table data consistency checker.
 */
@SPIDescription("Match raw data of records.")
public final class DataMatchTableDataConsistencyChecker implements TableDataConsistencyChecker {
    
    private static final String CHUNK_SIZE_KEY = "chunk-size";
    
    private static final String STREAMING_RANGE_TYPE_KEY = "streaming-range-type";
    
    private static final int DEFAULT_CHUNK_SIZE = 1000;
    
    private static final StreamingRangeType DEFAULT_STREAMING_RANGE_TYPE = StreamingRangeType.SMALL;
    
    private int chunkSize;
    
    private StreamingRangeType streamingRangeType;
    
    /**
     * 从配置属性初始化本实现需要的运行参数.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public void init(final Properties props) {
        chunkSize = getChunkSize(props);
        streamingRangeType = getStreamingRangeType(props);
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(chunkSizeText)}时返回 {@code DEFAULT_CHUNK_SIZE}.
     *
     * @param props 配置属性
     * @return 结果
     * @throws PipelineInvalidParameterException 命中方法体中的异常分支
     */
    private int getChunkSize(final Properties props) {
        String chunkSizeText = props.getProperty(CHUNK_SIZE_KEY);
        if (Strings.isNullOrEmpty(chunkSizeText)) {
            return DEFAULT_CHUNK_SIZE;
        }
        int result;
        try {
            result = Integer.parseInt(chunkSizeText);
        } catch (final NumberFormatException ignore) {
            throw new PipelineInvalidParameterException("'chunk-size' is not a valid number: `" + chunkSizeText + "`");
        }
        if (result <= 0) {
            throw new PipelineInvalidParameterException("Invalid 'chunk-size' value: `" + result + "`, it should be a positive integer.");
        }
        return result;
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(streamingRangeTypeText)}时返回 {@code DEFAULT_STREAMING_RANGE_TYPE}.
     *
     * @param props 配置属性
     * @return {@code StreamingRangeType} 类型的结果
     * @throws PipelineInvalidParameterException 命中方法体中的异常分支
     */
    private StreamingRangeType getStreamingRangeType(final Properties props) {
        String streamingRangeTypeText = props.getProperty(STREAMING_RANGE_TYPE_KEY);
        if (Strings.isNullOrEmpty(streamingRangeTypeText)) {
            return DEFAULT_STREAMING_RANGE_TYPE;
        }
        try {
            return StreamingRangeType.valueOf(streamingRangeTypeText.toUpperCase());
        } catch (final IllegalArgumentException ex) {
            throw new PipelineInvalidParameterException("Invalid 'streaming-range-type' value: `" + streamingRangeTypeText
                    + "`, expected values are " + Arrays.toString(StreamingRangeType.values()));
        }
    }
    
    /**
     * 创建 {@code DataMatchTableInventoryChecker} 作为返回值.
     *
     * @see TableDataConsistencyChecker#buildTableInventoryChecker
     */
    @Override
    public TableInventoryChecker buildTableInventoryChecker(final TableInventoryCheckParameter param) {
        return new DataMatchTableInventoryChecker(param, chunkSize, streamingRangeType);
    }
    
    /**
     * 取 {@code ShardingSphereServiceLoader.getServiceInstances} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseSupportedTypedSPI#getSupportedDatabaseTypes
     */
    @Override
    public Collection<DatabaseType> getSupportedDatabaseTypes() {
        return ShardingSphereServiceLoader.getServiceInstances(DatabaseType.class);
    }
    
    /**
     * 此实现的关闭钩子为空，调用时不释放其他资源.
     */
    @Override
    public void close() {
    }
    
    /**
     * 此实现的类型标识为 {@code "DATA_MATCH"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "DATA_MATCH";
    }
    
    /**
     * 数据管道中的{@code DataMatchTableInventoryChecker}，保存{@code chunkSize}、{@code streamingRangeType}.
     */
    private static final class DataMatchTableInventoryChecker extends MatchingTableInventoryChecker {
        
        private final int chunkSize;
        
        private final StreamingRangeType streamingRangeType;
        
        DataMatchTableInventoryChecker(final TableInventoryCheckParameter param, final int chunkSize, final StreamingRangeType streamingRangeType) {
            super(param);
            this.chunkSize = chunkSize;
            this.streamingRangeType = streamingRangeType;
        }
        
        /**
         * 处理 {@code preCheck} 时使用 {@link TableDataConsistencyCheckResult}.
         *
         * @see TableInventoryChecker#preCheck
         */
        @Override
        public Optional<TableDataConsistencyCheckResult> preCheck() {
            if (getParam().getUniqueKeys().isEmpty()) {
                return Optional.of(new TableDataConsistencyCheckResult(TableDataConsistencyCheckIgnoredType.NO_UNIQUE_KEY));
            }
            return Optional.empty();
        }
        
        /**
         * 创建 {@link RecordTableInventoryCheckCalculator} 作为返回值.
         *
         * @see MatchingTableInventoryChecker#buildSingleTableInventoryCalculator
         */
        @Override
        protected TableInventoryCalculator<TableInventoryCheckCalculatedResult> buildSingleTableInventoryCalculator() {
            return new RecordTableInventoryCheckCalculator(chunkSize, streamingRangeType);
        }
    }
}

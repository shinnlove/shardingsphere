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

package org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.handler.query;

import org.apache.shardingsphere.data.pipeline.core.context.PipelineContextKey;
import org.apache.shardingsphere.data.pipeline.core.job.service.PipelineJobManager;
import org.apache.shardingsphere.data.pipeline.core.pojo.PipelineJobInfo;
import org.apache.shardingsphere.data.pipeline.scenario.migration.MigrationJobType;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.queryable.ShowMigrationListStatement;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.elasticjob.lite.lifecycle.domain.ShardingInfo;
import org.apache.shardingsphere.infra.instance.metadata.InstanceType;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 执行与 {@link ShowMigrationListStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show migration list executor.
 */
public final class ShowMigrationListExecutor implements DistSQLQueryExecutor<ShowMigrationListStatement> {
    
    private final PipelineJobManager pipelineJobManager = new PipelineJobManager(new MigrationJobType());
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowMigrationListStatement sqlStatement) {
        return Arrays.asList("id", "tables", "active", "create_time", "stop_time", "job_item_count", "job_sharding_nodes");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowMigrationListStatement sqlStatement, final ContextManager contextManager) {
        PipelineContextKey contextKey = new PipelineContextKey(InstanceType.PROXY);
        return pipelineJobManager.getJobInfos(contextKey).stream().map(each -> getRow(contextKey, each)).collect(Collectors.toList());
    }
    
    /**
     * 取得行.
     *
     * @param contextKey 上下文键
     * @param jobInfo 作业信息
     * @return 行
     */
    private LocalDataQueryResultRow getRow(final PipelineContextKey contextKey, final PipelineJobInfo jobInfo) {
        boolean active = jobInfo.getMetaData().isActive();
        String jobShardingNodes = active ? getJobShardingNodes(contextKey, jobInfo.getMetaData().getJobId()) : "";
        return new LocalDataQueryResultRow(jobInfo.getMetaData().getJobId(), jobInfo.getTarget().getTableName(), active, jobInfo.getMetaData().getCreateTime(),
                jobInfo.getMetaData().getStopTime(), jobInfo.getMetaData().getJobItemCount(), jobShardingNodes);
    }
    
    /**
     * 取得作业分片节点集合.
     *
     * @param contextKey 上下文键
     * @param jobId 作业标识
     * @return 用于展示的作业分片节点文本
     */
    private String getJobShardingNodes(final PipelineContextKey contextKey, final String jobId) {
        Collection<ShardingInfo> shardingInfos;
        try {
            shardingInfos = pipelineJobManager.getJobShardingInfos(contextKey, jobId);
            // CHECKSTYLE:OFF
        } catch (final RuntimeException ignored) {
            // CHECKSTYLE:ON
            return "";
        }
        return shardingInfos.isEmpty() ? "" : getJobShardingNodes(shardingInfos);
    }
    
    /**
     * 取得作业分片节点集合.
     *
     * @param shardingInfos sharding infos
     * @return 用于展示的作业分片节点文本
     */
    private String getJobShardingNodes(final Collection<ShardingInfo> shardingInfos) {
        return 1 == shardingInfos.size()
                ? shardingInfos.iterator().next().getInstanceId()
                : shardingInfos.stream().map(each -> each.getItem() + "=" + each.getInstanceId()).collect(Collectors.joining(","));
    }
    
    /**
     * 此实现的类型标识为 {@code ShowMigrationListStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowMigrationListStatement> getType() {
        return ShowMigrationListStatement.class;
    }
}

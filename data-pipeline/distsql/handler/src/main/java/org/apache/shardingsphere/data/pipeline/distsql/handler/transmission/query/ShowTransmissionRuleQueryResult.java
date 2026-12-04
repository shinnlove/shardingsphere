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

package org.apache.shardingsphere.data.pipeline.distsql.handler.transmission.query;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineContextKey;
import org.apache.shardingsphere.data.pipeline.core.job.progress.config.PipelineProcessConfiguration;
import org.apache.shardingsphere.data.pipeline.core.job.progress.config.PipelineProcessConfigurationUtils;
import org.apache.shardingsphere.data.pipeline.core.metadata.PipelineProcessConfigurationPersistService;
import org.apache.shardingsphere.infra.instance.metadata.InstanceType;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.infra.util.json.JsonEngine;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * 数据管道中的{@code ShowTransmissionRuleQueryResult}，保存{@code jobType}、{@code persistService}。
 * Show transmission rule query result.
 */
@RequiredArgsConstructor
public final class ShowTransmissionRuleQueryResult {
    
    private final String jobType;
    
    private final PipelineProcessConfigurationPersistService persistService = new PipelineProcessConfigurationPersistService();
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取。
     * Get rows.
     *
     * @return query result row
     */
    public Collection<LocalDataQueryResultRow> getRows() {
        PipelineProcessConfiguration processConfig = PipelineProcessConfigurationUtils.fillInDefaultValue(persistService.load(new PipelineContextKey(InstanceType.PROXY), jobType));
        return Collections.singleton(new LocalDataQueryResultRow(getString(processConfig.getRead()), getString(processConfig.getWrite()), getString(processConfig.getStreamChannel())));
    }
    
    /**
     * 取得字符串.
     *
     * @param obj obj
     * @return 字符串
     */
    private String getString(final Object obj) {
        return null == obj ? "" : JsonEngine.marshal(obj);
    }
    
    /**
     * 取得当前对象提供的列名集合。
     * Get column names.
     *
     * @return column names
     */
    public Collection<String> getColumnNames() {
        return Arrays.asList("read", "write", "stream_channel");
    }
}

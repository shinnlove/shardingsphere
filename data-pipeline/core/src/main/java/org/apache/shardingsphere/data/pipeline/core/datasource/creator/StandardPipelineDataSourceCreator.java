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

package org.apache.shardingsphere.data.pipeline.core.datasource.creator;

import org.apache.shardingsphere.data.pipeline.api.type.StandardPipelineDataSourceConfiguration;
import org.apache.shardingsphere.data.pipeline.spi.PipelineDataSourceCreator;
import org.apache.shardingsphere.infra.datasource.pool.creator.DataSourcePoolCreator;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;

import javax.sql.DataSource;

/**
 * 通过 {@link PipelineDataSourceCreator} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code StandardPipelineDataSourceConfiguration.TYPE}。
 * Standard pipeline data source creator.
 */
public final class StandardPipelineDataSourceCreator implements PipelineDataSourceCreator {
    
    /**
     * 此方法实现 {@link PipelineDataSourceCreator#create} 定义的契约.
     */
    @Override
    public DataSource create(final Object dataSourceConfig) {
        return DataSourcePoolCreator.create((DataSourcePoolProperties) dataSourceConfig);
    }
    
    /**
     * 此实现的类型标识为 {@code StandardPipelineDataSourceConfiguration.TYPE}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return StandardPipelineDataSourceConfiguration.TYPE;
    }
}

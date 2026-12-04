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

package org.apache.shardingsphere.data.pipeline.opengauss.prepare.datasource;

import org.apache.shardingsphere.data.pipeline.core.preparer.datasource.option.DialectPipelineJobDataSourcePrepareOption;

import java.util.Arrays;
import java.util.Collection;

/**
 * 通过 {@link DialectPipelineJobDataSourcePrepareOption} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * Pipeline job data source prepare option for openGauss.
 */
public final class OpenGaussPipelineJobDataSourcePrepareOption implements DialectPipelineJobDataSourcePrepareOption {
    
    /**
     * 此实现对 {@code isSupportIfNotExistsOnCreateSchema} 的判断固定为 {@code false}.
     *
     * @see DialectPipelineJobDataSourcePrepareOption#isSupportIfNotExistsOnCreateSchema
     */
    @Override
    public boolean isSupportIfNotExistsOnCreateSchema() {
        return false;
    }
    
    /**
     * 取 {@code Arrays.asList} 的返回值作为本次调用结果.
     *
     * @see DialectPipelineJobDataSourcePrepareOption#getIgnoredExceptionMessages
     */
    @Override
    public Collection<String> getIgnoredExceptionMessages() {
        return Arrays.asList("multiple primary keys for table", "already exists");
    }
    
    /**
     * 适用的数据库方言为 {@code "openGauss"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "openGauss";
    }
}

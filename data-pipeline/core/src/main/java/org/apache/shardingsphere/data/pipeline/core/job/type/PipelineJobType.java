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

package org.apache.shardingsphere.data.pipeline.core.job.type;

import com.fasterxml.jackson.annotation.JsonIgnoreType;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.ConsistencyCheckJobItemProgressContext;
import org.apache.shardingsphere.data.pipeline.core.consistencycheck.PipelineDataConsistencyChecker;
import org.apache.shardingsphere.data.pipeline.core.context.TransmissionProcessContext;
import org.apache.shardingsphere.data.pipeline.core.job.config.PipelineJobConfiguration;
import org.apache.shardingsphere.data.pipeline.core.pojo.PipelineJobTarget;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPI;

import java.util.Collection;
import java.util.Collections;

/**
 * 继承 {@link TypedSPI}，声明更具体的接口契约。
 * Pipeline job type.
 * 
 * @param <T> type of pipeline job configuration
 */
@SingletonSPI
@JsonIgnoreType
public interface PipelineJobType<T extends PipelineJobConfiguration> extends TypedSPI {
    
    /**
     * 取得选项。
     * Get pipeline job option.
     *
     * @return pipeline job option
     */
    PipelineJobOption getOption();
    
    /**
     * 取得作业目标。
     * Get pipeline job target.
     *
     * @param jobConfig 作业配置 (pipeline job configuration)
     * @return pipeline job target
     */
    PipelineJobTarget getJobTarget(T jobConfig);
    
    /**
     * 此实现抛出 {@code UnsupportedOperationException}。
     * Build pipeline data consistency checker.
     *
     * @param jobConfig 作业配置 (pipeline job configuration)
     * @param processContext 处理上下文 (process context)
     * @param progressContext 进度上下文 (consistency check job item progress context)
     * @return all logic tables check result
     * @throws UnsupportedOperationException unsupported operation exception
     */
    default PipelineDataConsistencyChecker buildDataConsistencyChecker(final T jobConfig,
                                                                       final TransmissionProcessContext processContext, final ConsistencyCheckJobItemProgressContext progressContext) {
        throw new UnsupportedOperationException("Build data consistency checker is not supported.");
    }
    
    /**
     * 取得类型.
     *
     * @see TypedSPI#getType
     */
    @Override
    String getType();
    
    /**
     * 此方法实现 {@link TypedSPI#getTypeAliases} 定义的契约.
     */
    @Override
    default Collection<Object> getTypeAliases() {
        return Collections.singleton(getOption().getCode());
    }
}

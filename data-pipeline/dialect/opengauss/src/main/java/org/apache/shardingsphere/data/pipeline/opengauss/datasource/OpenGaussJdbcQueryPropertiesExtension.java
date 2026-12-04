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

package org.apache.shardingsphere.data.pipeline.opengauss.datasource;

import org.apache.shardingsphere.data.pipeline.spi.JdbcQueryPropertiesExtension;

import java.util.Properties;

/**
 * 通过 {@link JdbcQueryPropertiesExtension} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * JDBC query properties extension of openGauss.
 */
public final class OpenGaussJdbcQueryPropertiesExtension implements JdbcQueryPropertiesExtension {
    
    private final Properties queryProps = new Properties();
    
    public OpenGaussJdbcQueryPropertiesExtension() {
        queryProps.setProperty("stringtype", "unspecified");
        queryProps.setProperty("bitToString", Boolean.TRUE.toString());
    }
    
    /**
     * 将调用交给 {@code props.putAll}.
     *
     * @see JdbcQueryPropertiesExtension#extendQueryProperties
     */
    @Override
    public void extendQueryProperties(final Properties props) {
        props.putAll(queryProps);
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

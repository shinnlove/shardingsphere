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

package org.apache.shardingsphere.infra.instance.metadata;

/**
 * 定义 扩展契约。可从实现 {@link org.apache.shardingsphere.infra.instance.metadata.jdbc.JDBCInstanceMetaData} 进入具体处理。
 * Instance meta data.
 */
public interface InstanceMetaData {
    
    /**
     * 取得标识。
     * Get instance ID.
     *
     * @return instance ID
     */
    String getId();
    
    /**
     * 取得类型。
     * Get instance type.
     *
     * @return instance type
     */
    InstanceType getType();
    
    /**
     * Get IP.
     *
     * @return IP
     */
    String getIp();
    
    /**
     * 取得属性集合。
     * Get attributes.
     *
     * @return attributes
     */
    String getAttributes();
    
    /**
     * 取得版本。
     * Get version.
     *
     * @return version
     */
    String getVersion();
    
    /**
     * 返回固定值 {@code ""}。
     * Get database name.
     *
     * @return database name
     */
    default String getDatabaseName() {
        return "";
    }
}

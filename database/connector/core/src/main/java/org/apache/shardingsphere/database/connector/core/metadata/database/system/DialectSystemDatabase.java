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

package org.apache.shardingsphere.database.connector.core.metadata.database.system;

import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;

import java.util.Collection;

/**
 * 继承 {@link DatabaseTypedSPI}，声明更具体的接口契约。
 * Dialect system database.
 */
@SingletonSPI
public interface DialectSystemDatabase extends DatabaseTypedSPI {
    
    /**
     * 取得系统数据库集合。
     * Get system databases.
     *
     * @return system databases
     */
    Collection<String> getSystemDatabases();
    
    /**
     * 取得系统Schema集合。
     * Get system database schema map.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @return system database schema map
     */
    Collection<String> getSystemSchemas(String databaseName);
    
    /**
     * 取得系统Schema集合。
     * Get system schemas.
     *
     * @return system schemas
     */
    Collection<String> getSystemSchemas();
}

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

package org.apache.shardingsphere.sql.parser.statement.doris.dal;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;

import java.util.Properties;

/**
 * 解析器通过 {@code DorisCreateResourceStatement} 表示该类语句。解析结果中的{@code resourceName}、{@code properties} 由这个节点保存。
 * Create resource statement for Doris.
 */
@Getter
public final class DorisCreateResourceStatement extends DALStatement {
    
    private final String resourceName;
    
    private final Properties properties;
    
    /**
     * 将数据库方言传给 {@code DALStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param resourceName 资源名称
     * @param properties 属性集合
     */
    public DorisCreateResourceStatement(final DatabaseType databaseType, final String resourceName, final Properties properties) {
        super(databaseType);
        this.resourceName = resourceName;
        this.properties = properties;
    }
}

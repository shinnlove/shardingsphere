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

package org.apache.shardingsphere.infra.metadata.database.schema;

import org.apache.shardingsphere.infra.metadata.identifier.ShardingSphereIdentifier;

import java.util.Objects;

/**
 * {@code QualifiedTable}，保存Schema 名称、表名。
 * Qualified table.
 */
public final class QualifiedTable {
    
    private final ShardingSphereIdentifier schemaName;
    
    private final ShardingSphereIdentifier tableName;
    
    /**
     * 初始化 {@code schemaName}，由 {@code ShardingSphereIdentifier} 承担该对象内的相应职责.
     *
     * @param schemaName Schema 名称
     * @param tableName 表名
     */
    public QualifiedTable(final String schemaName, final String tableName) {
        this.schemaName = new ShardingSphereIdentifier(schemaName);
        this.tableName = new ShardingSphereIdentifier(tableName);
    }
    
    /**
     * 取 {@code schemaName.getValue} 的返回值作为本次调用结果。
     * Get schema name.
     *
     * @return schema name
     */
    public String getSchemaName() {
        return schemaName.getValue();
    }
    
    /**
     * 取 {@code tableName.getValue} 的返回值作为本次调用结果。
     * Get table name.
     *
     * @return table name
     */
    public String getTableName() {
        return tableName.getValue();
    }
    
    /**
     * Get qualified table name.
     *
     * @return qualified table name
     */
    public String format() {
        return null == getSchemaName() ? getTableName() : String.join(".", getSchemaName(), getTableName());
    }
    
    /**
     * 满足 {@code null == o || getClass() != o.getClass()}时返回 {@code false}.
     */
    @Override
    public boolean equals(final Object o) {
        if (null == o || getClass() != o.getClass()) {
            return false;
        }
        QualifiedTable that = (QualifiedTable) o;
        return Objects.equals(null == schemaName.getValue() ? null : schemaName, null == that.schemaName.getValue() ? null : that.schemaName)
                && Objects.equals(null == tableName.getValue() ? null : tableName, null == that.tableName.getValue() ? null : that.tableName);
    }
    
    /**
     * 取 {@code Objects.hash} 的返回值作为本次调用结果.
     */
    @Override
    public int hashCode() {
        return Objects.hash(schemaName, tableName);
    }
    
    /**
     * 取 {@code format} 的返回值作为本次调用结果.
     */
    @Override
    public String toString() {
        return format();
    }
}

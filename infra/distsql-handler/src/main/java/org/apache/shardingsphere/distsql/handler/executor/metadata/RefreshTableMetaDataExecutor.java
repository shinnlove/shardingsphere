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

package org.apache.shardingsphere.distsql.handler.executor.metadata;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorDatabaseAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.DistSQLUpdateExecutor;
import org.apache.shardingsphere.distsql.statement.type.ral.updatable.RefreshTableMetaDataStatement;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.SchemaNotFoundException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.TableNotFoundException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.EmptyStorageUnitException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.MissingRequiredStorageUnitsException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collections;
import java.util.Map;

/**
 * 执行与 {@link RefreshTableMetaDataStatement} 对应的 DistSQL 管理操作。通过 {@link DistSQLUpdateExecutor} 的 SPI 描述文件注册。
 * Refresh table meta data executor.
 */
@Setter
public final class RefreshTableMetaDataExecutor implements DistSQLUpdateExecutor<RefreshTableMetaDataStatement>, DistSQLExecutorDatabaseAware {
    
    private ShardingSphereDatabase database;
    
    /**
     * 此方法实现 {@link DistSQLUpdateExecutor#executeUpdate} 定义的契约.
     */
    @Override
    public void executeUpdate(final RefreshTableMetaDataStatement sqlStatement, final ContextManager contextManager) {
        IdentifierValue schemaName = getSchemaName(sqlStatement);
        ShardingSphereSchema schema = checkBeforeUpdate(sqlStatement, schemaName);
        if (sqlStatement.getStorageUnitName().isPresent()) {
            String actualSchemaName = schema.getName();
            if (sqlStatement.getTableName().isPresent()) {
                contextManager.reloadTable(database, actualSchemaName, sqlStatement.getStorageUnitName().get(), sqlStatement.getTableName().get());
            } else {
                contextManager.reloadSchema(database, actualSchemaName, sqlStatement.getStorageUnitName().get());
            }
            return;
        }
        if (sqlStatement.getTableName().isPresent()) {
            contextManager.reloadTable(database, schema.getName(), sqlStatement.getTableName().get());
        } else {
            contextManager.reloadDatabase(database);
        }
    }
    
    /**
     * 取得Schema名.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return Schema名
     */
    private IdentifierValue getSchemaName(final RefreshTableMetaDataStatement sqlStatement) {
        return sqlStatement.getSchemaName().orElseGet(() -> new IdentifierValue(database.getDefaultSchemaName()));
    }
    
    /**
     * 执行更新前的规则约束检查.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param schemaName Schema 名称
     * @return 结果
     */
    private ShardingSphereSchema checkBeforeUpdate(final RefreshTableMetaDataStatement sqlStatement, final IdentifierValue schemaName) {
        checkStorageUnit(database.getResourceMetaData().getStorageUnits(), sqlStatement);
        ShardingSphereSchema result = checkSchema(schemaName);
        checkTable(sqlStatement, result);
        return result;
    }
    
    /**
     * 检查存储单元.
     *
     * @param storageUnits 存储单元集合
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void checkStorageUnit(final Map<String, StorageUnit> storageUnits, final RefreshTableMetaDataStatement sqlStatement) {
        ShardingSpherePreconditions.checkNotEmpty(storageUnits, () -> new EmptyStorageUnitException(database.getName()));
        if (sqlStatement.getStorageUnitName().isPresent()) {
            String storageUnitName = sqlStatement.getStorageUnitName().get();
            ShardingSpherePreconditions.checkContainsKey(storageUnits, storageUnitName, () -> new MissingRequiredStorageUnitsException(database.getName(), Collections.singleton(storageUnitName)));
        }
    }
    
    /**
     * 检查Schema.
     *
     * @param schemaName Schema 名称
     * @return 结果
     */
    private ShardingSphereSchema checkSchema(final IdentifierValue schemaName) {
        ShardingSphereSchema result = database.getSchema(schemaName);
        ShardingSpherePreconditions.checkNotNull(result, () -> new SchemaNotFoundException(schemaName.getValue()));
        return result;
    }
    
    /**
     * 检查表.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param schema Schema
     */
    private void checkTable(final RefreshTableMetaDataStatement sqlStatement, final ShardingSphereSchema schema) {
        if (sqlStatement.getTableName().isPresent()) {
            IdentifierValue tableName = sqlStatement.getTableName().get();
            ShardingSpherePreconditions.checkState(schema.containsTable(tableName), () -> new TableNotFoundException(tableName.getValue()));
        }
    }
    
    /**
     * 此实现的类型标识为 {@code RefreshTableMetaDataStatement.class}.
     *
     * @see DistSQLUpdateExecutor#getType
     */
    @Override
    public Class<RefreshTableMetaDataStatement> getType() {
        return RefreshTableMetaDataStatement.class;
    }
}

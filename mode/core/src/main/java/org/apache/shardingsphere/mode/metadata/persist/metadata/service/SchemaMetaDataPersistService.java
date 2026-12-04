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

package org.apache.shardingsphere.mode.metadata.persist.metadata.service;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.schema.manager.GenericSchemaManager;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.mode.node.path.engine.generator.NodePathGenerator;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.schema.SchemaMetaDataNodePath;
import org.apache.shardingsphere.mode.spi.repository.PersistRepository;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * 运行模式与元数据治理中的{@code SchemaMetaDataPersistService}，保存持久化仓库、{@code tableMetaDataPersistService}、{@code viewMetaDataPersistService}。
 * Schema meta data persist service.
 */
@RequiredArgsConstructor
public final class SchemaMetaDataPersistService {
    
    private final PersistRepository repository;
    
    private final TableMetaDataPersistService tableMetaDataPersistService;
    
    private final ViewMetaDataPersistService viewMetaDataPersistService;
    
    /**
     * 将调用交给 {@code repository.persist}。
     * Add schema.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (to be added schema name)
     */
    public void add(final String databaseName, final String schemaName) {
        repository.persist(NodePathGenerator.toPath(new SchemaMetaDataNodePath(databaseName, schemaName)), "");
    }
    
    /**
     * 将调用交给 {@code repository.delete}。
     * Drop schema.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (to be dropped schema name)
     */
    public void drop(final String databaseName, final String schemaName) {
        repository.delete(NodePathGenerator.toPath(new SchemaMetaDataNodePath(databaseName, schemaName)));
    }
    
    /**
     * 处理 {@code alterByRefresh} 时使用 {@link ShardingSphereSchema}。
     * Alter schema by refresh.
     *
     * @param databaseName 逻辑数据库名称 (to be altered database name)
     * @param schema Schema (to be altered schema)
     */
    public void alterByRefresh(final String databaseName, final ShardingSphereSchema schema) {
        String schemaName = schema.getName();
        if (schema.isEmpty()) {
            add(databaseName, schemaName);
        }
        ShardingSphereSchema currentSchema = new ShardingSphereSchema(schemaName, schema.getProtocolType(), tableMetaDataPersistService.load(databaseName, schemaName), Collections.emptyList());
        tableMetaDataPersistService.persist(databaseName, schemaName, GenericSchemaManager.getToBeAddedTables(schema, currentSchema));
        GenericSchemaManager.getToBeDroppedTables(schema, currentSchema).forEach(each -> tableMetaDataPersistService.drop(databaseName, schemaName, each.getName()));
    }
    
    /**
     * 本方法包含 {@link SchemaMetaDataNodePath}、{@link ShardingSphereSchema} 的构造逻辑。
     * Load schemas.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param protocolType 对外使用的数据库协议类型 (protocol type)
     * @return schemas
     */
    public Collection<ShardingSphereSchema> load(final String databaseName, final DatabaseType protocolType) {
        return repository.getChildrenKeys(NodePathGenerator.toPath(new SchemaMetaDataNodePath(databaseName, null))).stream()
                .map(each -> new ShardingSphereSchema(each, protocolType, tableMetaDataPersistService.load(databaseName, each), viewMetaDataPersistService.load(databaseName, each)))
                .collect(Collectors.toList());
    }
}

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

import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereTable;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.infra.yaml.schema.pojo.YamlShardingSphereTable;
import org.apache.shardingsphere.infra.yaml.schema.swapper.YamlTableSwapper;
import org.apache.shardingsphere.mode.metadata.persist.version.VersionPersistService;
import org.apache.shardingsphere.mode.node.path.engine.generator.NodePathGenerator;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.schema.TableMetaDataNodePath;
import org.apache.shardingsphere.mode.node.path.version.VersionNodePath;
import org.apache.shardingsphere.mode.spi.repository.PersistRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 运行模式与元数据治理中的{@code TableMetaDataPersistService}，保存持久化仓库、{@code versionPersistService}、{@code swapper}。
 * Table meta data persist enabled service.
 */
@RequiredArgsConstructor
public final class TableMetaDataPersistService {
    
    private final PersistRepository repository;
    
    private final VersionPersistService versionPersistService;
    
    private final YamlTableSwapper swapper = new YamlTableSwapper();
    
    /**
     * 可在本方法内定位到 {@link TableMetaDataNodePath} 的构造表达式.
     * Load table meta data.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @return table meta data
     */
    public Collection<ShardingSphereTable> load(final String databaseName, final String schemaName) {
        return repository.getChildrenKeys(NodePathGenerator.toPath(new TableMetaDataNodePath(databaseName, schemaName, null))).stream()
                .map(each -> loadByPath(databaseName, schemaName, each))
                .filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
    }
    
    /**
     * 取 {@code loadByPath} 的返回值作为本次调用结果。
     * Load table meta data.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     * @return table meta data
     */
    public Optional<ShardingSphereTable> load(final String databaseName, final String schemaName, final String tableName) {
        return loadByPath(databaseName, schemaName, tableName);
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(activeVersion)}时返回 {@code Optional.empty()}.
     *
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<ShardingSphereTable> loadByPath(final String databaseName, final String schemaName, final String tableName) {
        VersionNodePath versionNodePath = new VersionNodePath(new TableMetaDataNodePath(databaseName, schemaName, tableName));
        String activeVersion = repository.query(versionNodePath.getActiveVersionPath());
        if (Strings.isNullOrEmpty(activeVersion)) {
            return Optional.empty();
        }
        String tableContent = repository.query(versionNodePath.getVersionPath(Integer.parseInt(activeVersion)));
        if (Strings.isNullOrEmpty(tableContent)) {
            return Optional.empty();
        }
        return Optional.of(swapper.swapToObject(YamlEngine.unmarshal(tableContent, YamlShardingSphereTable.class)));
    }
    
    /**
     * Persist table meta data.
     *
     * @param databaseName database name
     * @param schemaName schema name
     * @param tables table meta data
     */
    public void persist(final String databaseName, final String schemaName, final Collection<ShardingSphereTable> tables) {
        for (ShardingSphereTable each : tables) {
            VersionNodePath versionNodePath = new VersionNodePath(new TableMetaDataNodePath(databaseName, schemaName, each.getName()));
            versionPersistService.persist(versionNodePath, YamlEngine.marshal(swapper.swapToYamlConfiguration(each)));
        }
    }
    
    /**
     * 将调用交给 {@code repository.delete}。
     * Drop table meta data.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @param tableName 表名 (table name)
     */
    public void drop(final String databaseName, final String schemaName, final String tableName) {
        repository.delete(NodePathGenerator.toPath(new TableMetaDataNodePath(databaseName, schemaName, tableName)));
    }
    
    /**
     * 将调用交给 {@code tables.forEach}。
     * Drop table meta data.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @param tables 表集合 (table meta data)
     */
    public void drop(final String databaseName, final String schemaName, final Collection<ShardingSphereTable> tables) {
        tables.forEach(each -> drop(databaseName, schemaName, each.getName()));
    }
}

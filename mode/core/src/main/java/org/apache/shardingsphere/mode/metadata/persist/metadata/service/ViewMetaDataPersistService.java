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
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereView;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.infra.yaml.schema.pojo.YamlShardingSphereView;
import org.apache.shardingsphere.infra.yaml.schema.swapper.YamlViewSwapper;
import org.apache.shardingsphere.mode.metadata.persist.version.VersionPersistService;
import org.apache.shardingsphere.mode.node.path.engine.generator.NodePathGenerator;
import org.apache.shardingsphere.mode.node.path.type.database.metadata.schema.ViewMetaDataNodePath;
import org.apache.shardingsphere.mode.node.path.version.VersionNodePath;
import org.apache.shardingsphere.mode.spi.repository.PersistRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 运行模式与元数据治理中的{@code ViewMetaDataPersistService}，保存持久化仓库、{@code versionPersistService}、{@code swapper}。
 * View meta data persist service.
 */
@RequiredArgsConstructor
public final class ViewMetaDataPersistService {
    
    private final PersistRepository repository;
    
    private final VersionPersistService versionPersistService;
    
    private final YamlViewSwapper swapper = new YamlViewSwapper();
    
    /**
     * 可在本方法内定位到 {@link ViewMetaDataNodePath} 的构造表达式.
     * Load views.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @return loaded views
     */
    public Collection<ShardingSphereView> load(final String databaseName, final String schemaName) {
        return repository.getChildrenKeys(NodePathGenerator.toPath(new ViewMetaDataNodePath(databaseName, schemaName, null))).stream()
                .map(each -> loadByPath(databaseName, schemaName, each))
                .filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
    }
    
    /**
     * 取 {@code loadByPath} 的返回值作为本次调用结果。
     * Load view.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @param viewName view name
     * @return loaded view
     */
    public Optional<ShardingSphereView> load(final String databaseName, final String schemaName, final String viewName) {
        return loadByPath(databaseName, schemaName, viewName);
    }
    
    /**
     * 满足 {@code Strings.isNullOrEmpty(activeVersion)}时返回 {@code Optional.empty()}.
     *
     * @param databaseName 逻辑数据库名称
     * @param schemaName Schema 名称
     * @param viewName view name
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<ShardingSphereView> loadByPath(final String databaseName, final String schemaName, final String viewName) {
        VersionNodePath versionNodePath = new VersionNodePath(new ViewMetaDataNodePath(databaseName, schemaName, viewName));
        String activeVersion = repository.query(versionNodePath.getActiveVersionPath());
        if (Strings.isNullOrEmpty(activeVersion)) {
            return Optional.empty();
        }
        String view = repository.query(versionNodePath.getVersionPath(Integer.parseInt(activeVersion)));
        if (Strings.isNullOrEmpty(view)) {
            return Optional.empty();
        }
        return Optional.of(swapper.swapToObject(YamlEngine.unmarshal(view, YamlShardingSphereView.class)));
    }
    
    /**
     * Persist views.
     *
     * @param databaseName database name
     * @param schemaName schema name
     * @param views views
     */
    public void persist(final String databaseName, final String schemaName, final Collection<ShardingSphereView> views) {
        for (ShardingSphereView each : views) {
            VersionNodePath versionNodePath = new VersionNodePath(new ViewMetaDataNodePath(databaseName, schemaName, each.getName()));
            versionPersistService.persist(versionNodePath, YamlEngine.marshal(swapper.swapToYamlConfiguration(each)));
        }
    }
    
    /**
     * 将调用交给 {@code repository.delete}。
     * Drop view.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param schemaName Schema 名称 (schema name)
     * @param viewName to be dropped view name
     */
    public void drop(final String databaseName, final String schemaName, final String viewName) {
        repository.delete(NodePathGenerator.toPath(new ViewMetaDataNodePath(databaseName, schemaName, viewName)));
    }
}

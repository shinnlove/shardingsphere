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

package org.apache.shardingsphere.infra.metadata.database.schema.model;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContextFactory;
import org.apache.shardingsphere.infra.metadata.identifier.IdentifierIndex;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 由 {@link org.apache.shardingsphere.infra.metadata.database.schema.builder.SystemSchemaBuilder#createSchema} 构造。
 * ShardingSphere schema.
 */
public final class ShardingSphereSchema {
    
    @Getter
    private final String name;
    
    @Getter
    private final DatabaseType protocolType;
    
    private DatabaseIdentifierContext identifierContext;
    
    private IdentifierIndex<ShardingSphereTable> tableIndex;
    
    private IdentifierIndex<ShardingSphereTable> logicalTableIndex;
    
    private IdentifierIndex<ShardingSphereView> viewIndex;
    
    /**
     * 初始化 {@code tableIndex}，由 {@code IdentifierIndex<>} 承担该对象内的相应职责。
     * Construct schema with the temporary default identifier context.
     *
     * <p>TODO(haoran): Replace this fallback with explicit identifier context injection after all schema creation paths migrate.</p>
     *
     * @param name 名称 (schema name)
     * @param protocolType 当前操作使用的数据库协议类型 (protocol type)
     */
    public ShardingSphereSchema(final String name, final DatabaseType protocolType) {
        this.name = name;
        this.protocolType = protocolType;
        identifierContext = DatabaseIdentifierContextFactory.createDefault();
        tableIndex = new IdentifierIndex<>(identifierContext, IdentifierScope.TABLE);
        logicalTableIndex = null;
        viewIndex = new IdentifierIndex<>(identifierContext, IdentifierScope.VIEW);
        tableIndex.rebuild(Collections.emptyMap());
        viewIndex.rebuild(Collections.emptyMap());
    }
    
    /**
     * Construct schema with tables and views by using the temporary default identifier context.
     *
     * <p>TODO(haoran): Replace this fallback with explicit identifier context injection after all schema creation paths migrate.</p>
     *
     * @param name schema name
     * @param protocolType protocol type
     * @param tables tables
     * @param views views
     */
    public ShardingSphereSchema(final String name, final DatabaseType protocolType, final Collection<ShardingSphereTable> tables, final Collection<ShardingSphereView> views) {
        this(name, protocolType);
        Map<String, ShardingSphereTable> tableMap = createTableMap(tables);
        Map<String, ShardingSphereView> viewMap = createViewMap(views);
        tableMap.values().forEach(this::refreshTableIdentifierContext);
        tableIndex.rebuild(tableMap);
        viewIndex.rebuild(viewMap);
    }
    
    /**
     * 取 {@code tableIndex.getAll} 的返回值作为本次调用结果。
     * Get all tables.
     *
     * @return all tables
     */
    public Collection<ShardingSphereTable> getAllTables() {
        return tableIndex.getAll();
    }
    
    /**
     * 满足 {@code physicalMatchedTable.isPresent()}时返回 {@code physicalMatchedTable}。
     * Find table.
     *
     * @param tableName 表名 (table name)
     * @return table
     */
    private Optional<ShardingSphereTable> findTable(final IdentifierValue tableName) {
        Optional<ShardingSphereTable> physicalMatchedTable = tableIndex.find(tableName);
        if (physicalMatchedTable.isPresent()) {
            return physicalMatchedTable;
        }
        if (null == logicalTableIndex) {
            return Optional.empty();
        }
        return logicalTableIndex.find(tableName);
    }
    
    /**
     * 检查是否包含表。
     * Judge whether contains table.
     *
     * @param tableName 表名 (table name)
     * @return contains table or not
     */
    public boolean containsTable(final String tableName) {
        return containsTable(new IdentifierValue(tableName, QuoteCharacter.NONE));
    }
    
    /**
     * 最终按 {@code findTable(tableName).isPresent()} 判断。
     * Judge whether contains table.
     *
     * @param tableName 表名 (table name)
     * @return contains table or not
     */
    public boolean containsTable(final IdentifierValue tableName) {
        return findTable(tableName).isPresent();
    }
    
    /**
     * 取得表。
     * Get table.
     *
     * @param tableName 表名 (table name)
     * @return table
     */
    public ShardingSphereTable getTable(final String tableName) {
        return getTable(new IdentifierValue(tableName, QuoteCharacter.NONE));
    }
    
    /**
     * 取得表。
     * Get table.
     *
     * @param tableName 表名 (table name)
     * @return table
     */
    public ShardingSphereTable getTable(final IdentifierValue tableName) {
        return findTable(tableName).orElse(null);
    }
    
    /**
     * 对 {@code tableIndex} 执行写入键值映射操作。
     * Add table.
     *
     * @param table 表 (table)
     */
    public void putTable(final ShardingSphereTable table) {
        refreshTableIdentifierContext(table);
        tableIndex.put(table.getName(), table);
        if (null != logicalTableIndex) {
            logicalTableIndex.put(table.getName(), table);
        }
    }
    
    /**
     * 移除表。
     * Remove table.
     *
     * @param tableName 表名 (table name)
     */
    public void removeTable(final String tableName) {
        if (null != tableIndex.remove(tableName)) {
            if (null != logicalTableIndex) {
                logicalTableIndex.remove(tableName);
            }
            return;
        }
        Optional<ShardingSphereTable> table = findTable(new IdentifierValue(tableName, QuoteCharacter.NONE));
        if (table.isPresent()) {
            tableIndex.remove(table.get().getName());
            if (null != logicalTableIndex) {
                logicalTableIndex.remove(table.get().getName());
            }
        }
    }
    
    /**
     * 取 {@code viewIndex.getAll} 的返回值作为本次调用结果。
     * Get all views.
     *
     * @return all views
     */
    public Collection<ShardingSphereView> getAllViews() {
        return viewIndex.getAll();
    }
    
    /**
     * 取 {@code viewIndex.find} 的返回值作为本次调用结果。
     * Find view.
     *
     * @param viewName view name
     * @return view
     */
    private Optional<ShardingSphereView> findView(final IdentifierValue viewName) {
        return viewIndex.find(viewName);
    }
    
    /**
     * Judge whether contains view.
     *
     * @param viewName view name
     * @return contains view or not
     */
    public boolean containsView(final String viewName) {
        return containsView(new IdentifierValue(viewName, QuoteCharacter.NONE));
    }
    
    /**
     * 最终按 {@code findView(viewName).isPresent()} 判断。
     * Judge whether contains view.
     *
     * @param viewName view name
     * @return contains view or not
     */
    private boolean containsView(final IdentifierValue viewName) {
        return findView(viewName).isPresent();
    }
    
    /**
     * Get view.
     *
     * @param viewName view name
     * @return view
     */
    public ShardingSphereView getView(final String viewName) {
        return getView(new IdentifierValue(viewName, QuoteCharacter.NONE));
    }
    
    /**
     * Get view.
     *
     * @param viewName view name
     * @return view
     */
    private ShardingSphereView getView(final IdentifierValue viewName) {
        return findView(viewName).orElse(null);
    }
    
    /**
     * 将调用交给 {@code viewIndex.put}。
     * Add view.
     *
     * @param view view
     */
    public void putView(final ShardingSphereView view) {
        viewIndex.put(view.getName(), view);
    }
    
    /**
     * 满足 {@code null != viewIndex.remove(viewName)}时提前结束本次处理。
     * Remove view.
     *
     * @param viewName view name
     */
    public void removeView(final String viewName) {
        if (null != viewIndex.remove(viewName)) {
            return;
        }
        ShardingSphereView view = getView(viewName);
        if (null == view) {
            return;
        }
        viewIndex.remove(view.getName());
    }
    
    /**
     * 刷新标识符上下文。
     * Refresh shared database identifier context.
     *
     * @param identifierContext 标识符上下文 (database identifier context)
     */
    public void refreshIdentifierContext(final DatabaseIdentifierContext identifierContext) {
        this.identifierContext = identifierContext;
        Collection<ShardingSphereTable> tables = new LinkedList<>(tableIndex.getAll());
        tableIndex = new IdentifierIndex<>(identifierContext, IdentifierScope.TABLE);
        logicalTableIndex = createLogicalTableIndex(identifierContext);
        tables.forEach(this::refreshTableIdentifierContext);
        Map<String, ShardingSphereTable> tableMap = createTableMap(tables);
        tableIndex.rebuild(tableMap);
        if (null != logicalTableIndex) {
            logicalTableIndex.rebuild(tableMap);
        }
        Collection<ShardingSphereView> views = new LinkedList<>(viewIndex.getAll());
        viewIndex = new IdentifierIndex<>(identifierContext, IdentifierScope.VIEW);
        viewIndex.rebuild(createViewMap(views));
    }
    
    /**
     * 最终按 {@code containsTable(tableName) && getTable(tableName).containsIndex(indexName)} 判断。
     * Judge whether contains index.
     *
     * @param tableName 表名 (table name)
     * @param indexName 索引名称 (index name)
     * @return contains index or not
     */
    public boolean containsIndex(final String tableName, final String indexName) {
        return containsTable(tableName) && getTable(tableName).containsIndex(indexName);
    }
    
    /**
     * Get visible column names.
     *
     * @param tableName table name
     * @return visible column names
     */
    public List<String> getVisibleColumnNames(final String tableName) {
        return containsTable(tableName) ? getTable(tableName).getVisibleColumns() : Collections.emptyList();
    }
    
    /**
     * Get visible column names.
     *
     * @param tableName table name
     * @return visible column names
     */
    public List<String> getVisibleColumnNames(final IdentifierValue tableName) {
        return containsTable(tableName) ? getTable(tableName).getVisibleColumns() : Collections.emptyList();
    }
    
    /**
     * Get visible column and index map.
     *
     * @param tableName table name
     * @return visible column and index map
     */
    public Map<String, Integer> getVisibleColumnAndIndexMap(final String tableName) {
        return containsTable(tableName) ? getTable(tableName).getVisibleColumnAndIndexMap() : Collections.emptyMap();
    }
    
    /**
     * Get visible column and index map.
     *
     * @param tableName table name
     * @return visible column and index map
     */
    public Map<String, Integer> getVisibleColumnAndIndexMap(final IdentifierValue tableName) {
        return containsTable(tableName) ? getTable(tableName).getVisibleColumnAndIndexMap() : Collections.emptyMap();
    }
    
    /**
     * 最终按 {@code tableIndex.isEmpty() && viewIndex.isEmpty()} 判断。
     * Whether empty schema.
     *
     * @return empty schema or not
     */
    public boolean isEmpty() {
        return tableIndex.isEmpty() && viewIndex.isEmpty();
    }
    
    /**
     * 将调用交给 {@code table.refreshIdentifierContext}.
     *
     * @param table 表
     */
    private void refreshTableIdentifierContext(final ShardingSphereTable table) {
        table.refreshIdentifierContext(identifierContext);
    }
    
    /**
     * 创建表映射.
     *
     * @param tables 表集合
     * @return 按键组织的结果映射
     */
    private Map<String, ShardingSphereTable> createTableMap(final Collection<ShardingSphereTable> tables) {
        return tables.stream().collect(Collectors.toMap(ShardingSphereTable::getName, each -> each, (oldValue, currentValue) -> currentValue,
                () -> new LinkedHashMap<>(tables.size(), 1F)));
    }
    
    private Map<String, ShardingSphereView> createViewMap(final Collection<ShardingSphereView> views) {
        return views.stream().collect(Collectors.toMap(ShardingSphereView::getName, each -> each, (oldValue, currentValue) -> currentValue,
                () -> new LinkedHashMap<>(views.size(), 1F)));
    }
    
    /**
     * 满足 {@code !context.isHeterogeneousTableLookupEnabled()}时返回 {@code null}.
     *
     * @param context 上下文
     * @return {@code IdentifierIndex<ShardingSphereTable>} 类型的结果
     */
    private IdentifierIndex<ShardingSphereTable> createLogicalTableIndex(final DatabaseIdentifierContext context) {
        if (!context.isHeterogeneousTableLookupEnabled()) {
            return null;
        }
        return new IdentifierIndex<>(context, IdentifierScope.LOGICAL_TABLE);
    }
}

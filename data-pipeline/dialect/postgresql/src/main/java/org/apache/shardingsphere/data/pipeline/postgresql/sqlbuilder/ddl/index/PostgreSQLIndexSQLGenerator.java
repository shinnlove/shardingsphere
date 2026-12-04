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

package org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.ddl.index;

import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.ddl.PostgreSQLDDLTemplateExecutor;
import org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.template.PostgreSQLPipelineFreemarkerManager;

import java.sql.Array;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.postgresql.sqlbuilder.PostgreSQLPipelineSQLBuilder#generateCreateIndexSQL} 构造。
 * Index SQL generator for PostgreSQL.
 */
public final class PostgreSQLIndexSQLGenerator {
    
    private static final Integer PG_INDEX_INCLUDE_VERSION = 11;
    
    private final PostgreSQLDDLTemplateExecutor templateExecutor;
    
    public PostgreSQLIndexSQLGenerator(final Connection connection, final int majorVersion, final int minorVersion) {
        templateExecutor = new PostgreSQLDDLTemplateExecutor(connection, majorVersion, minorVersion);
    }
    
    /**
     * Generate create index SQL.
     *
     * @param context context
     * @return generated SQL
     * @throws SQLException SQL exception
     */
    public String generate(final Map<String, Object> context) throws SQLException {
        StringBuilder result = new StringBuilder();
        for (Map<String, Object> each : getIndexNodes(context)) {
            if (!each.containsKey("is_inherited") || !(Boolean) each.get("is_inherited")) {
                result.append(getIndexSQL(context, each));
            }
        }
        return result.toString().trim();
    }
    
    /**
     * 取得索引节点集合.
     *
     * @param context 上下文
     * @return 索引节点集合
     */
    private Collection<Map<String, Object>> getIndexNodes(final Map<String, Object> context) {
        return templateExecutor.executeByTemplate(Collections.singletonMap("tid", context.get("tid")), "component/indexes/%s/nodes.ftl");
    }
    
    /**
     * 取得索引SQL.
     *
     * @param context 上下文
     * @param indexNode 索引节点
     * @return 索引SQL
     * @throws SQLException 处理过程中抛出此异常
     */
    private String getIndexSQL(final Map<String, Object> context, final Map<String, Object> indexNode) throws SQLException {
        Map<String, Object> indexData = getIndexData(context, indexNode);
        appendColumnDetails(indexData, (Long) indexNode.get("oid"));
        if (templateExecutor.getMajorVersion() >= PG_INDEX_INCLUDE_VERSION) {
            Collection<Map<String, Object>> includeDetails = templateExecutor.executeByTemplate(Collections.singletonMap("idx", indexNode.get("oid")), "component/indexes/%s/include_details.ftl");
            indexData.put("include", includeDetails.stream().map(each -> each.get("colname")).collect(Collectors.toCollection(ArrayList::new)));
        }
        return doGenerateIndexSQL(indexData);
    }
    
    /**
     * 取得索引数据.
     *
     * @param context 上下文
     * @param indexNode 索引节点
     * @return 索引数据
     */
    private Map<String, Object> getIndexData(final Map<String, Object> context, final Map<String, Object> indexNode) {
        Collection<Map<String, Object>> indexProps = fetchIndexProperties(context, indexNode);
        Map<String, Object> result = indexProps.iterator().next();
        result.put("schema", context.get("schema"));
        result.put("table", context.get("name"));
        return result;
    }
    
    private Collection<Map<String, Object>> fetchIndexProperties(final Map<String, Object> context, final Map<String, Object> indexNode) {
        Map<String, Object> param = new LinkedHashMap<>(4, 1F);
        param.put("did", context.get("did"));
        param.put("tid", context.get("tid"));
        param.put("idx", indexNode.get("oid"));
        param.put("datlastsysoid", context.get("datlastsysoid"));
        return templateExecutor.executeByTemplate(param, "component/indexes/%s/properties.ftl");
    }
    
    /**
     * 上层入口见 {@link #getIndexSQL}.
     *
     * @param indexData 索引数据
     * @param indexId 索引标识
     * @throws SQLException 处理过程中抛出此异常
     */
    private void appendColumnDetails(final Map<String, Object> indexData, final Long indexId) throws SQLException {
        Collection<Map<String, Object>> columns = new LinkedList<>();
        Collection<String> columnDisplays = new LinkedList<>();
        for (Map<String, Object> each : templateExecutor.executeByTemplate(Collections.singletonMap("idx", indexId), "component/indexes/%s/column_details.ftl")) {
            columns.add(getColumnData(indexData, each));
            columnDisplays.add(getColumnPropertyDisplayData(each, indexData));
        }
        indexData.put("columns", columns);
        indexData.put("columns_csv", String.join(", ", columnDisplays));
    }
    
    /**
     * 取得列数据.
     *
     * @param indexData 索引数据
     * @param columnDetail 列明细
     * @return 列数据
     * @throws SQLException 处理过程中抛出此异常
     */
    private Map<String, Object> getColumnData(final Map<String, Object> indexData, final Map<String, Object> columnDetail) throws SQLException {
        Map<String, Object> result = new LinkedHashMap<>(5, 1F);
        result.put("colname", columnDetail.get("attdef"));
        result.put("collspcname", columnDetail.get("collnspname"));
        result.put("op_class", columnDetail.get("opcname"));
        if ("btree".equals(indexData.get("amname"))) {
            result.put("sort_order", isSortOrder(columnDetail));
            result.put("nulls", isNulls(columnDetail));
        }
        return result;
    }
    
    /**
     * 满足 {@code null == columnDetail.get("options")}时返回 {@code false}.
     *
     * @param columnDetail 列明细
     * @return 条件满足时返回 true
     * @throws SQLException 处理过程中抛出此异常
     */
    private boolean isSortOrder(final Map<String, Object> columnDetail) throws SQLException {
        if (null == columnDetail.get("options")) {
            return false;
        }
        String[] options = (String[]) ((Array) columnDetail.get("options")).getArray();
        return options.length > 0 && "DESC".equals(options[0]);
    }
    
    /**
     * 满足 {@code null == columnDetail.get("options")}时返回 {@code false}.
     *
     * @param columnDetail 列明细
     * @return {@code Object} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private Object isNulls(final Map<String, Object> columnDetail) throws SQLException {
        if (null == columnDetail.get("options")) {
            return false;
        }
        String[] options = (String[]) ((Array) columnDetail.get("options")).getArray();
        return options.length > 1 && options[1].split(" ").length > 1 && "FIRST".equals(options[1].split(" ")[1]);
    }
    
    /**
     * 上层入口见 {@link #appendColumnDetails}.
     *
     * @param columnDetail 列明细
     * @param indexData 索引数据
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private String getColumnPropertyDisplayData(final Map<String, Object> columnDetail, final Map<String, Object> indexData) throws SQLException {
        String result = (String) columnDetail.get("attdef");
        if (null != columnDetail.get("collnspname")) {
            result += " COLLATE " + columnDetail.get("collnspname");
        }
        if (null != columnDetail.get("opcname")) {
            result += " " + columnDetail.get("opcname");
        }
        if ("btree".equals(indexData.get("amname"))) {
            String[] options = (String[]) ((Array) columnDetail.get("options")).getArray();
            if (options.length > 0) {
                result += " " + options[0];
            }
            if (options.length > 1) {
                result += " " + options[1];
            }
        }
        return result;
    }
    
    private String doGenerateIndexSQL(final Map<String, Object> indexData) {
        return String.join(System.lineSeparator(),
                PostgreSQLPipelineFreemarkerManager.getSQLByVersion(indexData, "component/indexes/%s/create.ftl", templateExecutor.getMajorVersion(), templateExecutor.getMinorVersion()),
                PostgreSQLPipelineFreemarkerManager.getSQLByVersion(indexData, "component/indexes/%s/alter.ftl", templateExecutor.getMajorVersion(), templateExecutor.getMinorVersion()));
    }
}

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

package org.apache.shardingsphere.sqlfederation.provider.calcite.resultset;

import org.apache.calcite.adapter.java.JavaTypeFactory;
import org.apache.calcite.avatica.SqlType;
import org.apache.calcite.linq4j.tree.Primitive;
import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.rel.type.RelDataTypeFactoryImpl.JavaType;
import org.apache.calcite.schema.Schema;
import org.apache.calcite.schema.Table;
import org.apache.calcite.sql.type.SqlTypeName;
import org.apache.shardingsphere.database.connector.core.DefaultDatabase;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ColumnProjection;
import org.apache.shardingsphere.sqlfederation.compiler.sql.type.SQLFederationDataTypeFactory;
import org.apache.shardingsphere.sqlfederation.resultset.SQLFederationWrapperAdapter;
import org.apache.shardingsphere.sqlfederation.resultset.converter.DialectSQLFederationColumnTypeConverter;

import java.lang.reflect.Type;
import java.math.BigInteger;
import java.sql.ResultSetMetaData;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 联邦查询中的{@code SQLFederationResultSetMetaData}，保存{@code sqlFederationSchema}、{@code typeFactory}、{@code expandProjections}。
 * SQL federation result set meta data.
 */
public final class SQLFederationResultSetMetaData extends SQLFederationWrapperAdapter implements ResultSetMetaData {
    
    private final Schema sqlFederationSchema;
    
    private final JavaTypeFactory typeFactory;
    
    private final List<Projection> expandProjections;
    
    private final DatabaseType databaseType;
    
    private final RelDataType resultColumnType;
    
    private final Map<Integer, String> indexAndColumnLabels;
    
    private final DialectSQLFederationColumnTypeConverter columnTypeConverter;
    
    public SQLFederationResultSetMetaData(final Schema sqlFederationSchema, final List<Projection> expandProjections, final DatabaseType databaseType, final RelDataType resultColumnType,
                                          final Map<Integer, String> indexAndColumnLabels, final DialectSQLFederationColumnTypeConverter columnTypeConverter) {
        this.sqlFederationSchema = sqlFederationSchema;
        typeFactory = (JavaTypeFactory) SQLFederationDataTypeFactory.getInstance();
        this.expandProjections = expandProjections;
        this.databaseType = databaseType;
        this.resultColumnType = resultColumnType;
        this.indexAndColumnLabels = indexAndColumnLabels;
        this.columnTypeConverter = columnTypeConverter;
    }
    
    /**
     * 委托给 {@code indexAndColumnLabels.size} 并返回其结果.
     */
    @Override
    public int getColumnCount() {
        return indexAndColumnLabels.size();
    }
    
    /**
     * 此实现对 {@code isAutoIncrement} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isAutoIncrement(final int column) {
        return false;
    }
    
    /**
     * 此实现对 {@code isCaseSensitive} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isCaseSensitive(final int column) {
        return false;
    }
    
    /**
     * 此实现对 {@code isSearchable} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isSearchable(final int column) {
        return false;
    }
    
    /**
     * 此实现对 {@code isCurrency} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isCurrency(final int column) {
        return false;
    }
    
    @Override
    public int isNullable(final int column) {
        Optional<Table> table = findTableName(column).flatMap(optional -> Optional.ofNullable(sqlFederationSchema.tables().get(optional)));
        return !table.isPresent() || table.get().getRowType(typeFactory).isNullable() ? columnNullable : columnNoNulls;
    }
    
    /**
     * 此实现对 {@code isSigned} 的判断固定为 {@code true}.
     */
    @Override
    public boolean isSigned(final int column) {
        return true;
    }
    
    /**
     * 实现中调用 {@code orElse}.
     */
    @Override
    public int getColumnDisplaySize(final int column) {
        return findTableName(column).flatMap(optional -> Optional.ofNullable(sqlFederationSchema.tables().get(optional))).map(optional -> optional.getRowType(typeFactory).getPrecision()).orElse(0);
    }
    
    /**
     * 取得结果列标签.
     */
    @Override
    public String getColumnLabel(final int column) {
        return indexAndColumnLabels.size() < column ? resultColumnType.getFieldList().get(column - 1).getName() : indexAndColumnLabels.get(column);
    }
    
    /**
     * 取得列名.
     */
    @Override
    public String getColumnName(final int column) {
        return expandProjections.size() < column ? resultColumnType.getFieldList().get(column - 1).getName() : expandProjections.get(column - 1).getColumnName();
    }
    
    /**
     * 取得Schema名.
     */
    @Override
    public String getSchemaName(final int column) {
        return DefaultDatabase.LOGIC_NAME;
    }
    
    /**
     * 处理 {@code getPrecision}，将结果作为 {@code int} 交还调用方.
     */
    @Override
    public int getPrecision(final int column) {
        Optional<Table> table = findTableName(column).flatMap(optional -> Optional.ofNullable(sqlFederationSchema.tables().get(optional)));
        return !table.isPresent() || RelDataType.PRECISION_NOT_SPECIFIED == table.get().getRowType(typeFactory).getPrecision() ? 0 : table.get().getRowType(typeFactory).getPrecision();
    }
    
    @Override
    public int getScale(final int column) {
        Optional<Table> table = findTableName(column).flatMap(optional -> Optional.ofNullable(sqlFederationSchema.tables().get(optional)));
        return !table.isPresent() || RelDataType.SCALE_NOT_SPECIFIED == table.get().getRowType(typeFactory).getScale() ? 0 : table.get().getRowType(typeFactory).getScale();
    }
    
    /**
     * 取得表名.
     */
    @Override
    public String getTableName(final int column) {
        return findTableName(column).orElse("");
    }
    
    /**
     * 从 {@code DefaultDatabase.LOGIC_NAME} 取得结果.
     */
    @Override
    public String getCatalogName(final int column) {
        return DefaultDatabase.LOGIC_NAME;
    }
    
    /**
     * 取得列类型.
     */
    @Override
    public int getColumnType(final int column) {
        RelDataType relDataType = resultColumnType.getFieldList().get(column - 1).getType();
        // TODO remove this logic when calcite supports BigInteger type
        if (relDataType instanceof JavaType && BigInteger.class.isAssignableFrom(((JavaType) relDataType).getJavaClass())) {
            return SqlType.BIGINT.id;
        }
        return null == columnTypeConverter ? relDataType.getSqlTypeName().getJdbcOrdinal() : columnTypeConverter.convertColumnType(relDataType.getSqlTypeName());
    }
    
    /**
     * 取得列类型名称.
     */
    @Override
    public String getColumnTypeName(final int column) {
        SqlTypeName originalSqlTypeName = resultColumnType.getFieldList().get(column - 1).getType().getSqlTypeName();
        SqlTypeName convertSqlTypeName = SqlTypeName.getNameForJdbcType(
                null == columnTypeConverter ? originalSqlTypeName.getJdbcOrdinal() : columnTypeConverter.convertColumnType(originalSqlTypeName));
        return null == convertSqlTypeName ? originalSqlTypeName.getName() : convertSqlTypeName.getName();
    }
    
    /**
     * 此实现对 {@code isReadOnly} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isReadOnly(final int column) {
        return false;
    }
    
    /**
     * 此实现对 {@code isWritable} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isWritable(final int column) {
        return false;
    }
    
    /**
     * 此实现对 {@code isDefinitelyWritable} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isDefinitelyWritable(final int column) {
        return false;
    }
    
    /**
     * 取得列类型名称.
     */
    @Override
    public String getColumnClassName(final int column) {
        RelDataType relDataType = resultColumnType.getFieldList().get(column - 1).getType();
        Optional<Class<?>> convertedClass = null == columnTypeConverter
                ? Optional.empty()
                : columnTypeConverter.convertColumnValueClass(relDataType.getSqlTypeName());
        if (convertedClass.isPresent()) {
            return convertedClass.get().getName();
        }
        Type javaType = Primitive.box(typeFactory.getJavaClass(relDataType));
        return javaType instanceof Class ? ((Class<?>) javaType).getName() : Object.class.getName();
    }
    
    /**
     * 查找表名.
     *
     * @param column 列
     * @return 本次调用返回的 {@code Optional<String>}
     */
    private Optional<String> findTableName(final int column) {
        Projection projection = expandProjections.size() < column
                ? new ColumnProjection(null, resultColumnType.getFieldList().get(column - 1).getName(), null, databaseType)
                : expandProjections.get(column - 1);
        return projection instanceof ColumnProjection ? Optional.ofNullable(((ColumnProjection) projection).getOriginalTable().getValue()) : Optional.empty();
    }
}

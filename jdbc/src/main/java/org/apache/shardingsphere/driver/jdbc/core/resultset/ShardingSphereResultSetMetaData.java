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

package org.apache.shardingsphere.driver.jdbc.core.resultset;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.DefaultDatabase;
import org.apache.shardingsphere.driver.jdbc.adapter.WrapperAdapter;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.exception.kernel.syntax.ColumnIndexOutOfRangeException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Collection;

/**
 * 由 {@link org.apache.shardingsphere.driver.jdbc.adapter.AbstractResultSetAdapter#getMetaData} 构造。调用方可通过 {@link WrapperAdapter} 的契约使用该实现。
 * ShardingSphere result set meta data.
 */
@RequiredArgsConstructor
public final class ShardingSphereResultSetMetaData extends WrapperAdapter implements ResultSetMetaData {
    
    private final ResultSetMetaData resultSetMetaData;
    
    private final ShardingSphereDatabase database;
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    private VisibleColumnMapping visibleColumnMapping;
    
    private boolean visibleColumnMappingResolved;
    
    /**
     * 返回列的数量.
     */
    @Override
    public int getColumnCount() throws SQLException {
        VisibleColumnMapping mapping = resolveVisibleColumnMapping();
        return null == mapping ? resultSetMetaData.getColumnCount() : mapping.getColumnCount();
    }
    
    /**
     * 由 {@link #getColumnCount} 和 {@link #getColumnLabel} 复用该处理步骤.
     *
     * @return {@code VisibleColumnMapping} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private VisibleColumnMapping resolveVisibleColumnMapping() throws SQLException {
        if (!visibleColumnMappingResolved) {
            if (sqlStatementContext instanceof SelectStatementContext && ((SelectStatementContext) sqlStatementContext).containsDerivedProjections()) {
                visibleColumnMapping = VisibleColumnMapping.resolve((SelectStatementContext) sqlStatementContext, resultSetMetaData);
            }
            visibleColumnMappingResolved = true;
        }
        return visibleColumnMapping;
    }
    
    /**
     * 取 {@code resultSetMetaData.isAutoIncrement} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isAutoIncrement(final int column) throws SQLException {
        return resultSetMetaData.isAutoIncrement(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isCaseSensitive} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isCaseSensitive(final int column) throws SQLException {
        return resultSetMetaData.isCaseSensitive(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isSearchable} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isSearchable(final int column) throws SQLException {
        return resultSetMetaData.isSearchable(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isCurrency} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isCurrency(final int column) throws SQLException {
        return resultSetMetaData.isCurrency(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isNullable} 的返回值作为本次调用结果.
     */
    @Override
    public int isNullable(final int column) throws SQLException {
        return resultSetMetaData.isNullable(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isSigned} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isSigned(final int column) throws SQLException {
        return resultSetMetaData.isSigned(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.getColumnDisplaySize} 的返回值作为本次调用结果.
     */
    @Override
    public int getColumnDisplaySize(final int column) throws SQLException {
        return resultSetMetaData.getColumnDisplaySize(column);
    }
    
    /**
     * 取得结果列标签.
     */
    @Override
    public String getColumnLabel(final int column) throws SQLException {
        VisibleColumnMapping mapping = resolveVisibleColumnMapping();
        if (null != mapping) {
            checkColumnIndex(column, mapping);
            Projection projection = mapping.findProjection(column);
            return null == projection ? resultSetMetaData.getColumnLabel(column) : projection.getColumnLabel();
        }
        return resultSetMetaData.getColumnLabel(column);
    }
    
    /**
     * 检查列下标.
     *
     * @param column 列
     * @param mapping mapping
     * @throws SQLException 处理过程中抛出此异常
     */
    private void checkColumnIndex(final int column, final VisibleColumnMapping mapping) throws SQLException {
        if (column > mapping.getColumnCount()) {
            throw new ColumnIndexOutOfRangeException(column).toSQLException();
        }
    }
    
    /**
     * 取得列名.
     */
    @Override
    public String getColumnName(final int column) throws SQLException {
        VisibleColumnMapping mapping = resolveVisibleColumnMapping();
        if (null != mapping) {
            checkColumnIndex(column, mapping);
            Projection projection = mapping.findProjection(column);
            return null == projection ? resultSetMetaData.getColumnName(column) : projection.getColumnName();
        }
        return resultSetMetaData.getColumnName(column);
    }
    
    /**
     * 取得Schema名.
     */
    @Override
    public String getSchemaName(final int column) {
        return DefaultDatabase.LOGIC_NAME;
    }
    
    /**
     * 取 {@code resultSetMetaData.getPrecision} 的返回值作为本次调用结果.
     */
    @Override
    public int getPrecision(final int column) throws SQLException {
        return resultSetMetaData.getPrecision(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.getScale} 的返回值作为本次调用结果.
     */
    @Override
    public int getScale(final int column) throws SQLException {
        return resultSetMetaData.getScale(column);
    }
    
    /**
     * 取得表名.
     */
    @Override
    public String getTableName(final int column) throws SQLException {
        String actualTableName = resultSetMetaData.getTableName(column);
        return null == database ? actualTableName : decorateTableName(database.getRuleMetaData().getAttributes(DataNodeRuleAttribute.class), actualTableName);
    }
    
    private String decorateTableName(final Collection<DataNodeRuleAttribute> ruleAttributes, final String actualTableName) {
        for (DataNodeRuleAttribute each : ruleAttributes) {
            if (each.findLogicTableByActualTable(actualTableName).isPresent()) {
                return each.findLogicTableByActualTable(actualTableName).get();
            }
        }
        return actualTableName;
    }
    
    /**
     * 从 {@code DefaultDatabase.LOGIC_NAME} 取得结果.
     */
    @Override
    public String getCatalogName(final int column) {
        return DefaultDatabase.LOGIC_NAME;
    }
    
    /**
     * 取 {@code resultSetMetaData.getColumnType} 的返回值作为本次调用结果.
     */
    @Override
    public int getColumnType(final int column) throws SQLException {
        return resultSetMetaData.getColumnType(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.getColumnTypeName} 的返回值作为本次调用结果.
     */
    @Override
    public String getColumnTypeName(final int column) throws SQLException {
        return resultSetMetaData.getColumnTypeName(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isReadOnly} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isReadOnly(final int column) throws SQLException {
        return resultSetMetaData.isReadOnly(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isWritable} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isWritable(final int column) throws SQLException {
        return resultSetMetaData.isWritable(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.isDefinitelyWritable} 的返回值作为本次调用结果.
     */
    @Override
    public boolean isDefinitelyWritable(final int column) throws SQLException {
        return resultSetMetaData.isDefinitelyWritable(column);
    }
    
    /**
     * 取 {@code resultSetMetaData.getColumnClassName} 的返回值作为本次调用结果.
     */
    @Override
    public String getColumnClassName(final int column) throws SQLException {
        return resultSetMetaData.getColumnClassName(column);
    }
}

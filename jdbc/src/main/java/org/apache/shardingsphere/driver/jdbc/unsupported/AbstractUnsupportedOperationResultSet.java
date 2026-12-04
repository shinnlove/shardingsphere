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

package org.apache.shardingsphere.driver.jdbc.unsupported;

import java.io.Reader;
import java.sql.NClob;
import java.sql.Ref;
import java.sql.RowId;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Map;

/**
 * 扩展 {@link AbstractUnsupportedUpdateOperationResultSet}，提供 {@code AbstractUnsupportedOperationResultSet} 的专用实现。
 * Unsupported {@code ResultSet} methods.
 */
public abstract class AbstractUnsupportedOperationResultSet extends AbstractUnsupportedUpdateOperationResultSet {
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean previous() throws SQLException {
        throw new SQLFeatureNotSupportedException("previous");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean isBeforeFirst() throws SQLException {
        throw new SQLFeatureNotSupportedException("isBeforeFirst");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean isAfterLast() throws SQLException {
        throw new SQLFeatureNotSupportedException("isAfterLast");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean isFirst() throws SQLException {
        throw new SQLFeatureNotSupportedException("isFirst");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean isLast() throws SQLException {
        throw new SQLFeatureNotSupportedException("isLast");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void beforeFirst() throws SQLException {
        throw new SQLFeatureNotSupportedException("beforeFirst");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void afterLast() throws SQLException {
        throw new SQLFeatureNotSupportedException("afterLast");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean first() throws SQLException {
        throw new SQLFeatureNotSupportedException("first");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean last() throws SQLException {
        throw new SQLFeatureNotSupportedException("last");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean absolute(final int row) throws SQLException {
        throw new SQLFeatureNotSupportedException("absolute");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean relative(final int rows) throws SQLException {
        throw new SQLFeatureNotSupportedException("relative");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final int getRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("getRow");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void insertRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("insertRow");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void updateRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("updateRow");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void deleteRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("deleteRow");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void refreshRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("refreshRow");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void cancelRowUpdates() throws SQLException {
        throw new SQLFeatureNotSupportedException("cancelRowUpdates");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void moveToInsertRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("moveToInsertRow");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void moveToCurrentRow() throws SQLException {
        throw new SQLFeatureNotSupportedException("moveToCurrentRow");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean rowInserted() throws SQLException {
        throw new SQLFeatureNotSupportedException("rowInserted");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean rowUpdated() throws SQLException {
        throw new SQLFeatureNotSupportedException("rowUpdated");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean rowDeleted() throws SQLException {
        throw new SQLFeatureNotSupportedException("rowDeleted");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final String getCursorName() throws SQLException {
        throw new SQLFeatureNotSupportedException("getCursorName");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final int getHoldability() throws SQLException {
        throw new SQLFeatureNotSupportedException("getHoldability");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final NClob getNClob(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getNClob");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final NClob getNClob(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getNClob");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Reader getNCharacterStream(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getNCharacterStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Reader getNCharacterStream(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getNCharacterStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Ref getRef(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getRef");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Ref getRef(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getRef");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final RowId getRowId(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getRowId");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final RowId getRowId(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getRowId");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public <T> T getObject(final int columnIndex, final Class<T> type) throws SQLException {
        throw new SQLFeatureNotSupportedException("getObject with type");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public <T> T getObject(final String columnLabel, final Class<T> type) throws SQLException {
        throw new SQLFeatureNotSupportedException("getObject with type");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Object getObject(final String columnLabel, final Map<String, Class<?>> map) throws SQLException {
        throw new SQLFeatureNotSupportedException("getObject with map");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Object getObject(final int columnIndex, final Map<String, Class<?>> map) throws SQLException {
        throw new SQLFeatureNotSupportedException("getObject with map");
    }
}

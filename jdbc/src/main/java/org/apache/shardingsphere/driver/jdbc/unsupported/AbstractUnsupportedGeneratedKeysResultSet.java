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

import java.io.InputStream;
import java.io.Reader;
import java.net.URL;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Calendar;

/**
 * 扩展 {@link AbstractUnsupportedOperationResultSet}，提供 {@code AbstractUnsupportedGeneratedKeysResultSet} 的专用实现。
 * Unsupported {@code ResultSet} methods for generated keys.
 */
public abstract class AbstractUnsupportedGeneratedKeysResultSet extends AbstractUnsupportedOperationResultSet {
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean getBoolean(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getBoolean");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final boolean getBoolean(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getBoolean");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Date getDate(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getDate");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Date getDate(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getDate");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Date getDate(final int columnIndex, final Calendar cal) throws SQLException {
        throw new SQLFeatureNotSupportedException("getDate");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Date getDate(final String columnLabel, final Calendar cal) throws SQLException {
        throw new SQLFeatureNotSupportedException("getDate");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Time getTime(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTime");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Time getTime(final int columnIndex, final Calendar cal) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTime");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Time getTime(final String columnLabel, final Calendar cal) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTime");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Time getTime(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTime");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Timestamp getTimestamp(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTimestamp");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Timestamp getTimestamp(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTimestamp");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Timestamp getTimestamp(final int columnIndex, final Calendar cal) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTimestamp");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Timestamp getTimestamp(final String columnLabel, final Calendar cal) throws SQLException {
        throw new SQLFeatureNotSupportedException("getTimestamp");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Array getArray(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getArray");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Array getArray(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getArray");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final InputStream getAsciiStream(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getAsciiStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final InputStream getAsciiStream(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getAsciiStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final InputStream getUnicodeStream(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getUnicodeStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final InputStream getUnicodeStream(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getUnicodeStream");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final InputStream getBinaryStream(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getBinaryStream");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final InputStream getBinaryStream(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getBinaryStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final SQLWarning getWarnings() throws SQLException {
        throw new SQLFeatureNotSupportedException("getWarnings");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void clearWarnings() throws SQLException {
        throw new SQLFeatureNotSupportedException("clearWarnings");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Reader getCharacterStream(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getCharacterStream");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Reader getCharacterStream(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getCharacterStream");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void setFetchDirection(final int direction) throws SQLException {
        throw new SQLFeatureNotSupportedException("setFetchDirection");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final int getFetchDirection() throws SQLException {
        throw new SQLFeatureNotSupportedException("getFetchDirection");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final void setFetchSize(final int rows) throws SQLException {
        throw new SQLFeatureNotSupportedException("setFetchSize");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final int getFetchSize() throws SQLException {
        throw new SQLFeatureNotSupportedException("getFetchSize");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Blob getBlob(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getBlob");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Blob getBlob(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getBlob");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Clob getClob(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getClob");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final Clob getClob(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getClob");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final URL getURL(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getURL");
    }
    
    /**
     * 此实现直接抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final URL getURL(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getURL");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final SQLXML getSQLXML(final int columnIndex) throws SQLException {
        throw new SQLFeatureNotSupportedException("getSQLXML");
    }
    
    /**
     * 此实现抛出 {@code SQLFeatureNotSupportedException}.
     */
    @Override
    public final SQLXML getSQLXML(final String columnLabel) throws SQLException {
        throw new SQLFeatureNotSupportedException("getSQLXML");
    }
}

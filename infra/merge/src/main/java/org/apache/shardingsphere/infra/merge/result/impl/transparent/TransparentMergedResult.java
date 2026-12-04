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

package org.apache.shardingsphere.infra.merge.result.impl.transparent;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.merge.result.MergedResult;

import java.io.InputStream;
import java.io.Reader;
import java.sql.SQLException;
import java.util.Calendar;

/**
 * 由 {@link org.apache.shardingsphere.infra.merge.MergeEngine#merge} 构造。调用方可通过 {@link MergedResult} 的契约使用该实现。
 * Transparent merged result.
 */
@RequiredArgsConstructor
public final class TransparentMergedResult implements MergedResult {
    
    private final QueryResult queryResult;
    
    /**
     * 取 {@code queryResult.next} 的返回值作为本次调用结果.
     *
     * @see MergedResult#next
     */
    @Override
    public boolean next() throws SQLException {
        return queryResult.next();
    }
    
    /**
     * 取 {@code queryResult.getValue} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getValue
     */
    @Override
    public Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        return queryResult.getValue(columnIndex, type);
    }
    
    /**
     * 取 {@code queryResult.getCalendarValue} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getCalendarValue
     */
    @Override
    public Object getCalendarValue(final int columnIndex, final Class<?> type, @SuppressWarnings("UseOfObsoleteDateTimeApi") final Calendar calendar) throws SQLException {
        return queryResult.getCalendarValue(columnIndex, type, calendar);
    }
    
    /**
     * 取 {@code queryResult.getInputStream} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getInputStream
     */
    @Override
    public InputStream getInputStream(final int columnIndex, final String type) throws SQLException {
        return queryResult.getInputStream(columnIndex, type);
    }
    
    /**
     * 取 {@code queryResult.getCharacterStream} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getCharacterStream
     */
    @Override
    public Reader getCharacterStream(final int columnIndex) throws SQLException {
        return queryResult.getCharacterStream(columnIndex);
    }
    
    /**
     * 取 {@code queryResult.wasNull} 的返回值作为本次调用结果.
     *
     * @see MergedResult#wasNull
     */
    @Override
    public boolean wasNull() throws SQLException {
        return queryResult.wasNull();
    }
}

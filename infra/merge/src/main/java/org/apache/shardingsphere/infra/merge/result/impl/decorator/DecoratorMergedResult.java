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

package org.apache.shardingsphere.infra.merge.result.impl.decorator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.merge.result.MergedResult;

import java.io.InputStream;
import java.io.Reader;
import java.sql.SQLException;
import java.util.Calendar;

/**
 * 结果归并中的{@code DecoratorMergedResult}，保存归并后的结果游标。
 * Decorator merged result.
 */
@RequiredArgsConstructor
@Getter
public abstract class DecoratorMergedResult implements MergedResult {
    
    /** 归并后的结果游标.  */
    private final MergedResult mergedResult;
    
    /**
     * 取 {@code mergedResult.next} 的返回值作为本次调用结果.
     *
     * @see MergedResult#next
     */
    @Override
    public boolean next() throws SQLException {
        return mergedResult.next();
    }
    
    /**
     * 取 {@code mergedResult.getValue} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getValue
     */
    @Override
    public Object getValue(final int columnIndex, final Class<?> type) throws SQLException {
        return mergedResult.getValue(columnIndex, type);
    }
    
    /**
     * 取 {@code mergedResult.getCalendarValue} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getCalendarValue
     */
    @Override
    public final Object getCalendarValue(final int columnIndex, final Class<?> type, @SuppressWarnings("UseOfObsoleteDateTimeApi") final Calendar calendar) throws SQLException {
        return mergedResult.getCalendarValue(columnIndex, type, calendar);
    }
    
    /**
     * 取 {@code mergedResult.getInputStream} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getInputStream
     */
    @Override
    public final InputStream getInputStream(final int columnIndex, final String type) throws SQLException {
        return mergedResult.getInputStream(columnIndex, type);
    }
    
    /**
     * 取 {@code mergedResult.getCharacterStream} 的返回值作为本次调用结果.
     *
     * @see MergedResult#getCharacterStream
     */
    @Override
    public Reader getCharacterStream(final int columnIndex) throws SQLException {
        return mergedResult.getCharacterStream(columnIndex);
    }
    
    /**
     * 取 {@code mergedResult.wasNull} 的返回值作为本次调用结果.
     *
     * @see MergedResult#wasNull
     */
    @Override
    public final boolean wasNull() throws SQLException {
        return mergedResult.wasNull();
    }
}

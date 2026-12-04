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

package org.apache.shardingsphere.sharding.algorithm.sharding.datetime.temporal.type;

import org.apache.shardingsphere.sharding.algorithm.sharding.datetime.temporal.TemporalHandler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalUnit;

/**
 * 由 {@link org.apache.shardingsphere.sharding.algorithm.sharding.datetime.temporal.TemporalHandlerFactory#newInstance} 构造。调用方可通过 {@link TemporalHandler} 的契约使用该实现。
 * Local date temporal handler.
 */
public final class LocalDateTemporalHandler implements TemporalHandler<LocalDate> {
    
    /**
     * 取 {@code LocalDate.parse} 的返回值作为本次调用结果.
     *
     * @see TemporalHandler#parse
     */
    @Override
    public LocalDate parse(final CharSequence text, final DateTimeFormatter formatter) {
        return LocalDate.parse(text, formatter);
    }
    
    /**
     * 此方法实现 {@link TemporalHandler#convertTo} 定义的契约.
     */
    @Override
    public LocalDate convertTo(final TemporalAccessor temporal) {
        return temporal.query(TemporalQueries.localDate());
    }
    
    /**
     * 取 {@code temporal1.isAfter} 的返回值作为本次调用结果.
     *
     * @see TemporalHandler#isAfter
     */
    @Override
    public boolean isAfter(final LocalDate temporal1, final LocalDate temporal2, final int stepAmount) {
        return temporal1.isAfter(temporal2);
    }
    
    /**
     * 取 {@code temporal.plus} 的返回值作为本次调用结果.
     *
     * @see TemporalHandler#add
     */
    @Override
    public LocalDate add(final LocalDate temporal, final long stepAmount, final TemporalUnit unit) {
        return temporal.plus(stepAmount, unit);
    }
}

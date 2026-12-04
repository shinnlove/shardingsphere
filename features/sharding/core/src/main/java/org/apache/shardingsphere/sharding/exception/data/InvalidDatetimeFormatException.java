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

package org.apache.shardingsphere.sharding.exception.data;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.XOpenSQLState;
import org.apache.shardingsphere.sharding.exception.ShardingSQLException;

/**
 * 在 数据分片 路径上报告 {@code InvalidDatetimeFormat} 错误。可从 {@link org.apache.shardingsphere.sharding.algorithm.sharding.datetime.IntervalShardingAlgorithm#getDateTime} 的构造位置查看触发条件。
 * Invalid datetime format exception.
 */
public final class InvalidDatetimeFormatException extends ShardingSQLException {
    
    private static final long serialVersionUID = 4472952142748467059L;
    
    /**
     * 以 {@code XOpenSQLState.INVALID_DATA_TYPE} 标记该异常所属的 SQL 错误类别.
     *
     * @param dateTimeKey date time key
     * @param dateTimeValue date time value
     * @param dateTimePattern date time pattern
     */
    public InvalidDatetimeFormatException(final String dateTimeKey, final String dateTimeValue, final String dateTimePattern) {
        super(XOpenSQLState.INVALID_DATA_TYPE, 22, "Invalid %s, datetime pattern should be '%s', value is '%s'.", dateTimeKey, dateTimePattern, dateTimeValue);
    }
}

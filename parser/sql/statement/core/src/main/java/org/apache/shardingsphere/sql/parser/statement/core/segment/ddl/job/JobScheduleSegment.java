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

package org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.job;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment;

import java.util.Optional;

/**
 * 用 {@code JobScheduleSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Job schedule segment.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class JobScheduleSegment implements SQLSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final boolean everySchedule;
    
    private JobScheduleTimestampSegment atTimestamp;
    
    private JobScheduleIntervalSegment interval;
    
    private JobScheduleTimestampSegment startsTimestamp;
    
    private JobScheduleTimestampSegment endsTimestamp;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get at timestamp segment.
     *
     * @return at timestamp segment
     */
    public Optional<JobScheduleTimestampSegment> getAtTimestamp() {
        return Optional.ofNullable(atTimestamp);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get interval segment.
     *
     * @return interval segment
     */
    public Optional<JobScheduleIntervalSegment> getInterval() {
        return Optional.ofNullable(interval);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get starts timestamp segment.
     *
     * @return starts timestamp segment
     */
    public Optional<JobScheduleTimestampSegment> getStartsTimestamp() {
        return Optional.ofNullable(startsTimestamp);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get ends timestamp segment.
     *
     * @return ends timestamp segment
     */
    public Optional<JobScheduleTimestampSegment> getEndsTimestamp() {
        return Optional.ofNullable(endsTimestamp);
    }
}

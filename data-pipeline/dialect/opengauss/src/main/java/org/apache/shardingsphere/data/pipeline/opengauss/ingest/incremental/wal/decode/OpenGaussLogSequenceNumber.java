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

package org.apache.shardingsphere.data.pipeline.opengauss.ingest.incremental.wal.decode;

import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.data.pipeline.postgresql.ingest.incremental.wal.decode.BaseLogSequenceNumber;
import org.opengauss.replication.LogSequenceNumber;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.opengauss.ingest.incremental.dumper.OpenGaussIncrementalDumper#consumeWALEvents} 构造。调用方可通过 {@link BaseLogSequenceNumber} 的契约使用该实现
 * 。
 * Log sequence number of openGauss.
 */
@RequiredArgsConstructor
@ToString
public final class OpenGaussLogSequenceNumber implements BaseLogSequenceNumber {
    
    private final LogSequenceNumber logSequenceNumber;
    
    /**
     * 取 {@code logSequenceNumber.asString} 的返回值作为本次调用结果.
     *
     * @see BaseLogSequenceNumber#asString
     */
    @Override
    public String asString() {
        return logSequenceNumber.asString();
    }
    
    /**
     * 返回日志序列编号.
     *
     * @see BaseLogSequenceNumber#get
     */
    @Override
    public Object get() {
        return logSequenceNumber;
    }
}

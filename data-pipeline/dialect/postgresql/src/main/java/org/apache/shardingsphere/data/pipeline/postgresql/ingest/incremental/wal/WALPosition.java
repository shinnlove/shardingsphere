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

package org.apache.shardingsphere.data.pipeline.postgresql.ingest.incremental.wal;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.data.pipeline.core.ingest.position.IngestPosition;
import org.apache.shardingsphere.data.pipeline.postgresql.ingest.incremental.wal.decode.BaseLogSequenceNumber;

/**
 * 由 {@link WALEventConverter#createDataRecord} 构造。调用方可通过 {@link IngestPosition} 的契约使用该实现。
 * WAL position.
 */
@RequiredArgsConstructor
@Getter
public final class WALPosition implements IngestPosition {
    
    private final BaseLogSequenceNumber logSequenceNumber;
    
    /**
     * 取 {@code logSequenceNumber.asString} 的返回值作为本次调用结果.
     */
    @Override
    public String toString() {
        return logSequenceNumber.asString();
    }
}

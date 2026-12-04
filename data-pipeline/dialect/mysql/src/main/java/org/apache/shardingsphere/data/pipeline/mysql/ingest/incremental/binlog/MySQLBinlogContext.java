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

package org.apache.shardingsphere.data.pipeline.mysql.ingest.incremental.binlog;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.database.protocol.mysql.packet.binlog.row.MySQLBinlogTableMapEventPacket;

import java.util.Map;

/**
 * 数据管道中的{@code MySQLBinlogContext}，保存{@code checksumLength}、{@code tableMap}、{@code fileName}。
 * MySQL binlog context.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class MySQLBinlogContext {
    
    private final int checksumLength;
    
    private final Map<Long, MySQLBinlogTableMapEventPacket> tableMap;
    
    private volatile String fileName;
    
    /**
     * 将调用交给 {@code tableMap.put}。
     * Cache table map event.
     *
     * @param tableMapEventPacket 表映射事件协议包 (table map event)
     */
    public void putTableMapEvent(final MySQLBinlogTableMapEventPacket tableMapEventPacket) {
        tableMap.put(tableMapEventPacket.getTableId(), tableMapEventPacket);
    }
    
    /**
     * 取 {@code tableMap.get} 的返回值作为本次调用结果。
     * Get table map event by table id.
     *
     * @param tableId 表标识 (table id)
     * @return table map event
     */
    public MySQLBinlogTableMapEventPacket getTableMapEvent(final long tableId) {
        return tableMap.get(tableId);
    }
}

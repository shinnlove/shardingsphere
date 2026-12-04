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

package org.apache.shardingsphere.data.pipeline.mysql.ingest.incremental.binlog.data.unsigned.impl;

import org.apache.shardingsphere.data.pipeline.mysql.ingest.incremental.binlog.data.unsigned.MySQLBinlogUnsignedNumberHandler;

/**
 * 扩展 {@link MySQLBinlogUnsignedNumberHandler}，提供 {@code MySQLBinlogUnsignedTinyintHandler} 的专用实现。
 * MySQL binlog unsigned tinyint handler.
 */
public final class MySQLBinlogUnsignedTinyintHandler implements MySQLBinlogUnsignedNumberHandler<Byte> {
    
    private static final short TINYINT_MODULO = 256;
    
    /**
     * 此方法实现 {@link MySQLBinlogUnsignedNumberHandler#handle} 定义的契约.
     */
    @Override
    public Number handle(final Byte value) {
        return value < 0 ? (short) (TINYINT_MODULO + value) : value.shortValue();
    }
}

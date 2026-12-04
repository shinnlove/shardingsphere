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

package org.apache.shardingsphere.timeservice.type.system;

import org.apache.shardingsphere.timeservice.spi.TimestampService;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 通过 {@link TimestampService} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "System"}。
 * System timestamp service.
 */
public final class SystemTimestampService implements TimestampService {
    
    /**
     * 取得时间戳.
     *
     * @see TimestampService#getTimestamp
     */
    @Override
    public Timestamp getTimestamp() {
        return Timestamp.valueOf(LocalDateTime.now());
    }
    
    /**
     * 此实现的类型标识为 {@code "System"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "System";
    }
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code true}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#isDefault
     */
    @Override
    public boolean isDefault() {
        return true;
    }
}

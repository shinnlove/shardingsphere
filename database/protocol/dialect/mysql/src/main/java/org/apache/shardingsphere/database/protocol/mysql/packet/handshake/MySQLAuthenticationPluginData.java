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

package org.apache.shardingsphere.database.protocol.mysql.packet.handshake;

import com.google.common.primitives.Bytes;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 数据库线协议中的{@code MySQLAuthenticationPluginData}，保存{@code authenticationPluginDataPart1}、{@code authenticationPluginDataPart2}。
 * Authentication plugin data for MySQL.
 * 
 * <p>
 *     The auth-plugin-data is the concatenation of strings auth-plugin-data-part-1 and auth-plugin-data-part-2.
 *     The auth-plugin-data-part-1's length is 8; The auth-plugin-data-part-2's length is 12.
 * </p>
 */
@RequiredArgsConstructor
@Getter
public final class MySQLAuthenticationPluginData {
    
    private final byte[] authenticationPluginDataPart1;
    
    private final byte[] authenticationPluginDataPart2;
    
    public MySQLAuthenticationPluginData() {
        this(MySQLRandomGenerator.getINSTANCE().generateRandomBytes(8), MySQLRandomGenerator.getINSTANCE().generateRandomBytes(12));
    }
    
    /**
     * 取 {@code Bytes.concat} 的返回值作为本次调用结果。
     * Get authentication plugin data.
     *
     * @return authentication plugin data
     */
    public byte[] getAuthenticationPluginData() {
        return Bytes.concat(authenticationPluginDataPart1, authenticationPluginDataPart2);
    }
}

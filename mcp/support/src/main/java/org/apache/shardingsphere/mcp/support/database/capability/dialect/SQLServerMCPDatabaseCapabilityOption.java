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

package org.apache.shardingsphere.mcp.support.database.capability.dialect;

import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapabilityOption;

import java.util.Optional;

/**
 * 通过 {@link MCPDatabaseCapabilityOption} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "SQLServer"}。
 * MCP database capability option for SQLServer.
 */
public final class SQLServerMCPDatabaseCapabilityOption implements MCPDatabaseCapabilityOption {
    
    /**
     * 此实现对 {@code isExplainSupported} 的判断固定为 {@code false}.
     *
     * @see MCPDatabaseCapabilityOption#isExplainSupported
     */
    @Override
    public boolean isExplainSupported() {
        return false;
    }
    
    /**
     * 取得序列查询.
     *
     * @see MCPDatabaseCapabilityOption#getSequenceQuery
     */
    @Override
    public Optional<String> getSequenceQuery() {
        return Optional.of(
                "SELECT schemas.name AS SEQUENCE_SCHEMA, seq.name AS SEQUENCE_NAME FROM sys.sequences seq INNER JOIN sys.schemas schemas ON seq.schema_id = schemas.schema_id");
    }
    
    /**
     * 此实现的类型标识为 {@code "SQLServer"}.
     *
     * @see MCPDatabaseCapabilityOption#getType
     */
    @Override
    public String getType() {
        return "SQLServer";
    }
}

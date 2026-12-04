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

package org.apache.shardingsphere.driver.jdbc.core.statement.metadata;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationParameterMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

/**
 * JDBC 驱动中的{@code ShardingSphereParameterMetaData}，保存语法解析得到的语句对象。
 * ShardingSphere parameter meta data.
 */
@RequiredArgsConstructor
public final class ShardingSphereParameterMetaData extends AbstractUnsupportedOperationParameterMetaData {
    
    private final SQLStatement sqlStatement;
    
    /**
     * 取 {@code sqlStatement.getParameterCount} 的返回值作为本次调用结果.
     */
    @Override
    public int getParameterCount() {
        return sqlStatement.getParameterCount();
    }
}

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

package org.apache.shardingsphere.distsql.statement.type.ral.queryable.export;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.distsql.statement.type.ral.queryable.QueryableRALStatement;

import java.util.Optional;

/**
 * 解析后的 DistSQL 语句节点 {@code ExportStorageNodesStatement}。解析结果中的{@code databaseName}、{@code filePath} 由这个节点保存。
 * Export storage nodes statement.
 */
@RequiredArgsConstructor
public final class ExportStorageNodesStatement extends QueryableRALStatement {
    
    @Getter
    private final String databaseName;
    
    private final String filePath;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get file path.
     *
     * @return file path
     */
    public Optional<String> getFilePath() {
        return Optional.ofNullable(filePath);
    }
}

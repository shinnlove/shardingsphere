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

package org.apache.shardingsphere.sql.parser.statement.core.segment.generic;

import org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Optional;

/**
 * 语法树中的 {@code ALIAS AVAILABLE} 节点。
 * Alias available.
 */
public interface AliasAvailable extends SQLSegment {
    
    /**
     * 取得别名名称。
     * Get alias name.
     *
     * @return alias name
     */
    Optional<String> getAliasName();
    
    /**
     * 取得别名。
     * Get alias.
     *
     * @return alias
     */
    Optional<IdentifierValue> getAlias();
    
    /**
     * 取得别名片段。
     * Get alias segment.
     *
     * @return alias segment
     */
    Optional<AliasSegment> getAliasSegment();
    
    /**
     * 设置别名。
     * Set alias.
     *
     * @param alias 别名 (alias)
     */
    void setAlias(AliasSegment alias);
}

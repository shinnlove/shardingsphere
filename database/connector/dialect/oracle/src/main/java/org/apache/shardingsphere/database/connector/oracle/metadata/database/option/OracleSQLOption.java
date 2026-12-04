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

package org.apache.shardingsphere.database.connector.oracle.metadata.database.option;

import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.sql.DialectSQLOption;

import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.database.connector.oracle.metadata.database.OracleDatabaseMetaData#getSQLOption} 构造。调用方可通过 {@link DialectSQLOption} 的契约使用该实现。
 * SQL option of Oracle.
 */
public final class OracleSQLOption implements DialectSQLOption {
    
    /**
     * 取 {@code Optional.of} 的返回值作为本次调用结果.
     *
     * @see DialectSQLOption#getDummyTableName
     */
    @Override
    public Optional<String> getDummyTableName() {
        return Optional.of("DUAL");
    }
}

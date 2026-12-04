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

package org.apache.shardingsphere.mcp.feature.readwritesplitting;

import org.apache.shardingsphere.mcp.support.database.spi.MCPRuleDistSQLStatementClassifier;
import org.apache.shardingsphere.readwritesplitting.distsql.statement.AlterReadwriteSplittingStorageUnitStatusStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

/**
 * 通过 {@link MCPRuleDistSQLStatementClassifier} 服务描述文件注册的提供者。
 * Rule DistSQL statement classifier for readwrite-splitting.
 */
public final class ReadwriteSplittingRuleDistSQLStatementClassifier implements MCPRuleDistSQLStatementClassifier {
    
    /**
     * 最终按 {@code sqlStatement instanceof AlterReadwriteSplittingStorageUnitStatusStatement} 判断.
     *
     * @see MCPRuleDistSQLStatementClassifier#isRuleDistSQL
     */
    @Override
    public boolean isRuleDistSQL(final SQLStatement sqlStatement) {
        return sqlStatement instanceof AlterReadwriteSplittingStorageUnitStatusStatement;
    }
}

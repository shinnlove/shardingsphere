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

package org.apache.shardingsphere.sql.parser.statement.sqlserver.dcl.login;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dcl.LoginSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.DCLStatement;

/**
 * 解析器通过 {@code SQLServerCreateLoginStatement} 表示该类语句。解析结果中的{@code loginSegment} 由这个节点保存。
 * Create login statement for SQLServer.
 */
@Getter
public final class SQLServerCreateLoginStatement extends DCLStatement {
    
    private final LoginSegment loginSegment;
    
    /**
     * 将数据库方言传给 {@code DCLStatement}，使解析结果保留该语句所属的方言.
     *
     * @param databaseType 数据库方言类型
     * @param loginSegment login segment
     */
    public SQLServerCreateLoginStatement(final DatabaseType databaseType, final LoginSegment loginSegment) {
        super(databaseType);
        this.loginSegment = loginSegment;
    }
}

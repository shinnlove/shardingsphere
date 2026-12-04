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

package org.apache.shardingsphere.sql.parser.engine.sql92.visitor.statement;

import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DALStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DMLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.LCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.TCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sql92.visitor.statement.type.SQL92DALStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sql92.visitor.statement.type.SQL92DCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sql92.visitor.statement.type.SQL92DDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sql92.visitor.statement.type.SQL92DMLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sql92.visitor.statement.type.SQL92TCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.spi.SQLStatementVisitorFacade;

/**
 * 通过 {@link SQLStatementVisitorFacade} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "SQL92"}。
 * Statement visitor facade for SQL92.
 */
public final class SQL92StatementVisitorFacade implements SQLStatementVisitorFacade {
    
    /**
     * 返回固定值 {@code SQL92DMLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDMLVisitorClass
     */
    @Override
    public Class<? extends DMLStatementVisitor> getDMLVisitorClass() {
        return SQL92DMLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code SQL92DDLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDDLVisitorClass
     */
    @Override
    public Class<? extends DDLStatementVisitor> getDDLVisitorClass() {
        return SQL92DDLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code SQL92TCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getTCLVisitorClass
     */
    @Override
    public Class<? extends TCLStatementVisitor> getTCLVisitorClass() {
        return SQL92TCLStatementVisitor.class;
    }
    
    /**
     * 此实现抛出 {@code UnsupportedOperationException}.
     *
     * @see SQLStatementVisitorFacade#getLCLVisitorClass
     */
    @Override
    public Class<? extends LCLStatementVisitor> getLCLVisitorClass() {
        throw new UnsupportedOperationException("");
    }
    
    /**
     * 返回固定值 {@code SQL92DCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDCLVisitorClass
     */
    @Override
    public Class<? extends DCLStatementVisitor> getDCLVisitorClass() {
        return SQL92DCLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code SQL92DALStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDALVisitorClass
     */
    @Override
    public Class<? extends DALStatementVisitor> getDALVisitorClass() {
        return SQL92DALStatementVisitor.class;
    }
    
    /**
     * 适用的数据库方言为 {@code "SQL92"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "SQL92";
    }
}

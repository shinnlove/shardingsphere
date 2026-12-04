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

package org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement;

import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DALStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DMLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.LCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.TCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.type.SQLServerDALStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.type.SQLServerDCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.type.SQLServerDDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.type.SQLServerDMLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.sqlserver.visitor.statement.type.SQLServerTCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.spi.SQLStatementVisitorFacade;

/**
 * 通过 {@link SQLStatementVisitorFacade} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "SQLServer"}。
 * Statement visitor facade for SQLServer.
 */
public final class SQLServerStatementVisitorFacade implements SQLStatementVisitorFacade {
    
    /**
     * 返回固定值 {@code SQLServerDMLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDMLVisitorClass
     */
    @Override
    public Class<? extends DMLStatementVisitor> getDMLVisitorClass() {
        return SQLServerDMLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code SQLServerDDLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDDLVisitorClass
     */
    @Override
    public Class<? extends DDLStatementVisitor> getDDLVisitorClass() {
        return SQLServerDDLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code SQLServerTCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getTCLVisitorClass
     */
    @Override
    public Class<? extends TCLStatementVisitor> getTCLVisitorClass() {
        return SQLServerTCLStatementVisitor.class;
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
     * 返回固定值 {@code SQLServerDCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDCLVisitorClass
     */
    @Override
    public Class<? extends DCLStatementVisitor> getDCLVisitorClass() {
        return SQLServerDCLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code SQLServerDALStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDALVisitorClass
     */
    @Override
    public Class<? extends DALStatementVisitor> getDALVisitorClass() {
        return SQLServerDALStatementVisitor.class;
    }
    
    /**
     * 适用的数据库方言为 {@code "SQLServer"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "SQLServer";
    }
}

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

package org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement;

import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DALStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DMLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.LCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.TCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement.type.DorisDALStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement.type.DorisDCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement.type.DorisDDLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement.type.DorisDMLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement.type.DorisLCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.engine.doris.visitor.statement.type.DorisTCLStatementVisitor;
import org.apache.shardingsphere.sql.parser.spi.SQLStatementVisitorFacade;

/**
 * 通过 {@link SQLStatementVisitorFacade} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Doris"}。
 * Statement visitor facade for Doris.
 */
public final class DorisStatementVisitorFacade implements SQLStatementVisitorFacade {
    
    /**
     * 返回固定值 {@code DorisDMLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDMLVisitorClass
     */
    @Override
    public Class<? extends DMLStatementVisitor> getDMLVisitorClass() {
        return DorisDMLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code DorisDDLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDDLVisitorClass
     */
    @Override
    public Class<? extends DDLStatementVisitor> getDDLVisitorClass() {
        return DorisDDLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code DorisTCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getTCLVisitorClass
     */
    @Override
    public Class<? extends TCLStatementVisitor> getTCLVisitorClass() {
        return DorisTCLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code DorisLCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getLCLVisitorClass
     */
    @Override
    public Class<? extends LCLStatementVisitor> getLCLVisitorClass() {
        return DorisLCLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code DorisDCLStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDCLVisitorClass
     */
    @Override
    public Class<? extends DCLStatementVisitor> getDCLVisitorClass() {
        return DorisDCLStatementVisitor.class;
    }
    
    /**
     * 返回固定值 {@code DorisDALStatementVisitor.class}.
     *
     * @see SQLStatementVisitorFacade#getDALVisitorClass
     */
    @Override
    public Class<? extends DALStatementVisitor> getDALVisitorClass() {
        return DorisDALStatementVisitor.class;
    }
    
    /**
     * 适用的数据库方言为 {@code "Doris"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Doris";
    }
}

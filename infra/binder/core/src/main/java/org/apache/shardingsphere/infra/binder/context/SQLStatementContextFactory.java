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

package org.apache.shardingsphere.infra.binder.context;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.CommonSQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dal.ExplainStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.AlterViewStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CreateDatabaseObjectStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CreateViewStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CursorHeldSQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CursorStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.DeleteStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.UpdateStatementContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.CursorSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.InternalSQLStatementsSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.DALStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.ExplainStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dcl.DCLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CursorStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.DDLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.procedure.CreateProcedureStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.AlterViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.CreateViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DeleteStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.InsertStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.UpdateStatement;

import java.util.Collections;
import java.util.Optional;

/**
 * 按语句类型选择绑定上下文，例如 SELECT 要额外保存投影、排序、分组和分页信息。规则从这些结构取信息，减少反复检查原始文本的工作。
 * SQL statement context factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SQLStatementContextFactory {
    
    /**
     * 可在本方法内定位到 {@link CommonSQLStatementContext} 的构造表达式.
     * Create SQL statement context.
     *
     * @param metaData 元数据 (metadata)
     * @param sqlStatement 语法解析得到的语句对象 (SQL statement)
     * @param currentDatabaseName 会话当前选用的数据库名 (current database name)
     * @return 已绑定的语句上下文 (SQL statement context)
     */
    public static SQLStatementContext newInstance(final ShardingSphereMetaData metaData, final SQLStatement sqlStatement, final String currentDatabaseName) {
        if (sqlStatement.getAttributes().findAttribute(TableSQLStatementAttribute.class).isPresent()
                && DatabaseTypedSPILoader.findService(DialectCommonSQLStatementContextWarpProvider.class, sqlStatement.getDatabaseType())
                        .map(optional -> optional.getNeedToWarpSQLStatementTypes().contains(sqlStatement.getClass())).orElse(false)) {
            return new CommonSQLStatementContext(sqlStatement);
        }
        if (sqlStatement instanceof DMLStatement) {
            return getDMLStatementContext(metaData, (DMLStatement) sqlStatement, currentDatabaseName);
        }
        if (sqlStatement instanceof DDLStatement) {
            return getDDLStatementContext(metaData, (DDLStatement) sqlStatement, currentDatabaseName);
        }
        if (sqlStatement instanceof DCLStatement) {
            return getDCLStatementContext((DCLStatement) sqlStatement);
        }
        if (sqlStatement instanceof DALStatement) {
            return getDALStatementContext(metaData, (DALStatement) sqlStatement, currentDatabaseName);
        }
        return new CommonSQLStatementContext(sqlStatement);
    }
    
    /**
     * 取得DML语句上下文.
     *
     * @param metaData 元数据
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentDatabaseName 会话当前选用的数据库名
     * @return 已绑定的语句上下文
     */
    private static SQLStatementContext getDMLStatementContext(final ShardingSphereMetaData metaData, final DMLStatement sqlStatement, final String currentDatabaseName) {
        if (sqlStatement instanceof SelectStatement) {
            return new SelectStatementContext((SelectStatement) sqlStatement, metaData, currentDatabaseName, Collections.emptyList());
        }
        if (sqlStatement instanceof UpdateStatement) {
            return new UpdateStatementContext((UpdateStatement) sqlStatement, metaData, currentDatabaseName);
        }
        if (sqlStatement instanceof DeleteStatement) {
            return new DeleteStatementContext((DeleteStatement) sqlStatement, metaData, currentDatabaseName);
        }
        if (sqlStatement instanceof InsertStatement) {
            return new InsertStatementContext((InsertStatement) sqlStatement, metaData, currentDatabaseName);
        }
        return new CommonSQLStatementContext(sqlStatement);
    }
    
    /**
     * 取得DDL语句上下文.
     *
     * @param metaData 元数据
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentDatabaseName 会话当前选用的数据库名
     * @return 已绑定的语句上下文
     */
    private static SQLStatementContext getDDLStatementContext(final ShardingSphereMetaData metaData, final DDLStatement sqlStatement, final String currentDatabaseName) {
        if (sqlStatement instanceof CreateProcedureStatement) {
            return new CreateDatabaseObjectStatementContext((CreateProcedureStatement) sqlStatement, currentDatabaseName, metaData);
        }
        if (sqlStatement instanceof CreateViewStatement) {
            return new CreateViewStatementContext(metaData, (CreateViewStatement) sqlStatement, currentDatabaseName);
        }
        if (sqlStatement instanceof AlterViewStatement) {
            return new AlterViewStatementContext(metaData, (AlterViewStatement) sqlStatement, currentDatabaseName);
        }
        if (sqlStatement instanceof CursorStatement) {
            return new CursorStatementContext(metaData, (CursorStatement) sqlStatement, currentDatabaseName);
        }
        Optional<InternalSQLStatementsSQLStatementAttribute> internalStatements = sqlStatement.getAttributes().findAttribute(InternalSQLStatementsSQLStatementAttribute.class);
        if (internalStatements.isPresent()) {
            return new CreateDatabaseObjectStatementContext(sqlStatement, internalStatements.get().getSqlStatements(), currentDatabaseName, metaData);
        }
        if (sqlStatement.getAttributes().findAttribute(CursorSQLStatementAttribute.class).isPresent()) {
            return new CursorHeldSQLStatementContext(sqlStatement);
        }
        return new CommonSQLStatementContext(sqlStatement);
    }
    
    /**
     * 创建 {@link CommonSQLStatementContext} 作为返回值.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 已绑定的语句上下文
     */
    private static SQLStatementContext getDCLStatementContext(final DCLStatement sqlStatement) {
        return new CommonSQLStatementContext(sqlStatement);
    }
    
    /**
     * 取得DAL语句上下文.
     *
     * @param metaData 元数据
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentDatabaseName 会话当前选用的数据库名
     * @return 已绑定的语句上下文
     */
    private static SQLStatementContext getDALStatementContext(final ShardingSphereMetaData metaData, final DALStatement sqlStatement, final String currentDatabaseName) {
        if (sqlStatement instanceof ExplainStatement) {
            return new ExplainStatementContext(metaData, (ExplainStatement) sqlStatement, currentDatabaseName);
        }
        return new CommonSQLStatementContext(sqlStatement);
    }
}

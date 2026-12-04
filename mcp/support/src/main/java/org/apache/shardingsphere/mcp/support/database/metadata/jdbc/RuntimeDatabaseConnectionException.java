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

package org.apache.shardingsphere.mcp.support.database.metadata.jdbc;

import lombok.Getter;
import org.apache.shardingsphere.mcp.support.database.exception.MCPJDBCErrorCategory;
import org.apache.shardingsphere.mcp.support.database.exception.MCPJDBCExceptionClassifier;

import java.sql.SQLException;

/**
 * 在 MCP 服务 路径上报告 {@code RuntimeDatabaseConnection} 错误。
 * Runtime database connection exception with safe model-facing category.
 */
@Getter
public final class RuntimeDatabaseConnectionException extends RuntimeException {
    
    public static final String CATEGORY_MISSING_JDBC_DRIVER = "missing_jdbc_driver";
    
    public static final String CATEGORY_AUTHENTICATION_FAILED = "authentication_failed";
    
    public static final String CATEGORY_AUTHORIZATION_FAILED = "authorization_failed";
    
    public static final String CATEGORY_CONNECTION_TIMEOUT = "connection_timeout";
    
    public static final String CATEGORY_INVALID_CONFIGURATION = "invalid_configuration";
    
    public static final String CATEGORY_DATABASE_UNAVAILABLE = "database_unavailable";
    
    public static final String CATEGORY_CONNECTION_FAILED = "connection_failed";
    
    public static final String CATEGORY_DATABASE_NOT_VISIBLE = "database_not_visible";
    
    private static final long serialVersionUID = -757957427736251437L;
    
    private final String databaseName;
    
    private final String category;
    
    public RuntimeDatabaseConnectionException(final String databaseName, final String category, final Throwable cause) {
        super(String.format("Runtime database `%s` connection failed: %s.", databaseName, category), cause);
        this.databaseName = databaseName;
        this.category = category;
    }
    
    /**
     * 创建 {@link RuntimeDatabaseConnectionException} 作为返回值。
     * Create missing JDBC driver exception.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param cause cause
     * @return runtime database connection exception
     */
    public static RuntimeDatabaseConnectionException missingJdbcDriver(final String databaseName, final Throwable cause) {
        return new RuntimeDatabaseConnectionException(databaseName, CATEGORY_MISSING_JDBC_DRIVER, cause);
    }
    
    /**
     * 创建 {@link RuntimeDatabaseConnectionException} 作为返回值。
     * Create invalid runtime database configuration exception.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param cause cause
     * @return runtime database connection exception
     */
    public static RuntimeDatabaseConnectionException invalidConfiguration(final String databaseName, final Throwable cause) {
        return new RuntimeDatabaseConnectionException(databaseName, CATEGORY_INVALID_CONFIGURATION, cause);
    }
    
    /**
     * 创建 {@link RuntimeDatabaseConnectionException} 作为返回值。
     * Create connection failure exception.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param cause cause
     * @return runtime database connection exception
     */
    public static RuntimeDatabaseConnectionException connectionFailed(final String databaseName, final SQLException cause) {
        return new RuntimeDatabaseConnectionException(databaseName, resolveCategory(MCPJDBCExceptionClassifier.classify(cause)), cause);
    }
    
    /**
     * 创建 {@link RuntimeDatabaseConnectionException} 作为返回值。
     * Create connection failure exception for a database type.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param databaseType 数据库方言类型 (database type)
     * @param cause cause
     * @return runtime database connection exception
     */
    public static RuntimeDatabaseConnectionException connectionFailed(final String databaseName, final String databaseType, final SQLException cause) {
        return new RuntimeDatabaseConnectionException(databaseName, resolveCategory(MCPJDBCExceptionClassifier.classify(databaseType, cause)), cause);
    }
    
    /**
     * 创建 {@link RuntimeDatabaseConnectionException} 作为返回值。
     * Create database not visible exception.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param cause cause
     * @return runtime database connection exception
     */
    public static RuntimeDatabaseConnectionException databaseNotVisible(final String databaseName, final Throwable cause) {
        return new RuntimeDatabaseConnectionException(databaseName, CATEGORY_DATABASE_NOT_VISIBLE, cause);
    }
    
    private static String resolveCategory(final MCPJDBCErrorCategory category) {
        return switch (category) {
            case TIMEOUT -> CATEGORY_CONNECTION_TIMEOUT;
            case AUTHORIZATION -> CATEGORY_AUTHORIZATION_FAILED;
            case AUTHENTICATION -> CATEGORY_AUTHENTICATION_FAILED;
            case CONNECTION -> CATEGORY_DATABASE_UNAVAILABLE;
            default -> CATEGORY_CONNECTION_FAILED;
        };
    }
}

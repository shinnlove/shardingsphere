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

package org.apache.shardingsphere.data.pipeline.mysql.ingest.incremental.binlog.position;

import com.google.common.base.Preconditions;
import org.apache.shardingsphere.data.pipeline.core.ingest.position.DialectIncrementalPositionManager;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 通过 {@link DialectIncrementalPositionManager} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * Incremental position manager for MySQL.
 */
public final class MySQLIncrementalPositionManager implements DialectIncrementalPositionManager {
    
    private static final String MYSQL_DATABASE_PRODUCT_NAME = "MySQL";
    
    private static final String SHOW_MASTER_STATUS_SQL = "SHOW MASTER STATUS";
    
    private static final String SHOW_BINARY_LOG_STATUS_SQL = "SHOW BINARY LOG STATUS";
    
    /**
     * 处理 {@code init} 时使用 {@link MySQLBinlogPosition}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#init
     */
    @Override
    public MySQLBinlogPosition init(final String data) {
        String[] array = data.split("#");
        Preconditions.checkArgument(2 == array.length, "Unknown binlog position: %s", data);
        return new MySQLBinlogPosition(array[0], Long.parseLong(array[1]));
    }
    
    /**
     * 实现中调用 {@code getConnection}.
     */
    @Override
    public MySQLBinlogPosition init(final DataSource dataSource, final String slotNameSuffix) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return getBinlogPosition(connection);
        }
    }
    
    /**
     * 处理 {@code getBinlogPosition} 时使用 {@link MySQLBinlogPosition}.
     *
     * @param connection 数据库连接
     * @return {@code MySQLBinlogPosition} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private MySQLBinlogPosition getBinlogPosition(final Connection connection) throws SQLException {
        String sql = getShowBinlogStatusSQL(connection);
        try (
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()) {
            resultSet.next();
            return new MySQLBinlogPosition(resultSet.getString(1), resultSet.getLong(2));
        }
    }
    
    /**
     * 上层入口见 {@link #getBinlogPosition}.
     *
     * @param connection 数据库连接
     * @return {@code String} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private String getShowBinlogStatusSQL(final Connection connection) throws SQLException {
        DatabaseMetaData databaseMetaData = connection.getMetaData();
        return isShowBinaryLogStatusSupported(databaseMetaData) ? SHOW_BINARY_LOG_STATUS_SQL : SHOW_MASTER_STATUS_SQL;
    }
    
    /**
     * 上层入口见 {@link #getShowBinlogStatusSQL}.
     *
     * @param databaseMetaData 数据库元数据
     * @return 条件满足时返回 true
     * @throws SQLException 处理过程中抛出此异常
     */
    private boolean isShowBinaryLogStatusSupported(final DatabaseMetaData databaseMetaData) throws SQLException {
        if (!MYSQL_DATABASE_PRODUCT_NAME.equals(databaseMetaData.getDatabaseProductName())) {
            return false;
        }
        int majorVersion = databaseMetaData.getDatabaseMajorVersion();
        return majorVersion > 8 || 8 == majorVersion && databaseMetaData.getDatabaseMinorVersion() >= 4;
    }
    
    /**
     * 适用的数据库方言为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "MySQL";
    }
}

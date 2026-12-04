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

package org.apache.shardingsphere.data.pipeline.postgresql.ingest.incremental.wal.position.slot;

import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * 数据管道中的{@code PostgreSQLSlotManager}，保存{@code decodePlugin}。
 * PostgreSQL slot manager.
 */
@RequiredArgsConstructor
public final class PostgreSQLSlotManager {
    
    private static final String DUPLICATE_OBJECT_ERROR_CODE = "42710";
    
    private final String decodePlugin;
    
    /**
     * Create slot.
     *
     * @param connection connection
     * @param slotNameSuffix slot name suffix
     * @throws SQLException SQL exception
     */
    public void create(final Connection connection, final String slotNameSuffix) throws SQLException {
        String slotName = PostgreSQLSlotNameGenerator.getUniqueSlotName(connection, slotNameSuffix);
        Optional<PostgreSQLReplicationSlotInfo> slotInfo = load(connection, slotName);
        if (!slotInfo.isPresent()) {
            doCreate(connection, slotName);
            return;
        }
        if (null == slotInfo.get().getDatabaseName()) {
            doDrop(connection, slotName);
            doCreate(connection, slotName);
        }
    }
    
    /**
     * 可在本方法内定位到 {@link PostgreSQLReplicationSlotInfo} 的构造表达式.
     *
     * @param connection 数据库连接
     * @param slotName slot name
     * @return 本次调用返回的 {@code Optional<PostgreSQLReplicationSlotInfo>}
     * @throws SQLException 处理过程中抛出此异常
     */
    private Optional<PostgreSQLReplicationSlotInfo> load(final Connection connection, final String slotName) throws SQLException {
        String sql = "SELECT slot_name, database FROM pg_replication_slots WHERE slot_name=? AND plugin=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, slotName);
            preparedStatement.setString(2, decodePlugin);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(new PostgreSQLReplicationSlotInfo(resultSet.getString(1), resultSet.getString(2))) : Optional.empty();
            }
        }
    }
    
    private void doCreate(final Connection connection, final String slotName) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM pg_create_logical_replication_slot(?, ?)")) {
            preparedStatement.setString(1, slotName);
            preparedStatement.setString(2, decodePlugin);
            preparedStatement.execute();
        } catch (final SQLException ex) {
            if (!DUPLICATE_OBJECT_ERROR_CODE.equals(ex.getSQLState())) {
                throw ex;
            }
        }
    }
    
    /**
     * 满足 {@code !load(connection, slotName).isPresent()}时提前结束本次处理。
     * Drop slot if existed.
     *
     * @param connection 数据库连接 (connection)
     * @param slotNameSuffix slot name suffix
     * @throws SQLException SQL exception
     */
    public void dropIfExisted(final Connection connection, final String slotNameSuffix) throws SQLException {
        String slotName = PostgreSQLSlotNameGenerator.getUniqueSlotName(connection, slotNameSuffix);
        if (!load(connection, slotName).isPresent()) {
            return;
        }
        doDrop(connection, slotName);
    }
    
    /**
     * 由 {@link #create} 和 {@link #dropIfExisted} 复用该处理步骤.
     *
     * @param connection 数据库连接
     * @param slotName slot name
     * @throws SQLException 处理过程中抛出此异常
     */
    private void doDrop(final Connection connection, final String slotName) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT pg_drop_replication_slot(?)")) {
            preparedStatement.setString(1, slotName);
            preparedStatement.execute();
        }
    }
}

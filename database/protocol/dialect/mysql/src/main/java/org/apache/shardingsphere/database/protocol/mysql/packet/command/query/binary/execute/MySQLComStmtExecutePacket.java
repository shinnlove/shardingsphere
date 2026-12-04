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

package org.apache.shardingsphere.database.protocol.mysql.packet.command.query.binary.execute;

import com.google.common.base.Preconditions;
import lombok.Getter;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLBinaryColumnType;
import org.apache.shardingsphere.database.protocol.mysql.constant.MySQLNewParametersBoundFlag;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.MySQLCommandPacket;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.MySQLCommandPacketType;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.query.binary.MySQLPreparedStatementParameterType;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.query.binary.execute.protocol.MySQLBinaryProtocolValue;
import org.apache.shardingsphere.database.protocol.mysql.packet.command.query.binary.execute.protocol.MySQLBinaryProtocolValueFactory;
import org.apache.shardingsphere.database.protocol.mysql.payload.MySQLPacketPayload;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 表示 {@code MySQLComStmtExecute} 协议包。
 * COM_STMT_EXECUTE command packet for MySQL.
 *
 * @see <a href="https://dev.mysql.com/doc/dev/mysql-server/latest/page_protocol_com_stmt_execute.html">COM_STMT_EXECUTE</a>
 */
@Getter
public final class MySQLComStmtExecutePacket extends MySQLCommandPacket {
    
    private static final int ITERATION_COUNT = 1;
    
    private static final int NULL_BITMAP_OFFSET = 0;
    
    private static final int UNSIGNED_FLAG = 0x80;
    
    private final MySQLPacketPayload payload;
    
    private final int statementId;
    
    private final int flags;
    
    private final MySQLNullBitmap nullBitmap;
    
    private final MySQLNewParametersBoundFlag newParametersBoundFlag;
    
    private final List<MySQLPreparedStatementParameterType> newParameterTypes;
    
    /**
     * 由 {@code payload.readInt4()} 初始化 {@code statementId}.
     *
     * @param payload 协议负载
     * @param paramCount param count
     */
    public MySQLComStmtExecutePacket(final MySQLPacketPayload payload, final int paramCount) {
        super(MySQLCommandPacketType.COM_STMT_EXECUTE);
        this.payload = payload;
        statementId = payload.readInt4();
        flags = payload.readInt1();
        Preconditions.checkArgument(ITERATION_COUNT == payload.readInt4());
        if (paramCount > 0) {
            nullBitmap = new MySQLNullBitmap(paramCount, NULL_BITMAP_OFFSET);
            for (int i = 0; i < nullBitmap.getNullBitmap().length; i++) {
                nullBitmap.getNullBitmap()[i] = payload.readInt1();
            }
            newParametersBoundFlag = MySQLNewParametersBoundFlag.valueOf(payload.readInt1());
            newParameterTypes = MySQLNewParametersBoundFlag.PARAMETER_TYPE_EXIST == newParametersBoundFlag ? getNewParameterTypes(paramCount) : Collections.emptyList();
        } else {
            nullBitmap = null;
            newParametersBoundFlag = null;
            newParameterTypes = Collections.emptyList();
        }
    }
    
    /**
     * 取得新参数类型集合.
     *
     * @param paramCount param count
     * @return 新参数类型集合
     */
    private List<MySQLPreparedStatementParameterType> getNewParameterTypes(final int paramCount) {
        List<MySQLPreparedStatementParameterType> result = new ArrayList<>(paramCount);
        for (int paramIndex = 0; paramIndex < paramCount; paramIndex++) {
            MySQLBinaryColumnType columnType = MySQLBinaryColumnType.valueOf(payload.readInt1());
            int unsignedFlag = payload.readInt1();
            result.add(new MySQLPreparedStatementParameterType(columnType, unsignedFlag));
        }
        return result;
    }
    
    /**
     * 读取参数列表。
     * Read parameter values from packet.
     *
     * @param paramTypes parameter type of values
     * @param longDataIndexes 长整数数据索引集合 (indexes of long data)
     * @param parameterColumnTypes 参数列类型集合 (column type of parameters from COM_STMT_PREPARE)
     * @return parameter values
     * @throws SQLException SQL exception
     */
    public List<Object> readParameters(final List<MySQLPreparedStatementParameterType> paramTypes, final Set<Integer> longDataIndexes,
                                       final List<MySQLBinaryColumnType> parameterColumnTypes) throws SQLException {
        List<Object> result = new ArrayList<>(paramTypes.size());
        for (int paramIndex = 0; paramIndex < paramTypes.size(); paramIndex++) {
            if (longDataIndexes.contains(paramIndex)) {
                result.add(null);
                continue;
            }
            MySQLPreparedStatementParameterType parameter = paramTypes.get(paramIndex);
            MySQLBinaryColumnType parameterType = parameter.getColumnType();
            MySQLBinaryProtocolValue binaryProtocolValue = MySQLBinaryProtocolValueFactory.getBinaryProtocolValue(parameterType);
            Object value = nullBitmap.isNullParameter(paramIndex)
                    ? null
                    : readParameterValue(binaryProtocolValue, parameterColumnTypes, paramIndex, parameterType, parameter.getUnsignedFlag());
            value = decodeStringParameterValue(parameterColumnTypes, paramIndex, parameterType, value);
            result.add(value);
        }
        return result;
    }
    
    /**
     * 读取参数值.
     *
     * @param binaryProtocolValue 二进制协议值
     * @param parameterColumnTypes 参数列类型集合
     * @param paramIndex param index
     * @param parameterType 参数类型
     * @param unsignedFlag unsigned flag
     * @return {@code Object} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private Object readParameterValue(final MySQLBinaryProtocolValue binaryProtocolValue, final List<MySQLBinaryColumnType> parameterColumnTypes, final int paramIndex,
                                      final MySQLBinaryColumnType parameterType, final int unsignedFlag) throws SQLException {
        if (isStringParameterType(parameterType) && isBinaryColumnType(parameterColumnTypes, paramIndex)) {
            return payload.readStringLenencByBytes();
        }
        Object result = binaryProtocolValue.read(payload, (unsignedFlag & UNSIGNED_FLAG) == UNSIGNED_FLAG);
        return isDateParameter(parameterColumnTypes, paramIndex, parameterType) && result instanceof Timestamp ? new Date(((Timestamp) result).getTime()) : result;
    }
    
    private boolean isDateParameter(final List<MySQLBinaryColumnType> parameterColumnTypes, final int paramIndex, final MySQLBinaryColumnType parameterType) {
        return MySQLBinaryColumnType.DATE == parameterType || MySQLBinaryColumnType.DATE == getParameterColumnType(parameterColumnTypes, paramIndex);
    }
    
    /**
     * 取得参数列类型.
     *
     * @param parameterColumnTypes 参数列类型集合
     * @param paramIndex param index
     * @return 参数列类型
     */
    private MySQLBinaryColumnType getParameterColumnType(final List<MySQLBinaryColumnType> parameterColumnTypes, final int paramIndex) {
        return paramIndex < parameterColumnTypes.size() ? parameterColumnTypes.get(paramIndex) : null;
    }
    
    private boolean isStringParameterType(final MySQLBinaryColumnType parameterType) {
        return MySQLBinaryColumnType.STRING == parameterType || MySQLBinaryColumnType.VAR_STRING == parameterType || MySQLBinaryColumnType.VARCHAR == parameterType;
    }
    
    /**
     * 上层入口见 {@link #readParameterValue}.
     *
     * @param parameterColumnTypes 参数列类型集合
     * @param paramIndex param index
     * @return 条件满足时返回 true
     */
    private boolean isBinaryColumnType(final List<MySQLBinaryColumnType> parameterColumnTypes, final int paramIndex) {
        MySQLBinaryColumnType columnType = getParameterColumnType(parameterColumnTypes, paramIndex);
        return MySQLBinaryColumnType.LONG_BLOB == columnType || MySQLBinaryColumnType.MEDIUM_BLOB == columnType
                || MySQLBinaryColumnType.BLOB == columnType || MySQLBinaryColumnType.TINY_BLOB == columnType;
    }
    
    private Object decodeStringParameterValue(final List<MySQLBinaryColumnType> parameterColumnTypes, final int paramIndex, final MySQLBinaryColumnType parameterType, final Object value) {
        if (!(value instanceof byte[]) || MySQLBinaryColumnType.STRING != parameterType || !isCharacterOrNumericColumnType(parameterColumnTypes, paramIndex)) {
            return value;
        }
        return new String((byte[]) value, payload.getCharset());
    }
    
    /**
     * {@code columnType}为空时返回 {@code false}.
     *
     * @param parameterColumnTypes 参数列类型集合
     * @param paramIndex param index
     * @return 条件满足时返回 true
     */
    private boolean isCharacterOrNumericColumnType(final List<MySQLBinaryColumnType> parameterColumnTypes, final int paramIndex) {
        MySQLBinaryColumnType columnType = getParameterColumnType(parameterColumnTypes, paramIndex);
        if (null == columnType) {
            return false;
        }
        switch (columnType) {
            case STRING:
            case VAR_STRING:
            case VARCHAR:
                return true;
            case TINY:
            case SHORT:
            case LONG:
            case LONGLONG:
            case INT24:
            case FLOAT:
            case DOUBLE:
            case DECIMAL:
            case NEWDECIMAL:
                return true;
            default:
                return false;
        }
    }
}

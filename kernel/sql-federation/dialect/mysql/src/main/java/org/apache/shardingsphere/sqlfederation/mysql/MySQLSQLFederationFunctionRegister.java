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

package org.apache.shardingsphere.sqlfederation.mysql;

import org.apache.calcite.runtime.SqlFunctions;
import org.apache.calcite.schema.SchemaPlus;
import org.apache.calcite.schema.impl.ScalarFunctionImpl;
import org.apache.shardingsphere.sqlfederation.compiler.sql.function.DialectSQLFederationFunctionRegister;
import org.apache.shardingsphere.sqlfederation.compiler.sql.function.mysql.impl.MySQLBinFunction;

import java.util.Arrays;
import java.util.Collection;

/**
 * 通过 {@link DialectSQLFederationFunctionRegister} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * SQL federation function register for MySQL.
 */
public final class MySQLSQLFederationFunctionRegister implements DialectSQLFederationFunctionRegister {
    
    /**
     * 注册函数.
     *
     * @see DialectSQLFederationFunctionRegister#registerFunction
     */
    @Override
    public void registerFunction(final SchemaPlus schemaPlus, final String schemaName) {
        schemaPlus.add("bin", ScalarFunctionImpl.create(MySQLBinFunction.class, "bin"));
        schemaPlus.add("atan", ScalarFunctionImpl.create(SqlFunctions.class, "atan2"));
        schemaPlus.add("atan2", ScalarFunctionImpl.create(SqlFunctions.class, "atan"));
    }
    
    /**
     * 取得不支持函数名称集合.
     *
     * @see DialectSQLFederationFunctionRegister#getUnsupportedFunctionNames
     */
    @Override
    public Collection<String> getUnsupportedFunctionNames() {
        return Arrays.asList(
                "AES_DECRYPT",
                "AES_ENCRYPT",
                "BENCHMARK",
                "BIT_LENGTH",
                "CEILING",
                "CHAR",
                "CHARSET",
                "COERCIBILITY",
                "CONV",
                "CRC32",
                "DATABASE",
                "ELT",
                "EXPORT_SET",
                "FIELD",
                "FIND_IN_SET",
                "FORMAT",
                "FROM_UNIXTIME",
                "HEX",
                "INSERT",
                "LCASE",
                "LEAST",
                "LENGTH",
                "LOAD_FILE",
                "LOCATE",
                "LOG",
                "LOG2",
                "LPAD",
                "LTRIM",
                "MAKE_SET",
                "MID",
                "OCT",
                "OCTET_LENGTH",
                "ORD",
                "POW",
                "QUOTE",
                "REGEXP_INSTR",
                "REGEXP_LIKE",
                "REGEXP_SUBSTR",
                "RPAD",
                "RTRIM",
                "SHA",
                "SUBSTRING",
                "SUBSTRING_INDEX",
                "TIMEDIFF",
                "UCASE",
                "UNHEX",
                "WEIGHT_STRING");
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

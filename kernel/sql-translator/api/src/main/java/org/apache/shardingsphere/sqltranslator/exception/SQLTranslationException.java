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

package org.apache.shardingsphere.sqltranslator.exception;

import org.apache.shardingsphere.infra.exception.external.sql.sqlstate.SQLState;
import org.apache.shardingsphere.infra.exception.external.sql.type.feature.FeatureSQLException;

/**
 * 报告 {@code SQLTranslation} 错误。
 * SQL translation exception.
 */
public abstract class SQLTranslationException extends FeatureSQLException {
    
    private static final long serialVersionUID = -7227697280221442049L;
    
    private static final int FEATURE_CODE = 4;
    
    /**
     * 把SQL 状态码传给 {@code FeatureSQLException}，使捕获方可读取这次失败的信息.
     *
     * @param sqlState SQL状态
     * @param errorCode 错误编码
     * @param reason reason
     * @param messageArgs message args
     */
    protected SQLTranslationException(final SQLState sqlState, final int errorCode, final String reason, final Object... messageArgs) {
        super(sqlState, FEATURE_CODE, errorCode, reason, messageArgs);
    }
}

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

package org.apache.shardingsphere.proxy.frontend.opengauss.authentication.authenticator.impl;

import org.apache.shardingsphere.database.protocol.postgresql.constant.PostgreSQLAuthenticationMethod;
import org.apache.shardingsphere.infra.metadata.user.ShardingSphereUser;
import org.apache.shardingsphere.proxy.frontend.opengauss.authentication.authenticator.OpenGaussAuthenticator;
import org.apache.shardingsphere.proxy.frontend.postgresql.authentication.authenticator.impl.PostgreSQLMD5PasswordAuthenticator;

/**
 * 扩展 {@link OpenGaussAuthenticator}，提供 {@code OpenGaussMD5PasswordAuthenticator} 的专用实现。
 * MD5 password authenticator for openGauss.
 */
public final class OpenGaussMD5PasswordAuthenticator implements OpenGaussAuthenticator {
    
    /**
     * 从新建的 {@link PostgreSQLMD5PasswordAuthenticator} 开始计算，返回表达式最终取 {@code authenticate} 的结果，类型为 {@code boolean}.
     *
     * @see org.apache.shardingsphere.authentication.Authenticator#authenticate
     */
    @Override
    public boolean authenticate(final ShardingSphereUser user, final Object[] authInfo) {
        return new PostgreSQLMD5PasswordAuthenticator().authenticate(user, authInfo);
    }
    
    /**
     * 取 {@code PostgreSQLAuthenticationMethod.MD5.getMethodName} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.authentication.Authenticator#getAuthenticationMethodName
     */
    @Override
    public String getAuthenticationMethodName() {
        return PostgreSQLAuthenticationMethod.MD5.getMethodName();
    }
}

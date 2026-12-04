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

package org.apache.shardingsphere.transaction.xa.atomikos.manager;

import com.atomikos.icatch.config.UserTransactionService;
import com.atomikos.icatch.config.UserTransactionServiceImp;
import com.atomikos.icatch.jta.UserTransactionManager;
import lombok.Getter;
import lombok.SneakyThrows;
import org.apache.shardingsphere.transaction.xa.spi.SingleXAResource;
import org.apache.shardingsphere.transaction.xa.spi.XATransactionManagerProvider;

import javax.sql.XADataSource;
import javax.transaction.RollbackException;
import javax.transaction.SystemException;

/**
 * 通过 {@link XATransactionManagerProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Atomikos"}。
 * Atomikos XA transaction manager provider.
 */
public final class AtomikosTransactionManagerProvider implements XATransactionManagerProvider {
    
    @Getter
    private UserTransactionManager transactionManager;
    
    private UserTransactionService userTransactionService;
    
    /**
     * 此方法实现 {@link XATransactionManagerProvider#init} 定义的契约.
     */
    @Override
    public void init() {
        transactionManager = new UserTransactionManager();
        userTransactionService = new UserTransactionServiceImp();
        userTransactionService.init();
    }
    
    /**
     * 将调用交给 {@code userTransactionService.registerResource}.
     *
     * @see XATransactionManagerProvider#registerRecoveryResource
     */
    @Override
    public void registerRecoveryResource(final String dataSourceName, final XADataSource xaDataSource) {
        userTransactionService.registerResource(new AtomikosXARecoverableResource(dataSourceName, xaDataSource));
    }
    
    /**
     * 将调用交给 {@code userTransactionService.removeResource}.
     *
     * @see XATransactionManagerProvider#removeRecoveryResource
     */
    @Override
    public void removeRecoveryResource(final String dataSourceName, final XADataSource xaDataSource) {
        userTransactionService.removeResource(new AtomikosXARecoverableResource(dataSourceName, xaDataSource));
    }
    
    /**
     * 在此实现中调用 {@code enlistResource}.
     *
     * @see XATransactionManagerProvider#enlistResource
     */
    @SneakyThrows({SystemException.class, RollbackException.class})
    @Override
    public void enlistResource(final SingleXAResource xaResource) {
        transactionManager.getTransaction().enlistResource(xaResource);
    }
    
    /**
     * 将调用交给 {@code userTransactionService.shutdown}.
     *
     * @see XATransactionManagerProvider#close
     */
    @Override
    public void close() {
        userTransactionService.shutdown(true);
    }
    
    /**
     * 此实现的类型标识为 {@code "Atomikos"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "Atomikos";
    }
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code true}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#isDefault
     */
    @Override
    public boolean isDefault() {
        return true;
    }
}

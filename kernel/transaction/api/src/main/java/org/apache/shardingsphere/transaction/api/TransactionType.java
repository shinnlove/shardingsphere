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

package org.apache.shardingsphere.transaction.api;

/**
 * 枚举 事务管理中的{@code TransactionType} 取值。
 * Transaction type.
 */
public enum TransactionType {
    
    LOCAL, XA, BASE;
    
    /**
     * 最终按 {@code XA == transactionType || BASE == transactionType} 判断。
     * Judge whether distributed transaction.
     *
     * @param transactionType 事务类型 (transaction type)
     * @return is distributed transaction or not
     */
    public static boolean isDistributedTransaction(final TransactionType transactionType) {
        return XA == transactionType || BASE == transactionType;
    }
}

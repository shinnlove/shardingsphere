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

package org.apache.shardingsphere.mode.node.rule.tuple.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 定义 {@code RuleNodeTupleKeyListNameGenerator} 注解。其目标与保留期由声明上的元注解决定。
 * Rule node tuple key list name generator.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RuleNodeTupleKeyListNameGenerator {
    
    /**
     * Get node tuple key list name generator class.
     *
     * @return node tuple key list name generator class
     */
    Class<? extends Generator> value();
    
    /**
     * 定义 运行模式与元数据治理中的{@code Generator} 契约.
     */
    interface Generator {
        
        /**
         * Generate name of tuple key.
         * 
         * @param tupleValue tuple value
         * @return generated name
         */
        String generate(Object tupleValue);
    }
}

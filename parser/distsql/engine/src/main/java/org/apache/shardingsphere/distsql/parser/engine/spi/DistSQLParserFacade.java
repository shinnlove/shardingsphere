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

package org.apache.shardingsphere.distsql.parser.engine.spi;

import org.apache.shardingsphere.infra.spi.ShardingSphereSPI;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.parser.SQLLexer;
import org.apache.shardingsphere.sql.parser.api.parser.SQLParser;
import org.apache.shardingsphere.sql.parser.api.visitor.SQLVisitor;

/**
 * 继承 {@link ShardingSphereSPI}，声明更具体的接口契约。
 * DistSQL parser facade.
 */
@SingletonSPI
public interface DistSQLParserFacade extends ShardingSphereSPI {
    
    /**
     * 提供本方言使用的词法分析器类型。
     * Get SQL lexer class type.
     *
     * @return SQL lexer class type
     */
    Class<? extends SQLLexer> getLexerClass();
    
    /**
     * 提供本方言使用的语法分析器类型。
     * Get SQL parser class type.
     *
     * @return SQL parser class type
     */
    Class<? extends SQLParser> getParserClass();
    
    /**
     * 取得访问器类型。
     * Get visitor class.
     *
     * @return visitor class
     */
    Class<? extends SQLVisitor<ASTNode>> getVisitorClass();
}

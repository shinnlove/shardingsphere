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

package org.apache.shardingsphere.data.pipeline.cdc.sink.socket;

import io.netty.channel.Channel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.data.pipeline.cdc.sink.spi.CDCSinkCreationContext;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;

import java.util.Collection;
import java.util.Properties;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.cdc.sink.socket.handler.CDCBackendHandler#startStreaming} 创建，用于在该次处理过程中传递上下文。
 * CDC socket sink creation context for an existing connection.
 */
@RequiredArgsConstructor
@Getter
public final class CDCSocketSinkCreationContext implements CDCSinkCreationContext {
    
    private final Channel channel;
    
    private final ShardingSphereDatabase database;
    
    private final Collection<String> schemaTableNames;
    
    private final Properties properties;
}

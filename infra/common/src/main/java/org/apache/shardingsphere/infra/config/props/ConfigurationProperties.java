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

package org.apache.shardingsphere.infra.config.props;

import org.apache.shardingsphere.infra.props.TypedProperties;

import java.util.Properties;

/**
 * 由 {@link org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData#getProps} 构造。调用方可通过 {@link TypedProperties} 的契约使用该实现。
 * Typed properties of configuration.
 */
public final class ConfigurationProperties extends TypedProperties<ConfigurationPropertyKey> {
    
    public ConfigurationProperties(final Properties props) {
        super(ConfigurationPropertyKey.class, props);
    }
}

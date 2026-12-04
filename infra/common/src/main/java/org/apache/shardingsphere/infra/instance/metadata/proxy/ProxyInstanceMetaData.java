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

package org.apache.shardingsphere.infra.instance.metadata.proxy;

import com.google.common.base.Joiner;
import lombok.Getter;
import org.apache.shardingsphere.infra.instance.metadata.InstanceMetaData;
import org.apache.shardingsphere.infra.instance.metadata.InstanceType;
import org.apache.shardingsphere.infra.instance.util.IpUtils;
import org.apache.shardingsphere.infra.version.ShardingSphereVersion;

/**
 * 由 {@link org.apache.shardingsphere.infra.instance.metadata.InstanceMetaDataFactory#create} 构造。调用方可通过 {@link InstanceMetaData} 的契约使用该实现。
 * Proxy instance meta data.
 */
@Getter
public final class ProxyInstanceMetaData implements InstanceMetaData {
    
    private static final String DELIMITER = "@";
    
    private final String id;
    
    private final String ip;
    
    private final int port;
    
    private final String version;
    
    /**
     * 由 {@code IpUtils.getIp()} 初始化 {@code ip}.
     *
     * @param id 标识
     * @param port 端口号
     */
    public ProxyInstanceMetaData(final String id, final int port) {
        this.id = id;
        ip = IpUtils.getIp();
        this.port = port;
        version = ShardingSphereVersion.VERSION;
    }
    
    /**
     * 由 {@code Integer.parseInt(attributesList[1])} 初始化 {@code port}.
     *
     * @param id 标识
     * @param attributes 以字符串表示的实例属性
     * @param version 版本
     */
    public ProxyInstanceMetaData(final String id, final String attributes, final String version) {
        this.id = id;
        String[] attributesList = attributes.split(DELIMITER);
        ip = attributesList[0];
        port = Integer.parseInt(attributesList[1]);
        this.version = version;
    }
    
    /**
     * 此实现的类型标识为 {@code InstanceType.PROXY}.
     *
     * @see InstanceMetaData#getType
     */
    @Override
    public InstanceType getType() {
        return InstanceType.PROXY;
    }
    
    /**
     * 取得属性集合.
     *
     * @see InstanceMetaData#getAttributes
     */
    @Override
    public String getAttributes() {
        return Joiner.on(DELIMITER).join(ip, port);
    }
}

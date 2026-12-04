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

package org.apache.shardingsphere.driver.jdbc.core.driver;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.spi.exception.ServiceProviderNotFoundException;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.infra.url.core.ShardingSphereURL;
import org.apache.shardingsphere.infra.url.core.arg.URLArgumentLineRender;
import org.apache.shardingsphere.infra.url.core.arg.URLArgumentPlaceholderTypeFactory;
import org.apache.shardingsphere.infra.url.spi.ShardingSphereLocalFileURLLoader;
import org.apache.shardingsphere.infra.url.spi.ShardingSphereModeConfigurationURLLoader;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

/**
 * 根据 JDBC URL 的来源类型查找已注册的加载器。本地文件分支先读取配置再展开参数占位符，模式分支直接返回 ModeConfiguration。
 * ShardingSphere URL load engine.
 */
@RequiredArgsConstructor
public final class ShardingSphereURLLoadEngine {
    
    /** 连接地址.  */
    private final ShardingSphereURL url;
    
    /**
     * 先查找本地配置加载器，再查找模式配置加载器。两种 SPI 都没有匹配项时报告缺失的来源类型。
     * Load configuration content.
     *
     * @return loaded content
     * @throws ServiceProviderNotFoundException service provider not found exception
     */
    public Object loadContent() {
        Optional<ShardingSphereLocalFileURLLoader> localFileURLLoader = TypedSPILoader.findService(ShardingSphereLocalFileURLLoader.class, url.getSourceType());
        if (localFileURLLoader.isPresent()) {
            Collection<String> lines = Arrays.asList(localFileURLLoader.get().load(url.getConfigurationSubject(), url.getQueryProps()).split(System.lineSeparator()));
            return URLArgumentLineRender.render(lines, URLArgumentPlaceholderTypeFactory.valueOf(url.getQueryProps()));
        }
        Optional<ShardingSphereModeConfigurationURLLoader> modeConfigURLLoader = TypedSPILoader.findService(ShardingSphereModeConfigurationURLLoader.class, url.getSourceType());
        if (modeConfigURLLoader.isPresent()) {
            return modeConfigURLLoader.get().load(url.getConfigurationSubject(), url.getQueryProps());
        }
        throw new ServiceProviderNotFoundException(ShardingSphereModeConfigurationURLLoader.class, url.getSourceType());
    }
}

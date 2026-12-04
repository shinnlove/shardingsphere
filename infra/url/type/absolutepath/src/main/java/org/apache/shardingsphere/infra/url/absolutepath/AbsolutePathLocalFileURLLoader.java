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

package org.apache.shardingsphere.infra.url.absolutepath;

import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.url.spi.ShardingSphereLocalFileURLLoader;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 通过 {@link ShardingSphereLocalFileURLLoader} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "absolutepath:"}。
 * Absolute path URL loader.
 */
public final class AbsolutePathLocalFileURLLoader implements ShardingSphereLocalFileURLLoader {
    
    /**
     * 此方法实现 {@link ShardingSphereLocalFileURLLoader#load} 定义的契约.
     */
    @Override
    @SneakyThrows(IOException.class)
    public String load(final String configSubject, final Properties queryProps) {
        return Files.readAllLines(getAbsoluteFile(configSubject).toPath(), StandardCharsets.UTF_8).stream().collect(Collectors.joining(System.lineSeparator()));
    }
    
    /**
     * 创建 {@code File} 作为返回值.
     *
     * @param configurationSubject configuration subject
     * @return 由绝对路径定位的本地文件
     */
    private File getAbsoluteFile(final String configurationSubject) {
        return new File(configurationSubject);
    }
    
    /**
     * 此实现的类型标识为 {@code "absolutepath:"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "absolutepath:";
    }
}

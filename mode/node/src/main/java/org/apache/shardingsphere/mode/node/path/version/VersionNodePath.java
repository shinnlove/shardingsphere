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

package org.apache.shardingsphere.mode.node.path.version;

import org.apache.shardingsphere.mode.node.path.NodePath;
import org.apache.shardingsphere.mode.node.path.engine.generator.NodePathGenerator;

import java.util.regex.Pattern;

/**
 * 运行模式与元数据治理中的{@code VersionNodePath}，保存路径。
 * Version node path.
 */
public final class VersionNodePath {
    
    private static final String ACTIVE_VERSION = "active_version";
    
    private static final String VERSIONS = "versions";
    
    private final String path;
    
    /**
     * 由 {@code NodePathGenerator.toPath(nodePath)} 初始化 {@code path}.
     *
     * @param nodePath 节点路径
     */
    public VersionNodePath(final NodePath nodePath) {
        path = NodePathGenerator.toPath(nodePath);
    }
    
    /**
     * 取 {@code String.join} 的返回值作为本次调用结果。
     * Get active version path.
     *
     * @return active version path
     */
    public String getActiveVersionPath() {
        return String.join("/", path, ACTIVE_VERSION);
    }
    
    /**
     * 取 {@code String.join} 的返回值作为本次调用结果。
     * Get versions path.
     *
     * @return versions path
     */
    public String getVersionsPath() {
        return String.join("/", path, VERSIONS);
    }
    
    /**
     * 取得版本路径。
     * Get version path.
     *
     * @param version 版本 (version)
     * @return version path
     */
    public String getVersionPath(final int version) {
        return String.join("/", getVersionsPath(), String.valueOf(version));
    }
    
    /**
     * Judge whether to active version path.
     *
     * @param path to be judged path
     * @return is active version path or not
     */
    public boolean isActiveVersionPath(final String path) {
        return createActiveVersionPathPattern().matcher(path).find();
    }
    
    /**
     * 创建当前生效版本路径匹配模式.
     *
     * @return {@code Pattern} 类型的结果
     */
    private Pattern createActiveVersionPathPattern() {
        return Pattern.compile(getActiveVersionPath() + "$", Pattern.CASE_INSENSITIVE);
    }
    
    /**
     * Judge whether to versions path.
     *
     * @param path to be judged path
     * @return is versions path or not
     */
    public boolean isVersionsPath(final String path) {
        return createVersionsPathPattern().matcher(path).find();
    }
    
    private Pattern createVersionsPathPattern() {
        return Pattern.compile(getVersionsPath(), Pattern.CASE_INSENSITIVE);
    }
}

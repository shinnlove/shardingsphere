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

package org.apache.shardingsphere.proxy.backend.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.metadata.database.DatabaseNameValidator;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.infra.yaml.config.pojo.rule.YamlGlobalRuleConfiguration;
import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapper;
import org.apache.shardingsphere.proxy.backend.config.validator.ProxyConfigurationLoadResultValidator;
import org.apache.shardingsphere.proxy.backend.config.yaml.YamlProxyDatabaseConfiguration;
import org.apache.shardingsphere.proxy.backend.config.yaml.YamlProxyServerConfiguration;
import org.apache.shardingsphere.proxy.backend.config.yaml.swapper.YamlProxyConfigurationSwapper;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 从配置目录识别全局文件和每库文件。{@link #loadDatabaseConfigurations} 逐库检查名称唯一性，加载结果会在交给启动器前统一校验。
 * Proxy configuration loader.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProxyConfigurationLoader {
    
    /** Proxy 全局配置的默认文件名.  */
    private static final String GLOBAL_CONFIG_FILE = "global.yaml";
    
    /** 每库配置文件的新命名格式，匹配当前目录下的文件名.  */
    private static final Pattern DATABASE_CONFIG_FILE_PATTERN = Pattern.compile("database-.+\\.yaml");
    
    // TODO remove COMPATIBLE_GLOBAL_CONFIG_FILE in next major version
    /**
     * to be removed.
     *
     * @deprecated to be removed
     */
    @Deprecated
    private static final String COMPATIBLE_GLOBAL_CONFIG_FILE = "server.yaml";
    
    // TODO remove COMPATIBLE_DATABASE_CONFIG_FILE_PATTERN in next major version
    /**
     * to be removed.
     *
     * @deprecated to be removed
     */
    @Deprecated
    private static final Pattern COMPATIBLE_DATABASE_CONFIG_FILE_PATTERN = Pattern.compile("config-.+\\.yaml");
    
    /**
     * 装配全局配置和按逻辑库名索引的库配置，验证后把结果交给 Proxy 启动器。
     * Load configuration of ShardingSphere-Proxy.
     *
     * @param path 路径 (configuration path of ShardingSphere-Proxy)
     * @return 载入并校验后的代理配置 (configuration load result of ShardingSphere-Proxy)
     * @throws IOException 配置或底层 I/O 操作失败 (IO exception)
     */
    public static ProxyConfigurationLoadResult load(final String path) throws IOException {
        YamlProxyServerConfiguration serverConfig = loadServerConfiguration(getGlobalConfigFile(path));
        File configPath = getResourceFile(path);
        Collection<ProxyDatabaseConfiguration> databaseConfigs = loadDatabaseConfigurations(configPath);
        ProxyConfigurationLoadResult result = new YamlProxyConfigurationSwapper().swap(serverConfig, databaseConfigs.stream()
                .collect(Collectors.toMap(ProxyDatabaseConfiguration::getDatabaseName, each -> each, (oldValue, currentValue) -> oldValue, LinkedHashMap::new)));
        ProxyConfigurationLoadResultValidator.validate(result);
        return result;
    }
    
    /**
     * 依次探查文件系统的 global.yaml、server.yaml，再按同样的新旧顺序尝试类路径资源.
     *
     * @param path 路径
     * @return 全局配置文件
     */
    private static File getGlobalConfigFile(final String path) {
        File globalFile = new File(path, GLOBAL_CONFIG_FILE);
        if (globalFile.exists()) {
            return globalFile;
        }
        File compatibleFile = new File(path, COMPATIBLE_GLOBAL_CONFIG_FILE);
        if (compatibleFile.exists()) {
            return compatibleFile;
        }
        File classpathGlobal = getResourceFile(String.join("/", path, GLOBAL_CONFIG_FILE));
        if (classpathGlobal.exists()) {
            return classpathGlobal;
        }
        return getResourceFile(String.join("/", path, COMPATIBLE_GLOBAL_CONFIG_FILE));
    }
    
    /**
     * 满足 {@code result.exists()}时返回 {@code result}.
     *
     * @param path 路径
     * @return 定位到的本地资源路径，可以是文件或目录
     */
    @SneakyThrows(URISyntaxException.class)
    private static File getResourceFile(final String path) {
        File result = new File(path);
        if (result.exists()) {
            return result;
        }
        URL url = ProxyConfigurationLoader.class.getResource(path);
        return null == url ? result : new File(url.toURI());
    }
    
    /**
     * 加载服务端配置.
     *
     * @param yamlFile YAML 配置文件
     * @return {@code YamlProxyServerConfiguration} 类型的结果
     * @throws IOException 配置或底层 I/O 操作失败
     */
    private static YamlProxyServerConfiguration loadServerConfiguration(final File yamlFile) throws IOException {
        YamlProxyServerConfiguration result = YamlEngine.unmarshal(yamlFile, YamlProxyServerConfiguration.class);
        return rebuildGlobalRuleConfiguration(result);
    }
    
    /**
     * 先从规则集合移除原有的全局规则配置，再将全局配置中明确提供的权限、事务、时钟、解析、翻译及联邦查询配置加入集合，返回同一个配置对象.
     *
     * @param serverConfig 从全局配置反序列化的服务端对象
     * @return 已重建全局规则列表的服务端配置
     */
    private static YamlProxyServerConfiguration rebuildGlobalRuleConfiguration(final YamlProxyServerConfiguration serverConfig) {
        serverConfig.getRules().removeIf(YamlGlobalRuleConfiguration.class::isInstance);
        if (null != serverConfig.getAuthority()) {
            serverConfig.getRules().add(serverConfig.getAuthority());
        }
        if (null != serverConfig.getTransaction()) {
            serverConfig.getRules().add(serverConfig.getTransaction());
        }
        if (null != serverConfig.getGlobalClock()) {
            serverConfig.getRules().add(serverConfig.getGlobalClock());
        }
        if (null != serverConfig.getSqlParser()) {
            serverConfig.getRules().add(serverConfig.getSqlParser());
        }
        if (null != serverConfig.getSqlTranslator()) {
            serverConfig.getRules().add(serverConfig.getSqlTranslator());
        }
        if (null != serverConfig.getSqlFederation()) {
            serverConfig.getRules().add(serverConfig.getSqlFederation());
        }
        return serverConfig;
    }
    
    /**
     * 加载数据库配置集合.
     *
     * @param configPath 配置路径
     * @return 结果
     * @throws IOException 配置或底层 I/O 操作失败
     */
    private static Collection<ProxyDatabaseConfiguration> loadDatabaseConfigurations(final File configPath) throws IOException {
        File[] ruleConfigFiles = findRuleConfigurationFiles(configPath);
        Collection<String> loadedDatabaseNames = new HashSet<>(ruleConfigFiles.length);
        Collection<ProxyDatabaseConfiguration> result = new LinkedList<>();
        for (File each : ruleConfigFiles) {
            loadDatabaseConfiguration(each).ifPresent(databaseConfig -> {
                ShardingSpherePreconditions.checkState(loadedDatabaseNames.add(databaseConfig.getDatabaseName()),
                        () -> new IllegalStateException(String.format("Database name `%s` must unique at all database configurations.", databaseConfig.getDatabaseName())));
                result.add(databaseConfig);
            });
        }
        return result;
    }
    
    /**
     * 跳过空配置，校验库名和同一文件内重复的规则类型，再交回上层进行跨文件重名检查.
     *
     * @param yamlFile YAML 配置文件
     * @return 匹配到的值，无匹配时为 Optional.empty()
     * @throws IOException 配置或底层 I/O 操作失败
     */
    private static Optional<ProxyDatabaseConfiguration> loadDatabaseConfiguration(final File yamlFile) throws IOException {
        YamlProxyDatabaseConfiguration yamlConfig = YamlEngine.unmarshal(yamlFile, YamlProxyDatabaseConfiguration.class);
        if (yamlConfig.isEmpty()) {
            return Optional.empty();
        }
        ProxyDatabaseConfiguration result = new YamlProxyConfigurationSwapper().swap(yamlConfig);
        ShardingSpherePreconditions.checkNotNull(result.getDatabaseName(), () -> new NullPointerException(String.format("Property `databaseName` in file `%s` is required.", yamlFile.getName())));
        DatabaseNameValidator.validate(result.getDatabaseName());
        checkDuplicateRule(result.getRules(), yamlFile);
        return Optional.of(result);
    }
    
    /**
     * 按 Java 规则配置类计数，同一库文件内出现多份同类型规则时给出重复标签错误.
     *
     * @param ruleConfigs 规则配置集合
     * @param yamlFile YAML 配置文件
     */
    private static void checkDuplicateRule(final Collection<RuleConfiguration> ruleConfigs, final File yamlFile) {
        if (ruleConfigs.isEmpty()) {
            return;
        }
        Map<Class<? extends RuleConfiguration>, Long> ruleConfigTypeCountMap = ruleConfigs.stream().collect(Collectors.groupingBy(RuleConfiguration::getClass, Collectors.counting()));
        Optional<Entry<Class<? extends RuleConfiguration>, Long>> duplicateRuleConfig = ruleConfigTypeCountMap.entrySet().stream().filter(each -> each.getValue() > 1L).findFirst();
        ShardingSpherePreconditions.checkState(!duplicateRuleConfig.isPresent(),
                () -> new IllegalStateException(String.format("Duplicate rule tag `!%s` in file `%s`", getDuplicateRuleTagName(duplicateRuleConfig.get().getKey()), yamlFile.getName())));
    }
    
    /**
     * 上层入口见 {@link #checkDuplicateRule}.
     *
     * @param ruleConfigClass 规则配置类
     * @return {@code Object} 类型的结果
     */
    @SuppressWarnings("rawtypes")
    private static Object getDuplicateRuleTagName(final Class<? extends RuleConfiguration> ruleConfigClass) {
        Optional<YamlRuleConfigurationSwapper> result = ShardingSphereServiceLoader.getServiceInstances(YamlRuleConfigurationSwapper.class)
                .stream().filter(each -> ruleConfigClass.equals(each.getTypeClass())).findFirst();
        return result.orElseThrow(() -> new IllegalStateException("Not find rule tag name of class " + ruleConfigClass));
    }
    
    /**
     * 在当前目录匹配 database-*.yaml 和兼容的 config-*.yaml，文件内容中的 databaseName 决定逻辑库名.
     *
     * @param path 路径
     * @return {@code File[]} 类型的结果
     */
    private static File[] findRuleConfigurationFiles(final File path) {
        return path.listFiles(each -> DATABASE_CONFIG_FILE_PATTERN.matcher(each.getName()).matches() || COMPATIBLE_DATABASE_CONFIG_FILE_PATTERN.matcher(each.getName()).matches());
    }
}

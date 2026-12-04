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

package org.apache.shardingsphere.agent.core.plugin.classloader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.Optional;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;

/**
 * 由 {@link ClassLoaderContext#getPluginClassLoader} 构造。
 * Agent plugin class loader.
 */
public final class AgentPluginClassLoader extends ClassLoader {
    
    static {
        registerAsParallelCapable();
    }
    
    private final Collection<JarFile> extraJars;
    
    public AgentPluginClassLoader(final ClassLoader appClassLoader, final Collection<JarFile> extraJars) {
        super(appClassLoader);
        this.extraJars = extraJars;
    }
    
    /**
     * 查找类型.
     */
    @Override
    protected Class<?> findClass(final String name) throws ClassNotFoundException {
        String path = convertClassNameToPath(name);
        for (JarFile each : extraJars) {
            ZipEntry entry = each.getEntry(path);
            if (null == entry) {
                continue;
            }
            try {
                definePackage(name, each);
                return defineClass(name, each, entry);
            } catch (final IOException ex) {
                throw new ClassNotFoundException(name, ex);
            }
        }
        throw new ClassNotFoundException(name);
    }
    
    /**
     * 转换类型名称到路径.
     *
     * @param className 类型名称
     * @return {@code String} 类型的结果
     */
    private String convertClassNameToPath(final String className) {
        return String.join("", className.replace(".", "/"), ".class");
    }
    
    /**
     * 满足 {@code -1 == index}时提前结束本次处理.
     *
     * @param className 类型名称
     * @param extraJar extra jar
     * @throws IOException 处理过程中抛出此异常
     */
    private void definePackage(final String className, final JarFile extraJar) throws IOException {
        int index = className.lastIndexOf('.');
        if (-1 == index) {
            return;
        }
        String packageName = className.substring(0, index);
        if (null == getPackage(packageName)) {
            definePackage(packageName, extraJar.getManifest());
        }
    }
    
    private void definePackage(final String name, final Manifest manifest) {
        Attributes attributes = manifest.getMainAttributes();
        String specTitle = attributes.getValue(Attributes.Name.SPECIFICATION_TITLE);
        String specVersion = attributes.getValue(Attributes.Name.SPECIFICATION_VERSION);
        String specVendor = attributes.getValue(Attributes.Name.SPECIFICATION_VENDOR);
        String implTitle = attributes.getValue(Attributes.Name.IMPLEMENTATION_TITLE);
        String implVersion = attributes.getValue(Attributes.Name.IMPLEMENTATION_VERSION);
        String implVendor = attributes.getValue(Attributes.Name.IMPLEMENTATION_VENDOR);
        definePackage(name, specTitle, specVersion, specVendor, implTitle, implVersion, implVendor, null);
    }
    
    private Class<?> defineClass(final String name, final JarFile extraJar, final ZipEntry entry) throws IOException {
        byte[] data = toByteArray(extraJar.getInputStream(entry));
        return defineClass(name, data, 0, data.length);
    }
    
    /**
     * 为 {@link #defineClass} 计算所需结果，返回路径使用 {@code result.toByteArray()}.
     *
     * @param inStream 中流
     * @return {@code byte[]} 类型的结果
     * @throws IOException 处理过程中抛出此异常
     */
    private static byte[] toByteArray(final InputStream inStream) throws IOException {
        int buffSize = 2048;
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        try {
            byte[] buffer = new byte[buffSize];
            int len;
            while ((len = inStream.read(buffer)) != -1) {
                result.write(buffer, 0, len);
            }
        } finally {
            result.close();
            inStream.close();
        }
        return result.toByteArray();
    }
    
    /**
     * 查找资源集合.
     */
    @Override
    protected Enumeration<URL> findResources(final String name) {
        Collection<URL> result = new LinkedList<>();
        for (JarFile each : extraJars) {
            findResource(name, each).ifPresent(result::add);
        }
        return Collections.enumeration(result);
    }
    
    /**
     * 查找资源.
     */
    @Override
    protected URL findResource(final String name) {
        return extraJars.stream().map(each -> findResource(name, each)).filter(Optional::isPresent).findFirst().filter(Optional::isPresent).map(Optional::get).orElse(null);
    }
    
    /**
     * {@code entry}为空时返回 {@code Optional.empty()}.
     *
     * @param name 名称
     * @param extraJar extra jar
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<URL> findResource(final String name, final JarFile extraJar) {
        JarEntry entry = extraJar.getJarEntry(name);
        if (null == entry) {
            return Optional.empty();
        }
        try {
            return Optional.of(new URL(String.format("jar:file:%s!/%s", extraJar.getName(), name)));
        } catch (final MalformedURLException ignored) {
            return Optional.empty();
        }
    }
}

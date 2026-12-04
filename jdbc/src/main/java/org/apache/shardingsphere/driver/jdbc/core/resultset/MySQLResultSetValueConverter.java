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

package org.apache.shardingsphere.driver.jdbc.core.resultset;

import org.apache.shardingsphere.infra.exception.kernel.data.UnsupportedDataTypeConversionException;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.impl.driver.jdbc.type.util.ResultSetUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.sql.SQLFeatureNotSupportedException;
import java.util.regex.Pattern;

/**
 * 通过 {@link DialectResultSetValueConverter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "MySQL"}。
 * MySQL result set value converter.
 */
public final class MySQLResultSetValueConverter implements DialectResultSetValueConverter {
    
    private static final Pattern FLOATING_POINT_PATTERN = Pattern.compile("-?\\d*\\.\\d*");
    
    private static final Pattern INTEGER_PATTERN = Pattern.compile("-?\\d+");
    
    /**
     * 根据目标 Java 类型选择 MySQL 结果值的转换分支，无法支持的源值或目标类型走异常处理.
     *
     * @see DialectResultSetValueConverter#convertValue
     */
    @Override
    public Object convertValue(final Object value, final Class<?> convertType) throws SQLFeatureNotSupportedException {
        if (!(value instanceof String)) {
            return ResultSetUtils.convertValue(value, convertType);
        }
        String stringValue = (String) value;
        try {
            switch (convertType.getName()) {
                case "boolean":
                case "java.lang.Boolean":
                    return !stringValue.isEmpty() && convertBooleanValue(stringValue, convertType);
                case "byte":
                case "java.lang.Byte":
                    return stringValue.isEmpty() ? (byte) 0 : convertByteValue(stringValue, convertType);
                case "short":
                case "java.lang.Short":
                    return stringValue.isEmpty() ? (short) 0 : convertIntegralValue(stringValue, convertType).shortValueExact();
                case "int":
                case "java.lang.Integer":
                    return stringValue.isEmpty() ? 0 : convertIntegralValue(stringValue, convertType).intValueExact();
                case "long":
                case "java.lang.Long":
                    return stringValue.isEmpty() ? 0L : convertIntegralValue(stringValue, convertType).longValueExact();
                case "double":
                case "java.lang.Double":
                    return stringValue.isEmpty() ? 0.0D : convertNumericValue(stringValue, convertType).doubleValue();
                case "float":
                case "java.lang.Float":
                    return stringValue.isEmpty() ? 0.0F : convertNumericValue(stringValue, convertType).floatValue();
                case "java.math.BigDecimal":
                    return stringValue.isEmpty() ? BigDecimal.ZERO : convertNumericValue(stringValue, convertType);
                default:
                    return ResultSetUtils.convertValue(value, convertType);
            }
        } catch (final NumberFormatException | ArithmeticException ignored) {
            throw new UnsupportedDataTypeConversionException(convertType, value);
        }
    }
    
    /**
     * 此实现的类型标识为 {@code "MySQL"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "MySQL";
    }
    
    /**
     * 满足 {@code 1 != bytes.length}时抛出 {@code UnsupportedDataTypeConversionException}.
     *
     * @param value 值
     * @param convertType 转换类型
     * @return {@code byte} 类型的结果
     * @throws UnsupportedDataTypeConversionException 命中方法体中的异常分支
     */
    private byte convertByteValue(final String value, final Class<?> convertType) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (1 != bytes.length) {
            throw new UnsupportedDataTypeConversionException(convertType, value);
        }
        return bytes[0];
    }
    
    /**
     * 按 MySQL 转换规则解释输入字符串并生成布尔值，非法表示触发类型转换异常.
     *
     * @param value 值
     * @param convertType 转换类型
     * @return {@code Boolean} 类型的结果
     * @throws UnsupportedDataTypeConversionException 命中方法体中的异常分支
     */
    private Boolean convertBooleanValue(final String value, final Class<?> convertType) {
        if ("Y".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value) || "T".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("N".equalsIgnoreCase(value) || "no".equalsIgnoreCase(value) || "F".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return false;
        }
        if (value.contains("e") || value.contains("E") || FLOATING_POINT_PATTERN.matcher(value).matches()) {
            return convertDoubleToBoolean(Double.parseDouble(value));
        }
        if (INTEGER_PATTERN.matcher(value).matches()) {
            return isSignedLong(value) ? longToBoolean(Long.parseLong(value)) : convertBigIntegerToBoolean(new BigInteger(value));
        }
        throw new UnsupportedDataTypeConversionException(convertType, value);
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedDataTypeConversionException} 说明失败原因.
     *
     * @param value 值
     * @param convertType 转换类型
     * @return {@code BigDecimal} 类型的结果
     * @throws UnsupportedDataTypeConversionException 命中方法体中的异常分支
     */
    private BigDecimal convertIntegralValue(final String value, final Class<?> convertType) {
        if (value.contains("e") || value.contains("E") || FLOATING_POINT_PATTERN.matcher(value).matches()) {
            return BigDecimal.valueOf(Double.parseDouble(value)).setScale(0, RoundingMode.DOWN);
        }
        if (INTEGER_PATTERN.matcher(value).matches()) {
            return convertIntegerValue(value);
        }
        throw new UnsupportedDataTypeConversionException(convertType, value);
    }
    
    /**
     * 将输入文本转换为 BigDecimal，无法解析的值按目标类型报告转换失败.
     *
     * @param value 值
     * @param convertType 转换类型
     * @return {@code BigDecimal} 类型的结果
     * @throws UnsupportedDataTypeConversionException 命中方法体中的异常分支
     */
    private BigDecimal convertNumericValue(final String value, final Class<?> convertType) {
        if (value.contains("e") || value.contains("E") || FLOATING_POINT_PATTERN.matcher(value).matches()) {
            return BigDecimal.valueOf(Double.parseDouble(value));
        }
        if (INTEGER_PATTERN.matcher(value).matches()) {
            return convertIntegerValue(value);
        }
        throw new UnsupportedDataTypeConversionException(convertType, value);
    }
    
    /**
     * 转换整数值.
     *
     * @param value 值
     * @return {@code BigDecimal} 类型的结果
     */
    private BigDecimal convertIntegerValue(final String value) {
        return isSignedLong(value) ? BigDecimal.valueOf(Long.parseLong(value)) : new BigDecimal(new BigInteger(value));
    }
    
    /**
     * 由 {@link #convertBooleanValue} 和 {@link #convertIntegerValue} 复用该处理步骤.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean isSignedLong(final String value) {
        return '-' == value.charAt(0) || value.length() <= 18 && value.charAt(0) >= '0' && value.charAt(0) <= '8';
    }
    
    /**
     * 最终按 {@code -1L == value || value > 0L} 判断.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean longToBoolean(final long value) {
        return -1L == value || value > 0L;
    }
    
    /**
     * 最终按 {@code value > 0.0D || -1.0D == value} 判断.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean convertDoubleToBoolean(final double value) {
        return value > 0.0D || -1.0D == value;
    }
    
    /**
     * 最终按 {@code value.signum() > 0 || BigInteger.valueOf(-1L).equals(value)} 判断.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean convertBigIntegerToBoolean(final BigInteger value) {
        return value.signum() > 0 || BigInteger.valueOf(-1L).equals(value);
    }
}

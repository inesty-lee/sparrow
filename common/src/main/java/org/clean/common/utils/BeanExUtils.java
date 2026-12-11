package org.clean.common.utils;

import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.beans.PropertyDescriptor;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class BeanExUtils extends BeanUtils {

    private BeanExUtils() {
    }

    private static String[] getNullPropertyNames(Object source, boolean flag) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        PropertyDescriptor[] pds = src.getPropertyDescriptors();
        Set<String> emptyNames = new HashSet<>();
        for (PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (Objects.isNull(srcValue)) {
                emptyNames.add(pd.getName());
            }
            if (flag && srcValue instanceof String) {
                emptyNames.add(pd.getName());
            }
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }

    /**
     * 复制的时候忽略null而不忽略String的""
     *
     * @param src    源对象
     * @param target 目标对象
     */
    public static void copyPropertiesIgnoreNull(Object src, Object target) {
        copyProperties(src, target, getNullPropertyNames(src, false));
    }

    /**
     * 复制的时候忽略null和String的"",空串
     * 参考apache的StringUtils.isBlank()
     *
     * @param src    源对象
     * @param target 目标对象
     */
    public static void copyPropertiesIgnoreBlank(Object src, Object target) {
        copyProperties(src, target, getNullPropertyNames(src, true));
    }

    /**
     * 复制的时候忽略null和String的"",空串
     * 参考apache的StringUtils.isBlank()
     *
     * @param src    源对象
     * @param target 目标对象
     */
    public static void copyPropertiesExcludeFields(Object src, Object target, String[] fieldNames) {
        String[] nullProperties = getNullPropertyNames(src, false);
        copyProperties(src, target, ArrayUtils.addAll(nullProperties, fieldNames));
    }

    public static <T, K> T convert(K obj, Class<T> cls) {
        if (obj == null) {
            return null;
        }
        try {
            T t = cls.newInstance();
            copyPropertiesIgnoreNull(obj, t);
            return t;
        } catch (Exception ex) {
            return null;
        }
    }
    public static <T, K> T convert(K source, T target) {
        if (source == null) {
            return null;
        }
        try {
            copyPropertiesIgnoreNull(source, target);
            return target;
        } catch (Exception ex) {
            return null;
        }
    }
    public static <T, K> T convert(K source, T target, boolean ignoreNull) {
        if (source == null) {
            return null;
        }
        try {
            if (ignoreNull) {
                copyPropertiesIgnoreNull(source, target);
            }else {
                copyProperties(source, target);
            }
            return target;
        } catch (Exception ex) {
            return null;
        }
    }
    public static <T, K> Optional<T> convertOpt(K obj, T t) {
        if (obj == null) {
            return Optional.empty();
        }
        try {
            copyPropertiesIgnoreNull(obj, t);
            return Optional.of(t);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}

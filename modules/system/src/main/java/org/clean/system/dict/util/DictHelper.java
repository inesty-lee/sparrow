package org.clean.system.dict.util;

import org.clean.system.dict.entity.SysDict;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典便捷工具：业务代码取字典标签（value → label）等。
 *
 * <p>数据走 {@link DictCacheHelper} 的 Redis 缓存，减少数据库查询。
 */
public class DictHelper {

    private DictHelper() {
    }

    /**
     * 取多个分类的 value → label 映射
     */
    public static Map<String, String> getDictValueLabelMap(String... categoryCodes) {
        if (categoryCodes == null || categoryCodes.length == 0) {
            return Collections.emptyMap();
        }

        List<SysDict> dicts = new ArrayList<>();
        for (String code : categoryCodes) {
            dicts.addAll(DictCacheHelper.getCachedDictList(code));
        }

        return dicts.stream()
                .filter(d -> d.getDictValue() != null)
                .collect(Collectors.toMap(SysDict::getDictValue, SysDict::getDictLabel, (a, b) -> a));
    }

    /**
     * 取多个分类的 value → 字典项 映射（需要 dictStyle 等附加字段时用）
     */
    public static Map<String, Map<String, String>> getDictValueLabelMapByCategory(String... categoryCodes) {
        if (categoryCodes == null || categoryCodes.length == 0) {
            return Collections.emptyMap();
        }

        Map<String, Map<String, String>> result = new HashMap<>();
        for (String code : categoryCodes) {
            result.put(code, new HashMap<>());
            for (SysDict dict : DictCacheHelper.getCachedDictList(code)) {
                if (dict.getDictValue() != null) {
                    result.get(code).put(dict.getDictValue(), dict.getDictLabel());
                }
            }
        }
        return result;
    }

    /**
     * 取字典标签
     */
    public static String getDictLabel(String categoryCode, String dictValue) {
        if (categoryCode == null || dictValue == null) {
            return null;
        }
        return getDictValueLabelMap(categoryCode).get(dictValue);
    }

    /**
     * 取逗号分隔的多值字典标签（如 "1,2" → "男,女"）
     */
    public static String getDictLabels(String categoryCode, String dictValues, String separator) {
        if (categoryCode == null || dictValues == null || dictValues.isEmpty()) {
            return null;
        }
        Map<String, String> map = getDictValueLabelMap(categoryCode);
        return Arrays.stream(dictValues.split(","))
                .map(map::get)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(separator));
    }
}

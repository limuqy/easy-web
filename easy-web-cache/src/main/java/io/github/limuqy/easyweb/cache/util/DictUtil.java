package io.github.limuqy.easyweb.cache.util;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.limuqy.easyweb.cache.annotation.DataDictionary;
import io.github.limuqy.easyweb.cache.service.DictCacheService;
import io.github.limuqy.easyweb.cache.template.CacheTemplate;
import io.github.limuqy.easyweb.core.util.BeanUtil;
import io.github.limuqy.easyweb.core.util.CollectionUtil;
import io.github.limuqy.easyweb.core.util.StringUtil;
import io.github.limuqy.easyweb.model.cache.DictValueEntity;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 数据字典工具
 */
@Component
public class DictUtil {

    private static CacheTemplate cacheTemplate;
    private static DictCacheService dictCacheService;
    private static final ThreadLocal<Map<String, Map<String, DictValueEntity>>> COMPLETE_DICT_MAP_THREAD_LOCAL = new ThreadLocal<>();
    private static final ConcurrentHashMap<Class<?>, List<Field>> DICT_FIELDS_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Set<String>> ALL_FIELD_NAMES_CACHE = new ConcurrentHashMap<>();
    public static final String MODULE_DICTIONARY = "dictionary";

    private DictUtil(CacheTemplate cacheTemplate, DictCacheService dictCacheService) {
        DictUtil.cacheTemplate = cacheTemplate;
        DictUtil.dictCacheService = dictCacheService;
    }

    public static String getMeaning(String dictCode, String code) {
        if (StringUtil.isBlank(dictCode) || StringUtil.isBlank(code)) {
            return code;
        }
        String meaning = null;
        Map<String, DictValueEntity> dictionaryMap = getDictionaryMap(dictCode);
        if (CollectionUtil.isNotEmpty(dictionaryMap)) {
            DictValueEntity dictValue = dictionaryMap.get(code);
            if (Objects.nonNull(dictValue)) {
                meaning = dictValue.getValue();
            }
        }
        if (meaning == null) {
            meaning = code;
        }
        return meaning;
    }

    public static String getMeaning(String dictCode, String code, String split) {
        if (StringUtil.isEmpty(split)) {
            return getMeaning(dictCode, code);
        }
        return Stream.of(code.split(split)).map(c -> getMeaning(dictCode, c)).collect(Collectors.joining(split));
    }

    public static String getMeaningCode(String dictCode, String meaning) {
        if (StringUtil.isEmpty(meaning) || StringUtil.isEmpty(dictCode)) {
            return meaning;
        }
        String meaningCode = meaning;
        Map<String, DictValueEntity> dictionaryMap = getDictionaryMap(dictCode);
        if (CollectionUtil.isEmpty(dictionaryMap.values())) {
            meaningCode = meaning;
        } else {
            for (DictValueEntity map : dictionaryMap.values()) {
                if (meaning.equals(map.getValue())) {
                    meaningCode = map.getCode();
                    break;
                }
            }
        }
        return meaningCode;
    }

    public static Map<String, String> getDictionaryValueMap(String dictCode) {
        Map<String, DictValueEntity> dictionaryMap = getDictionaryMap(dictCode);
        Map<String, String> values = new HashMap<>();
        if (CollectionUtil.isEmpty(dictionaryMap)) {
            return new HashMap<>();
        }
        dictionaryMap.values().forEach(valueMap -> values.put(valueMap.getCode(), valueMap.getValue()));
        return values;
    }

    public static Map<String, DictValueEntity> getDictionaryMap(String dictCode) {
        Map<String, DictValueEntity> map = new LinkedHashMap<>();
        if (StringUtil.isEmpty(dictCode)) {
            return map;
        }
        return getCacheMap(dictCode);
    }

    public static void clear() {
        COMPLETE_DICT_MAP_THREAD_LOCAL.remove();
    }

    private static Map<String, DictValueEntity> getCacheMap(String dictCode) {
        Map<String, Map<String, DictValueEntity>> dictMap = COMPLETE_DICT_MAP_THREAD_LOCAL.get();
        if (dictMap == null) {
            dictMap = new HashMap<>();
            COMPLETE_DICT_MAP_THREAD_LOCAL.set(dictMap);
        }
        if (dictMap.containsKey(dictCode)) {
            return dictMap.get(dictCode);
        }
        Map<String, DictValueEntity> map = getMap(dictCode);
        dictMap.put(dictCode, map);
        return map;
    }

    private static Map<String, DictValueEntity> getMap(String dictCode) {
        if (dictCacheService != null) {
            return dictCacheService.getDictionaryMap(dictCode);
        }
        // 降级：DictCacheService 未注入时直接使用 cacheTemplate
        if (cacheTemplate == null) {
            return new HashMap<>();
        }
        Map<String, DictValueEntity> map = cacheTemplate.get(MODULE_DICTIONARY, dictCode, new TypeReference<Map<String, DictValueEntity>>() {
        });
        if (CollectionUtil.isEmpty(map)) {
            map = new HashMap<>();
        }
        return map;
    }

    public static <T> void setMeaningValue(Collection<T> collection) {
        collection.forEach(DictUtil::setMeaningValue);
    }

    public static <T> void setMeaningValue(T t) {
        if (Objects.isNull(t)) {
            return;
        }
        Class<?> clazz = t.getClass();
        List<Field> fieldList = DICT_FIELDS_CACHE.computeIfAbsent(clazz, k ->
                FieldUtils.getAllFieldsList(k).stream()
                        .filter((field) -> field.getAnnotation(DataDictionary.class) != null)
                        .collect(Collectors.toList())
        );
        Set<String> allFieldNames = ALL_FIELD_NAMES_CACHE.computeIfAbsent(clazz, k -> {
            Set<String> names = new HashSet<>();
            for (Field f : FieldUtils.getAllFieldsList(k)) {
                names.add(f.getName());
            }
            return Collections.unmodifiableSet(names);
        });
        fieldList.forEach(field -> {
            DataDictionary dataDictionary = field.getAnnotation(DataDictionary.class);
            String meaningFieldName = field.getName() + dataDictionary.suffix();
            if (!allFieldNames.contains(meaningFieldName)) {
                return;
            }
            Object value = BeanUtil.getFieldValue(t, field.getName());
            if (Objects.isNull(value)) {
                return;
            }
            Object dictMeaning = getDictMeaning(value, dataDictionary);
            BeanUtil.setFieldValue(t, meaningFieldName, dictMeaning);
        });
    }

    public static Object getDictMeaning(Object value, DataDictionary dataDictionary) {
        String dictCode = dataDictionary.dictCode();
        if (StringUtil.isNotEmpty(dataDictionary.value())) {
            dictCode = dataDictionary.value();
        }
        String split = dataDictionary.split();
        if (value instanceof Collection<?>) {
            Collection<?> collection = (Collection<?>) value;
            List<String> list = collection.stream().map(StringUtil::valueOf).collect(Collectors.toList());
            String finalDictCode = dictCode;
            List<String> meanings = list.stream().map(code -> getMeaning(finalDictCode, code)).collect(Collectors.toList());
            if (StringUtil.isEmpty(split)) {
                return meanings;
            }
            return meanings.stream().map(s -> StringUtil.valueOf(s, "")).collect(Collectors.joining(split));
        }
        return DictUtil.getMeaning(dictCode, String.valueOf(value), split);
    }

}

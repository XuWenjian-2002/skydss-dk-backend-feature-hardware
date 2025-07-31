package com.skydss.common.adapter.parser;

import com.skydss.common.adapter.config.AppConfig;
import com.skydss.common.adapter.mapping.TdengineMapping;
import com.skydss.common.adapter.processor.XmlMappingParser;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CachedXmlMappingParser {
    // 使用线程安全的ConcurrentHashMap作为缓存容器
    private static final Map<String, TdengineMapping> TEMPLATE_CACHE = new ConcurrentHashMap<>();

    /**
     * 带缓存的模板解析（优先从缓存获取）
     * @param templateName 模板名称（不带.xml后缀）
     * @return 解析后的TdengineMapping对象
     */
    public static TdengineMapping parse(String templateName) throws Exception {
        // 1. 先从缓存获取
        TdengineMapping mapping = TEMPLATE_CACHE.get(templateName);
        if (mapping != null) {
            return mapping;
        }

        // 2. 缓存未命中时，解析XML并更新缓存
        String templatePath = AppConfig.getTemplatePath() + templateName + ".xml";
        TdengineMapping newMapping = XmlMappingParser.parse(templatePath);
        TEMPLATE_CACHE.put(templateName, newMapping);
        return newMapping;
    }

    /**
     * 清除指定模板的缓存（用于模板更新后刷新）
     * @param templateName 模板名称
     */
    public static void clearCache(String templateName) {
        TEMPLATE_CACHE.remove(templateName);
    }

    /**
     * 清除所有缓存（用于系统重启或配置 reload）
     */
    public static void clearAllCache() {
        TEMPLATE_CACHE.clear();
    }
}
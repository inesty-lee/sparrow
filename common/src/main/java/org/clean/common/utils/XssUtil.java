package org.clean.common.utils;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * XSS 清洗工具
 * 富文本字段入库前用白名单过滤危险标签/属性（script、事件属性等），
 * 普通文本字段用 none 白名单只保留纯文本。
 */
public class XssUtil {

    /**
     * 清洗富文本（保留 TinyMCE 等编辑器产生的安全标签）
     * preserveRelativeLinks：富文本中的图片常为相对路径（/upload/...），需保留
     */
    public static String cleanRichText(String html) {
        if (html == null || html.isEmpty()) {
            return html;
        }
        return Jsoup.clean(html, Safelist.relaxed()
                .addAttributes(":all", "style", "class")
                .addProtocols("img", "src", "data", "https", "http")
                .preserveRelativeLinks(true));
    }

    /**
     * 清洗普通文本：移除全部标签，仅保留纯文本内容
     */
    public static String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return Jsoup.clean(text, Safelist.none());
    }
}

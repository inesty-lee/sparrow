package org.clean.common.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * XSS 清洗工具单元测试
 */
class XssUtilTest {

    @Test
    @DisplayName("富文本清洗保留安全标签")
    void cleanRichTextKeepsSafeTags() {
        String in = "<p><b>标题</b></p>";
        String out = XssUtil.cleanRichText(in);
        assertTrue(out.contains("<p>"));
        assertTrue(out.contains("<b>"));
    }

    @Test
    @DisplayName("富文本清洗移除 script 标签")
    void cleanRichTextRemovesScript() {
        String out = XssUtil.cleanRichText("<p>ok</p><script>alert(1)</script>");
        assertFalse(out.contains("<script"));
        assertFalse(out.contains("alert"));
        assertTrue(out.contains("<p>ok</p>"));
    }

    @Test
    @DisplayName("富文本清洗移除事件属性")
    void cleanRichTextRemovesEventAttributes() {
        String out = XssUtil.cleanRichText("<img src=\"a.png\" onerror=\"alert(1)\">");
        assertFalse(out.contains("onerror"));
        assertTrue(out.contains("src"));
    }

    @Test
    @DisplayName("富文本清洗移除 javascript 协议")
    void cleanRichTextRemovesJavascriptProtocol() {
        String out = XssUtil.cleanRichText("<a href=\"javascript:alert(1)\">x</a>");
        assertFalse(out.contains("javascript:"));
    }

    @Test
    @DisplayName("纯文本清洗移除全部标签")
    void cleanTextStripsAllTags() {
        assertEquals("hi", XssUtil.cleanText("<b>hi</b>"));
        String out = XssUtil.cleanText("<div onclick=\"x\">内容</div>");
        assertFalse(out.contains("<"));
        assertFalse(out.contains("onclick"));
        assertTrue(out.contains("内容"));
    }

    @Test
    @DisplayName("null 与空串原样返回")
    void nullAndEmptyPassThrough() {
        assertEquals(null, XssUtil.cleanRichText(null));
        assertEquals("", XssUtil.cleanText(""));
    }
}

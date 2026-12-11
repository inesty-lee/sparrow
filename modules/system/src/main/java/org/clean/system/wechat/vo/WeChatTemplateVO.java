package org.clean.system.wechat.vo;

import lombok.Data;

import java.util.List;

@Data
public class WeChatTemplateVO {

    private String templateId;
    private String title;
    private String content;
    private String example;
    private String primaryIndustry;
    private String deputyIndustry;
    /** 模板中 {{key.DATA}} 占位符，按出现顺序 */
    private List<Field> fields;

    @Data
    public static class Field {
        private String key;
        private String example;
    }
}

package org.clean.system.dict.query;

import lombok.Data;

@Data
public class DictPageQuery {
    private String dictName;
    private String dictCode;
    private String dictLabel;
    private Integer status;
}

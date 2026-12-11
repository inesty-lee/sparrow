package org.clean.system.dict.query;

import lombok.Data;

@Data
public class DictItemPageQuery {
    private Long dictId;
    private String dictLabel;
    private String dictValue;
    private Integer status;
}

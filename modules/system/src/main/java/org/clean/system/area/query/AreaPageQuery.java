package org.clean.system.area.query;

import lombok.Data;

@Data
public class AreaPageQuery {
    private String areaName;
    private String areaCode;
    private Integer status;
    private Integer level;
    private Long parentId;
    private String dataVersion;
    private Integer isCurrent;
}

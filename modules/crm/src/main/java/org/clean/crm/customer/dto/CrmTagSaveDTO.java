package org.clean.crm.customer.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CrmTagSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String tagName;

    private String color;

    private Integer sort;
}

package org.clean.wms.cart.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WmsCartUpdateDTO implements Serializable {

    private Long id;

    private Integer quantity;

    private Boolean selected;
}

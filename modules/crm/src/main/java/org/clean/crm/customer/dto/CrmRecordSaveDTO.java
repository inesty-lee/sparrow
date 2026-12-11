package org.clean.crm.customer.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CrmRecordSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long customerId;

    private Long contactId;

    private Integer recordType;

    private String recordContent;

    private String nextPlan;

    private LocalDateTime nextTime;
}

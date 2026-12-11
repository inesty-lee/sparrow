package org.clean.mes.process.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.clean.common.core.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "mes_process")
public class MesProcess extends BaseEntity<MesProcess> {

    @Id(keyType = KeyType.Auto)
    private Long id;

    private String processCode;

    private String processName;

    private String processType;

    private Integer workStation;

    private Integer duration;

    private Integer sort;

    private Integer status;
}

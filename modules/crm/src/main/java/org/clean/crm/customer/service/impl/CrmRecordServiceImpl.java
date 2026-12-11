package org.clean.crm.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.crm.customer.dto.CrmRecordSaveDTO;
import org.clean.crm.customer.entity.CrmRecord;
import org.clean.crm.customer.mapper.CrmRecordMapper;
import org.clean.crm.customer.service.CrmRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.crm.customer.entity.table.CrmRecordTableDef.CRM_RECORD;

@Service
@RequiredArgsConstructor
public class CrmRecordServiceImpl implements CrmRecordService {

    private final CrmRecordMapper recordMapper;

    @Override
    public List<?> listByCustomerId(Long customerId) {
        return recordMapper.selectListByQuery(
                QueryWrapper.create()
                        .from(CRM_RECORD)
                        .where(CRM_RECORD.CUSTOMER_ID.eq(customerId))
                        .orderBy(CRM_RECORD.CREATE_TIME.desc())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRecord(CrmRecordSaveDTO dto) {
        CrmRecord record = CrmRecord.create();
        BeanUtil.copyProperties(dto, record);

        if (record.getCreateTime() == null) {
            record.setCreateTime(LocalDateTime.now());
        }

        try {
            SessionUser user = AuthContextHolder.getUser();
            if (user != null) {
                record.setUserId(user.getUserId());
                record.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
            }
        } catch (Exception ignored) {
        }

        recordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Serializable id) {
        recordMapper.deleteById(id);
    }
}

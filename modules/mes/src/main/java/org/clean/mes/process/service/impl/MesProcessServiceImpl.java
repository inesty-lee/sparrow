package org.clean.mes.process.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.mes.process.dto.MesProcessSaveDTO;
import org.clean.mes.process.entity.MesProcess;
import org.clean.mes.process.mapper.MesProcessMapper;
import org.clean.mes.process.query.MesProcessQuery;
import org.clean.mes.process.service.MesProcessService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import static org.clean.mes.process.entity.table.MesProcessTableDef.MES_PROCESS;

@Service
@RequiredArgsConstructor
public class MesProcessServiceImpl implements MesProcessService {

    private final MesProcessMapper processMapper;

    @Override
    public Page<MesProcess> page(Page<MesProcess> page, MesProcessQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_PROCESS)
                .where(MES_PROCESS.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getProcessName())) {
            qw.and(MES_PROCESS.PROCESS_NAME.like(query.getProcessName()));
        }
        if (StrUtil.isNotBlank(query.getProcessType())) {
            qw.and(MES_PROCESS.PROCESS_TYPE.eq(query.getProcessType()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_PROCESS.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_PROCESS.SORT.asc(), MES_PROCESS.CREATE_TIME.desc());
        return processMapper.paginate(page, qw);
    }

    @Override
    public List<MesProcess> list(MesProcessQuery query) {
        QueryWrapper qw = QueryWrapper.create()
                .from(MES_PROCESS)
                .where(MES_PROCESS.ID.isNotNull());

        if (StrUtil.isNotBlank(query.getProcessName())) {
            qw.and(MES_PROCESS.PROCESS_NAME.like(query.getProcessName()));
        }
        if (StrUtil.isNotBlank(query.getProcessType())) {
            qw.and(MES_PROCESS.PROCESS_TYPE.eq(query.getProcessType()));
        }
        if (query.getStatus() != null) {
            qw.and(MES_PROCESS.STATUS.eq(query.getStatus()));
        }

        qw.orderBy(MES_PROCESS.SORT.asc(), MES_PROCESS.CREATE_TIME.desc());
        return processMapper.selectListByQuery(qw);
    }

    @Override
    public MesProcess getById(Serializable id) {
        return processMapper.selectOneById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(MesProcessSaveDTO dto) {
        MesProcess process = new MesProcess();
        BeanUtil.copyProperties(dto, process);

        if (process.getSort() == null) {
            process.setSort(0);
        }
        if (process.getStatus() == null) {
            process.setStatus(1);
        }
        if (process.getCreateTime() == null) {
            process.setCreateTime(LocalDateTime.now());
        }

        processMapper.insert(process);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MesProcessSaveDTO dto) {
        MesProcess process = processMapper.selectOneById(dto.getId());
        if (process == null) {
            throw new RuntimeException("工序不存在");
        }

        BeanUtil.copyProperties(dto, process);
        process.setUpdateTime(LocalDateTime.now());
        processMapper.update(process);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Serializable id) {
        processMapper.deleteById(id);
    }
}

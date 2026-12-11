package org.clean.system.export.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.system.export.entity.SysExportLog;
import org.clean.system.export.mapper.SysExportLogMapper;
import org.clean.system.export.service.SysExportLogService;
import org.clean.system.export.vo.ExportLogVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysExportLogServiceImpl implements SysExportLogService {

    private final SysExportLogMapper exportLogMapper;

    @Override
    public Page<ExportLogVO> page(int pageNumber, int pageSize, String exportType, Long exporterId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .orderBy(SysExportLog::getCreateTime, false);

        if (StringUtils.hasText(exportType)) {
            wrapper.and(SysExportLog::getExportType).eq(exportType);
        }
        if (exporterId != null) {
            wrapper.and(SysExportLog::getExporterId).eq(exporterId);
        }

        Page<SysExportLog> result = exportLogMapper.paginate(new Page<>(pageNumber, pageSize), wrapper);

        Page<ExportLogVO> voPage = new Page<>();
        voPage.setPageNumber(result.getPageNumber());
        voPage.setPageSize(result.getPageSize());
        voPage.setTotalRow(result.getTotalRow());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public ExportLogVO getById(Long id) {
        SysExportLog log = exportLogMapper.selectOneById(id);
        return log != null ? toVO(log) : null;
    }

    @Override
    public void delete(Long id) {
        exportLogMapper.deleteById(id);
    }

    private ExportLogVO toVO(SysExportLog entity) {
        ExportLogVO vo = new ExportLogVO();
        vo.setId(entity.getId());
        vo.setExportType(entity.getExportType());
        vo.setExportName(entity.getExportName());
        vo.setFileName(entity.getFileName());
        vo.setFileSize(entity.getFileSize());
        vo.setFileSizeStr(formatFileSize(entity.getFileSize()));
        vo.setRowCount(entity.getRowCount());
        vo.setStatus(entity.getStatus());
        vo.setStatusDesc(getStatusDesc(entity.getStatus()));
        vo.setErrorMsg(entity.getErrorMsg());
        vo.setCostTime(entity.getCostTime());
        vo.setExporterId(entity.getExporterId());
        vo.setExporterName(entity.getExporterName());
        vo.setAttachmentId(entity.getAttachmentId());
        vo.setCreateTime(entity.getCreateTime());
        vo.setFinishTime(entity.getFinishTime());
        return vo;
    }

    private String formatFileSize(Long size) {
        if (size == null || size <= 0) {
            return "0 B";
        }
        String[] units = {"B", "KB", "MB", "GB"};
        int unitIndex = 0;
        double sizeD = size;
        while (sizeD >= 1024 && unitIndex < units.length - 1) {
            sizeD /= 1024;
            unitIndex++;
        }
        return String.format("%.2f %s", sizeD, units[unitIndex]);
    }

    private String getStatusDesc(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "进行中";
            case 1 -> "成功";
            case 2 -> "失败";
            default -> "未知";
        };
    }
}

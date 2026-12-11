package org.clean.system.area.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.utils.BeanExUtils;
import org.clean.common.utils.ExceptionUtil;
import org.clean.system.area.dto.AreaModifyDTO;
import org.clean.system.area.dto.AreaSaveDTO;
import org.clean.system.area.entity.SysArea;
import org.clean.system.area.entity.SysAreaVersion;
import org.clean.system.area.mapper.SysAreaMapper;
import org.clean.system.area.mapper.SysAreaVersionMapper;
import org.clean.system.area.query.AreaPageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysAreaServiceImpl implements SysAreaService {

    private final SysAreaMapper sysAreaMapper;
    private final SysAreaVersionMapper sysAreaVersionMapper;

    @Override
    public Page<SysArea> pageArea(Page<SysArea> areaPage, AreaPageQuery areaPageQuery) {
        return sysAreaMapper.paginate(areaPage, buildQuery(areaPageQuery));
    }

    @Override
    public List<SysArea> listArea(AreaPageQuery areaPageQuery) {
        List<SysArea> list = sysAreaMapper.selectListByQuery(buildQuery(areaPageQuery));
        fillHasChildren(list);
        return list;
    }

    /**
     * 批量标记是否有子节点，供前端树表懒加载判断展开箭头。
     */
    private void fillHasChildren(List<SysArea> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(SysArea::getId).toList();
        List<SysArea> children = sysAreaMapper.selectListByQuery(QueryWrapper.create()
                .select(SysArea::getParentId)
                .where(SysArea::getParentId).in(ids)
                .and(SysArea::getIsCurrent).eq(1)
                .groupBy(SysArea::getParentId));
        Set<Long> parentIds = children.stream()
                .map(SysArea::getParentId)
                .collect(Collectors.toSet());
        list.forEach(area -> area.setHasChildren(parentIds.contains(area.getId())));
    }

    @Override
    public List<SysAreaVersion> listVersions() {
        return sysAreaVersionMapper.selectListByQuery(QueryWrapper.create()
                .orderBy(SysAreaVersion::getId, false));
    }

    /**
     * 默认只查询当前版本；需要看历史版本时显式传 isCurrent=0 和 dataVersion。
     */
    private QueryWrapper buildQuery(AreaPageQuery query) {
        QueryWrapper wrapper = QueryWrapper.create()
                .where(SysArea::getAreaName).like(query.getAreaName())
                .and(SysArea::getAreaCode).like(query.getAreaCode())
                .and(SysArea::getStatus).eq(query.getStatus())
                .and(SysArea::getLevel).eq(query.getLevel())
                .and(SysArea::getParentId).eq(query.getParentId())
                .and(SysArea::getIsCurrent).eq(query.getIsCurrent() == null ? 1 : query.getIsCurrent());
        if (StringUtils.hasText(query.getDataVersion())) {
            wrapper.and(SysArea::getDataVersion).eq(query.getDataVersion());
        }
        return wrapper.orderBy(SysArea::getSort, true);
    }

    @Override
    public Page<SysArea> treePage(Page<SysArea> page) {
        // 1. 对根节点分页查询（只取当前版本）
        QueryWrapper rootQuery = QueryWrapper.create()
                .where(SysArea::getParentId).eq(0L)
                .and(SysArea::getIsCurrent).eq(1)
                .orderBy(SysArea::getSort, true);
        Page<SysArea> rootPage = sysAreaMapper.paginate(page, rootQuery);

        // 2. 获取所有子节点（非根节点、当前版本）
        QueryWrapper childQuery = QueryWrapper.create()
                .where(SysArea::getParentId).ne(0L)
                .and(SysArea::getParentId).isNotNull()
                .and(SysArea::getIsCurrent).eq(1)
                .orderBy(SysArea::getSort, true);
        List<SysArea> allChildren = sysAreaMapper.selectListByQuery(childQuery);

        // 3. 构建子节点映射
        Map<Long, List<SysArea>> childMap = allChildren.stream()
                .collect(Collectors.groupingBy(SysArea::getParentId));

        // 4. 递归设置子节点
        rootPage.getRecords().forEach(root -> setChildren(root, childMap));

        return rootPage;
    }

    @Override
    public List<SysArea> tree() {
        // 1. 查询当前版本的全部区域
        QueryWrapper query = QueryWrapper.create()
                .where(SysArea::getIsCurrent).eq(1)
                .orderBy(SysArea::getSort, true);
        List<SysArea> allAreas = sysAreaMapper.selectListByQuery(query);

        // 2. 构建子节点映射
        Map<Long, List<SysArea>> childMap = allAreas.stream()
                .filter(a -> a.getParentId() != null && a.getParentId() != 0L)
                .collect(Collectors.groupingBy(SysArea::getParentId));

        // 3. 获取根节点并递归设置子节点
        List<SysArea> rootList = allAreas.stream()
                .filter(a -> a.getParentId() == null || a.getParentId() == 0L)
                .collect(Collectors.toList());
        rootList.forEach(root -> setChildren(root, childMap));

        return rootList;
    }

    private void setChildren(SysArea parent, Map<Long, List<SysArea>> childMap) {
        List<SysArea> children = childMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            children.forEach(child -> setChildren(child, childMap));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveArea(AreaSaveDTO areaSaveDTO) {
        validateParent(null, areaSaveDTO.getParentId(), areaSaveDTO.getLevel());
        SysArea area = BeanExUtils.convert(areaSaveDTO, SysArea.create());
        area.save();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateArea(AreaModifyDTO areaModifyDTO) {
        SysArea exist = sysAreaMapper.selectOneById(areaModifyDTO.getId());
        if (exist == null) {
            throw ExceptionUtil.bizException("区域不存在", areaModifyDTO.getId());
        }
        Integer level = areaModifyDTO.getLevel() != null ? areaModifyDTO.getLevel() : exist.getLevel();
        Long parentId = areaModifyDTO.getParentId() != null ? areaModifyDTO.getParentId() : exist.getParentId();
        validateParent(areaModifyDTO.getId(), parentId, level);

        SysArea area = BeanExUtils.convert(areaModifyDTO, SysArea.class);
        sysAreaMapper.update(area);
    }

    /**
     * 校验上级区域：层级必须相邻，且不能选择自己或自己的后代，避免形成环。
     */
    private void validateParent(Long areaId, Long parentId, Integer level) {
        int targetLevel = level == null ? 0 : level;
        long pid = parentId == null ? 0L : parentId;

        if (targetLevel == 0) {
            if (pid != 0L) {
                throw ExceptionUtil.bizException("国家级别不能设置上级区域");
            }
            return;
        }
        if (pid == 0L) {
            throw ExceptionUtil.bizException("请选择上级区域");
        }
        if (areaId != null && areaId.equals(pid)) {
            throw ExceptionUtil.bizException("不能将自己设置为上级区域");
        }

        SysArea parent = sysAreaMapper.selectOneById(pid);
        if (parent == null) {
            throw ExceptionUtil.bizException("上级区域不存在", pid);
        }
        if (parent.getLevel() == null || parent.getLevel() != targetLevel - 1) {
            throw ExceptionUtil.bizException("上级区域级别不匹配，请选择上一级区域");
        }

        // 从新上级向上回溯，若遇到当前区域，说明选到了自己的后代
        Set<Long> visited = new HashSet<>();
        visited.add(parent.getId());
        Long cursor = parent.getParentId();
        while (cursor != null && cursor != 0L) {
            if (areaId != null && areaId.equals(cursor)) {
                throw ExceptionUtil.bizException("不能将下级区域设置为上级区域");
            }
            if (!visited.add(cursor)) {
                break;
            }
            SysArea ancestor = sysAreaMapper.selectOneById(cursor);
            if (ancestor == null) {
                break;
            }
            cursor = ancestor.getParentId();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArea(Serializable serializableId) {
        SysArea area = sysAreaMapper.selectOneById(serializableId);
        if (area == null) {
            throw ExceptionUtil.bizException("区域不存在", serializableId);
        }
        // 检查是否有子区域
        QueryWrapper query = QueryWrapper.create().where(SysArea::getParentId).eq(serializableId);
        long childCount = sysAreaMapper.selectCountByQuery(query);
        if (childCount > 0) {
            throw ExceptionUtil.bizException("存在子区域，无法删除");
        }
        sysAreaMapper.delete(area);
    }

}

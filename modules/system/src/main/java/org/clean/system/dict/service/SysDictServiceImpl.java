package org.clean.system.dict.service;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.exception.BusinessException;
import org.clean.common.utils.BeanExUtils;
import org.clean.common.utils.ExceptionUtil;
import org.clean.system.dict.dto.DictModifyDTO;
import org.clean.system.dict.dto.DictSaveDTO;
import org.clean.system.dict.entity.SysDict;
import org.clean.system.dict.enums.DictStatusEnum;
import org.clean.system.dict.mapper.SysDictMapper;
import org.clean.system.dict.query.DictPageQuery;
import org.clean.system.dict.util.DictCacheHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {

    private final SysDictMapper sysDictMapper;

    @Override
    public Page<SysDict> pageDict(Page<SysDict> dictPage, DictPageQuery dictPageQuery) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysDict::getCategoryName).like(dictPageQuery.getDictName())
                .and(SysDict::getCategoryCode).like(dictPageQuery.getDictCode())
                .and(SysDict::getStatus).eq(dictPageQuery.getStatus())
                .orderBy(SysDict::getCategoryCode, true)
                .orderBy(SysDict::getSort, true)
                ;
        return sysDictMapper.paginate(dictPage, query);
    }

    @Override
    public List<SysDict> listDict(DictPageQuery dictPageQuery) {
        // 仅按分类编码精确查询时走 Redis 缓存（前端下拉选择器场景）；
        // 禁用字典项不下发，否则下拉框仍会出现已停用的选项
        boolean onlyByCode = StrUtil.isNotBlank(dictPageQuery.getDictCode())
                && StrUtil.isBlank(dictPageQuery.getDictName())
                && dictPageQuery.getStatus() == null;
        if (onlyByCode) {
            return DictCacheHelper.getCachedDictList(dictPageQuery.getDictCode().trim()).stream()
                    .filter(dict -> !DictStatusEnum.DISABLE.equals(dict.getStatus()))
                    .collect(Collectors.toList());
        }

        QueryWrapper query = QueryWrapper.create()
                .where(SysDict::getCategoryName).like(dictPageQuery.getDictName())
                .and(SysDict::getCategoryCode).like(dictPageQuery.getDictCode())
                .and(SysDict::getStatus).eq(dictPageQuery.getStatus())
                .orderBy(SysDict::getSort, true);
        return sysDictMapper.selectListByQuery(query);
    }

    @Override
    public Page<SysDict> tree(Page<SysDict> page, DictPageQuery dictPageQuery) {
        if (!hasFilter(dictPageQuery)) {
            return treeAll(page);
        }

        // 1. 查询命中的节点（分类或字典项）
        List<SysDict> matched = sysDictMapper.selectListByQuery(buildQuery(dictPageQuery));

        // 2. 补齐命中节点的祖先链，保证树形结构可导航
        Map<Long, SysDict> allMap = sysDictMapper.selectAll().stream()
                .collect(Collectors.toMap(SysDict::getId, node -> node));
        Set<Long> keepIds = matched.stream().map(SysDict::getId).collect(Collectors.toSet());
        matched.forEach(node -> collectAncestors(node.getParentId(), allMap, keepIds));

        List<SysDict> kept = allMap.values().stream()
                .filter(node -> keepIds.contains(node.getId()))
                .collect(Collectors.toList());

        // 3. 顶层节点分页；父节点不在保留集合中的节点按顶层处理，避免孤儿数据丢失
        Comparator<SysDict> rootOrder = Comparator
                .comparing(SysDict::getCategoryCode, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(SysDict::getSort, Comparator.nullsLast(Comparator.naturalOrder()));
        List<SysDict> roots = kept.stream()
                .filter(node -> node.getParentId() == null || node.getParentId() == 0L
                        || !keepIds.contains(node.getParentId()))
                .sorted(rootOrder)
                .collect(Collectors.toList());

        Map<Long, List<SysDict>> childMap = kept.stream()
                .filter(node -> node.getParentId() != null && node.getParentId() != 0L
                        && keepIds.contains(node.getParentId()))
                .sorted(Comparator.comparing(SysDict::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.groupingBy(SysDict::getParentId));

        long pageNumber = page.getPageNumber();
        long pageSize = page.getPageSize();
        int from = (int) Math.min((pageNumber - 1) * pageSize, roots.size());
        int to = (int) Math.min(from + pageSize, roots.size());
        List<SysDict> records = roots.subList(from, to);
        records.forEach(root -> setChildren(root, childMap));

        return new Page<>(records, pageNumber, pageSize, roots.size());
    }

    private Page<SysDict> treeAll(Page<SysDict> page) {
        // 1. 对根节点分页查询（parentId = 0 或 null）
        QueryWrapper rootQuery = QueryWrapper.create()
                .where(SysDict::getParentId).eq(0L)
                .or(SysDict::getParentId).isNull()
                .orderBy(SysDict::getCategoryCode, true)
                .orderBy(SysDict::getSort, true);
        Page<SysDict> rootPage = sysDictMapper.paginate(page, rootQuery);

        // 2. 获取所有子节点（非根节点）
        QueryWrapper childQuery = QueryWrapper.create()
                .where(SysDict::getParentId).ne(0L)
                .and(SysDict::getParentId).isNotNull()
                .orderBy(SysDict::getSort, true);
        List<SysDict> allChildren = sysDictMapper.selectListByQuery(childQuery);

        // 3. 构建子节点映射
        Map<Long, List<SysDict>> childMap = allChildren.stream()
                .collect(Collectors.groupingBy(SysDict::getParentId));

        // 4. 递归设置子节点
        rootPage.getRecords().forEach(root -> setChildren(root, childMap));

        return rootPage;
    }

    private boolean hasFilter(DictPageQuery query) {
        return query != null && (StrUtil.isNotBlank(query.getDictName())
                || StrUtil.isNotBlank(query.getDictCode())
                || StrUtil.isNotBlank(query.getDictLabel())
                || query.getStatus() != null);
    }

    private QueryWrapper buildQuery(DictPageQuery query) {
        return QueryWrapper.create()
                .where(SysDict::getCategoryName).like(blankToNull(query.getDictName()))
                .and(SysDict::getCategoryCode).like(blankToNull(query.getDictCode()))
                .and(SysDict::getDictLabel).like(blankToNull(query.getDictLabel()))
                .and(SysDict::getStatus).eq(query.getStatus());
    }

    private String blankToNull(String value) {
        return StrUtil.isBlank(value) ? null : value;
    }

    private void collectAncestors(Long parentId, Map<Long, SysDict> allMap, Set<Long> keepIds) {
        while (parentId != null && parentId != 0L) {
            SysDict parent = allMap.get(parentId);
            // add 返回 false 说明祖先已处理过，同时避免脏数据成环时死循环
            if (parent == null || !keepIds.add(parentId)) {
                return;
            }
            parentId = parent.getParentId();
        }
    }

    private void setChildren(SysDict parent, Map<Long, List<SysDict>> childMap) {
        List<SysDict> children = childMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            children.forEach(child -> setChildren(child, childMap));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDict(DictSaveDTO dto) {
        SysDict dict = BeanExUtils.convert(dto, SysDict.class);
        dict.save();
        // 字典数据变更后清空 Redis 缓存，保证下拉等消费方下次取到最新数据
        DictCacheHelper.evictAllDictCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDict(DictModifyDTO dto) {
        Long id = dto.getId();
        SysDict existDict = sysDictMapper.selectOneById(id);
        if (existDict == null) {
            throw new BusinessException("字典不存在");
        }
        BeanExUtils.convert(dto, existDict);
        existDict.updateById();
        DictCacheHelper.evictAllDictCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDict(Serializable serializableId) {
        SysDict dict = sysDictMapper.selectOneById(serializableId);
        if (dict == null) {
            throw ExceptionUtil.bizException("字典不存在", serializableId);
        }
        // 检查是否有子字典
        QueryWrapper query = QueryWrapper.create().where(SysDict::getParentId).eq(serializableId);
        long childCount = sysDictMapper.selectCountByQuery(query);
        if (childCount > 0) {
            throw ExceptionUtil.bizException("存在子字典，无法删除");
        }
        sysDictMapper.delete(dict);
        DictCacheHelper.evictAllDictCache();
    }

}

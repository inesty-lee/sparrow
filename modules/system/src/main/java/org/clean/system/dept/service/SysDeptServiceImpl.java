package org.clean.system.dept.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.utils.BeanExUtils;
import org.clean.common.utils.ExceptionUtil;
import org.clean.system.dept.dto.DeptModifyDTO;
import org.clean.system.dept.dto.DeptSaveDTO;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.mapper.SysDeptMapper;
import org.clean.system.dept.query.DeptPageQuery;
import org.clean.system.user.entity.SysUser;
import org.clean.system.user.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysDeptServiceImpl implements SysDeptService {

    private final SysDeptMapper sysDeptMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public Page<SysDept> pageDept(Page<SysDept> deptPage, DeptPageQuery deptPageQuery) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysDept::getDeptName).like(deptPageQuery.getDeptName())
                .and(SysDept::getDeptCode).like(deptPageQuery.getDeptCode())
                .and(SysDept::getStatus).eq(deptPageQuery.getStatus())
                .orderBy(SysDept::getSort, true);
        return sysDeptMapper.paginate(deptPage, query);
    }

    @Override
    public List<SysDept> listDept(DeptPageQuery deptPageQuery) {
        QueryWrapper query = QueryWrapper.create()
                .where(SysDept::getDeptName).like(deptPageQuery.getDeptName())
                .and(SysDept::getDeptCode).like(deptPageQuery.getDeptCode())
                .and(SysDept::getStatus).eq(deptPageQuery.getStatus())
                .orderBy(SysDept::getSort, true);
        return sysDeptMapper.selectListByQuery(query);
    }

    @Override
    public Page<SysDept> treePage(Page<SysDept> page) {
        // 1. 对根节点分页查询（parentId = 0 或 null）
        QueryWrapper rootQuery = QueryWrapper.create()
                .where(SysDept::getParentId).eq(0L)
                .or(SysDept::getParentId).isNull()
                .orderBy(SysDept::getSort, true);
        Page<SysDept> rootPage = sysDeptMapper.paginate(page, rootQuery);
        
        // 2. 获取所有子节点（非根节点）
        QueryWrapper childQuery = QueryWrapper.create()
                .where(SysDept::getParentId).ne(0L)
                .and(SysDept::getParentId).isNotNull()
                .orderBy(SysDept::getSort, true);
        List<SysDept> allChildren = sysDeptMapper.selectListByQuery(childQuery);
        
        // 3. 构建子节点映射
        Map<Long, List<SysDept>> childMap = allChildren.stream()
                .collect(Collectors.groupingBy(SysDept::getParentId));
        
        // 4. 递归设置子节点
        rootPage.getRecords().forEach(root -> setChildren(root, childMap));
        
        return rootPage;
    }

    @Override
    public List<SysDept> tree() {
        // 1. 查询所有部门
        QueryWrapper query = QueryWrapper.create().orderBy(SysDept::getSort, true);
        List<SysDept> allDepts = sysDeptMapper.selectListByQuery(query);

        // 2. 填充分管领导姓名
        fillChargeUserName(allDepts);

        // 3. 构建子节点映射
        Map<Long, List<SysDept>> childMap = allDepts.stream()
                .filter(d -> d.getParentId() != null && d.getParentId() != 0L)
                .collect(Collectors.groupingBy(SysDept::getParentId));

        // 4. 获取根节点并递归设置子节点
        List<SysDept> rootList = allDepts.stream()
                .filter(d -> d.getParentId() == null || d.getParentId() == 0L)
                .collect(Collectors.toList());
        rootList.forEach(root -> setChildren(root, childMap));

        return rootList;
    }

    private void fillChargeUserName(List<SysDept> depts) {
        Set<Long> chargeUserIds = depts.stream()
                .map(SysDept::getChargeUserId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        
        if (chargeUserIds.isEmpty()) {
            return;
        }
        
        List<SysUser> users = sysUserMapper.selectListByIds(chargeUserIds);
        Map<Long, String> userNameMap = users.stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
        
        depts.forEach(dept -> {
            if (dept.getChargeUserId() != null) {
                dept.setChargeUserName(userNameMap.get(dept.getChargeUserId()));
            }
        });
    }
    
    private void setChildren(SysDept parent, Map<Long, List<SysDept>> childMap) {
        List<SysDept> children = childMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(children);
            children.forEach(child -> setChildren(child, childMap));
        }
    }

    private List<SysDept> buildTree(List<SysDept> depts) {
        Map<Long, List<SysDept>> parentMap = depts.stream()
                .collect(Collectors.groupingBy(d -> d.getParentId() == null ? 0L : d.getParentId()));
        
        // 为每个节点设置子节点
        depts.forEach(dept -> dept.setChildren(parentMap.get(dept.getId())));
        
        // 返回根节点（parentId 为 0 或 null 的节点）
        return parentMap.getOrDefault(0L, new ArrayList<>());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDept(DeptSaveDTO deptSaveDTO) {
        SysDept dept = BeanExUtils.convert(deptSaveDTO, SysDept.create());
        sysDeptMapper.insert(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(DeptModifyDTO dto) {
        Long id = dto.getId();
        SysDept temp = SysDept.create().setId(id).oneById();
        if (temp == null) {
            throw ExceptionUtil.bizException("部门不存在", id);
        }
        BeanExUtils.convert(dto, temp);
        temp.updateById();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Serializable serializableId) {
        SysDept dept = sysDeptMapper.selectOneById(serializableId);
        if (dept == null) {
            throw ExceptionUtil.bizException("部门不存在", serializableId);
        }
        // 检查是否有子部门
        QueryWrapper query = QueryWrapper.create().where(SysDept::getParentId).eq(serializableId);
        long childCount = sysDeptMapper.selectCountByQuery(query);
        if (childCount > 0) {
            throw ExceptionUtil.bizException("存在子部门，无法删除");
        }
        sysDeptMapper.delete(dept);
    }

}

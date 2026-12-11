package org.clean.system.dept.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.dept.dto.DeptModifyDTO;
import org.clean.system.dept.dto.DeptSaveDTO;
import org.clean.system.dept.entity.SysDept;
import org.clean.system.dept.query.DeptPageQuery;

import java.io.Serializable;
import java.util.List;

public interface SysDeptService {

    Page<SysDept> pageDept(Page<SysDept> deptPage, DeptPageQuery deptPageQuery);

    List<SysDept> listDept(DeptPageQuery deptPageQuery);

    Page<SysDept> treePage(Page<SysDept> page);

    List<SysDept> tree();

    void saveDept(DeptSaveDTO deptSaveDTO);

    void updateDept(DeptModifyDTO deptModifyDTO);

    void deleteDept(Serializable serializableId);
}

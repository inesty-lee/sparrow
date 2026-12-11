package org.clean.system.dict.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.dict.dto.DictModifyDTO;
import org.clean.system.dict.dto.DictSaveDTO;
import org.clean.system.dict.entity.SysDict;
import org.clean.system.dict.query.DictPageQuery;

import java.io.Serializable;
import java.util.List;

public interface SysDictService {

    Page<SysDict> pageDict(Page<SysDict> dictPage, DictPageQuery dictPageQuery);

    List<SysDict> listDict(DictPageQuery dictPageQuery);

    Page<SysDict> tree(Page<SysDict> page, DictPageQuery dictPageQuery);

    void saveDict(DictSaveDTO dictSaveDTO);

    void updateDict(DictModifyDTO dictModifyDTO);

    void deleteDict(Serializable serializableId);
}

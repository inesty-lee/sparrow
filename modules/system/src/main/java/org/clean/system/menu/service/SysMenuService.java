package org.clean.system.menu.service;


import cn.hutool.core.lang.tree.Tree;
import org.clean.system.menu.dto.MenuAddDTO;
import org.clean.system.menu.dto.MenuUpdateDTO;

import java.util.ArrayList;
import java.util.List;


public interface SysMenuService {
	/**
	 * 保存菜单
	 */
	Long saveMenu(MenuAddDTO menuDTO);
	/**
	 * 更新菜单
	 */
	void updateMenu(MenuUpdateDTO menuDTO);
	/**
	 * 通过ID删除菜单
	 */
	void removeMenuByIds(ArrayList<Long> ids);
	/**
	 * 获取当前用户所有菜单（树形）
	 */
	List<Tree<Long>> listMenuTreeByIds(List<Long> ids);
	/**
	 * 获取所有菜单（树形）
	 */
	List<Tree<Long>> listAllMenuTree(Long parentId);
}

package com.pet.service;

import com.pet.common.Result;
import com.pet.entity.Menu;
import com.pet.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单业务逻辑层
 *
 * <p>提供菜单相关的业务操作，包括：</p>
 * <ul>
 *   <li>获取全部菜单并构建树形结构</li>
 *   <li>根据角色ID获取菜单树</li>
 *   <li>菜单的增删改</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;

    /**
     * 获取全部菜单，构建树形结构
     * 将平铺的菜单列表转换为父子嵌套的树形结构
     *
     * @return 树形菜单列表（仅包含顶级菜单，子菜单嵌套在children中）
     */
    public List<Menu> listAll() {
        // 查询全部菜单
        List<Menu> allMenus = menuMapper.selectAll();
        // 构建菜单树
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID获取该角色拥有权限的菜单树
     *
     * @param roleId 角色ID
     * @return 该角色的树形菜单列表
     */
    public List<Menu> listByRoleId(Integer roleId) {
        // 查询该角色关联的菜单列表
        List<Menu> menus = menuMapper.selectByRoleId(roleId);
        // 构建菜单树
        return buildTree(menus);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    public Result add(Menu menu) {
        menuMapper.insert(menu);
        return Result.success();
    }

    /**
     * 修改菜单信息
     *
     * @param menu 菜单信息（id必填）
     * @return 操作结果
     */
    public Result update(Menu menu) {
        menuMapper.updateById(menu);
        return Result.success();
    }

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        menuMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 构建菜单树形结构
     * 从菜单列表中筛选出顶级菜单（parentId为0），并为每个顶级菜单递归填充子菜单
     * 子菜单按sortOrder排序
     *
     * @param allMenus 全部菜单的平铺列表
     * @return 树形结构的菜单列表
     */
    private List<Menu> buildTree(List<Menu> allMenus) {
        // 筛选出顶级菜单（parentId为0）
        List<Menu> rootMenus = allMenus.stream()
                .filter(menu -> menu.getParentId() != null && menu.getParentId() == 0)
                .collect(Collectors.toList());

        // 为每个顶级菜单查找并设置子菜单
        for (Menu root : rootMenus) {
            List<Menu> children = allMenus.stream()
                    .filter(menu -> root.getId().equals(menu.getParentId()))
                    .sorted(Comparator.comparingInt(m -> m.getSortOrder() == null ? 0 : m.getSortOrder()))
                    .collect(Collectors.toList());
            root.setChildren(children);
        }

        // 对顶级菜单按排序号排序
        rootMenus.sort(Comparator.comparingInt(m -> m.getSortOrder() == null ? 0 : m.getSortOrder()));

        return rootMenus;
    }
}

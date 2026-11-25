package com.pet.controller;

import com.pet.common.Result;
import com.pet.entity.Menu;
import com.pet.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单管理控制器
 *
 * <p>提供菜单相关的接口，包括：</p>
 * <ul>
 *   <li>查询全部菜单（树形结构）</li>
 *   <li>根据角色ID查询菜单（树形结构）</li>
 *   <li>菜单的增删改</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuMapper menuMapper;

    /**
     * 查询全部菜单列表（树形结构）
     * 将菜单列表转换为树形结构返回，便于前端渲染侧边栏菜单
     *
     * @return 树形菜单列表
     */
    @GetMapping("/list")
    public Result listAll() {
        List<Menu> allMenus = menuMapper.selectAll();
        List<Map<String, Object>> tree = buildMenuTree(allMenus);
        return Result.success(tree);
    }

    /**
     * 根据角色ID查询菜单列表（树形结构）
     * 查询该角色拥有权限的菜单，并转换为树形结构
     *
     * @param roleId 角色ID
     * @return 该角色的树形菜单列表
     */
    @GetMapping("/role/{roleId}")
    public Result listByRoleId(@PathVariable Integer roleId) {
        List<Menu> menus = menuMapper.selectByRoleId(roleId);
        List<Map<String, Object>> tree = buildMenuTree(menus);
        return Result.success(tree);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody Menu menu) {
        menuMapper.insert(menu);
        return Result.success();
    }

    /**
     * 修改菜单信息
     *
     * @param menu 菜单信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody Menu menu) {
        menuMapper.updateById(menu);
        return Result.success();
    }

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        menuMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 将菜单列表构建为树形结构
     * parentId 为 0 的为顶级菜单，其余菜单挂载到对应父菜单的 children 中
     *
     * @param menus 菜单列表
     * @return 树形结构的菜单列表
     */
    private List<Map<String, Object>> buildMenuTree(List<Menu> menus) {
        List<Map<String, Object>> tree = new ArrayList<>();
        // 将所有菜单先转为 Map，便于添加 children 字段
        List<Map<String, Object>> menuMaps = new ArrayList<>();
        for (Menu menu : menus) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", menu.getId());
            map.put("name", menu.getName());
            map.put("path", menu.getPath());
            map.put("icon", menu.getIcon());
            map.put("parentId", menu.getParentId());
            map.put("sortOrder", menu.getSortOrder());
            map.put("children", new ArrayList<>());
            menuMaps.add(map);
        }
        // 构建父子关系
        Map<Integer, Map<String, Object>> idMap = new HashMap<>();
        for (Map<String, Object> map : menuMaps) {
            idMap.put((Integer) map.get("id"), map);
        }
        for (Map<String, Object> map : menuMaps) {
            Integer parentId = (Integer) map.get("parentId");
            if (parentId == null || parentId == 0) {
                // 顶级菜单
                tree.add(map);
            } else {
                // 子菜单，挂载到父菜单的 children 中
                Map<String, Object> parent = idMap.get(parentId);
                if (parent != null) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
                    children.add(map);
                }
            }
        }
        return tree;
    }
}

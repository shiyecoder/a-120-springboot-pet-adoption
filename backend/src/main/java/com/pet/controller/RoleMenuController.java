package com.pet.controller;

import com.pet.common.Result;
import com.pet.mapper.RoleMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色-菜单权限分配控制器
 *
 * <p>提供角色与菜单的权限分配接口，包括：</p>
 * <ul>
 *   <li>查询角色已分配的菜单ID列表</li>
 *   <li>为角色批量分配菜单权限（先删后增策略）</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/roleMenu")
public class RoleMenuController {

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    /**
     * 查询角色已分配的菜单ID列表
     * 用于权限分配页面回显已勾选的菜单
     *
     * @param roleId 角色ID
     * @return 该角色关联的菜单ID列表
     */
    @GetMapping("/{roleId}")
    public Result getMenuIds(@PathVariable Integer roleId) {
        List<Integer> menuIds = roleMenuMapper.selectMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    /**
     * 为角色批量分配菜单权限
     * 采用先删后增的策略：先删除角色已有的菜单关联，再批量插入新的关联
     *
     * @param roleId  角色ID
     * @param menuIds 需要分配的菜单ID列表
     * @return 操作结果
     */
    @PostMapping("/assign")
    public Result assignMenus(@RequestParam Integer roleId,
                              @RequestBody List<Integer> menuIds) {
        // 先删除该角色的所有菜单关联
        roleMenuMapper.deleteByRoleId(roleId);
        // 如果有新的菜单ID，则批量插入
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMenuMapper.batchInsert(roleId, menuIds);
        }
        return Result.success();
    }
}

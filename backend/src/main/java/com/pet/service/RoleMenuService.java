package com.pet.service;

import com.pet.common.Result;
import com.pet.mapper.RoleMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色-菜单关联业务逻辑层
 *
 * <p>提供角色与菜单权限分配相关的业务操作，包括：</p>
 * <ul>
 *   <li>查询角色已分配的菜单ID列表</li>
 *   <li>为角色重新分配菜单权限（先删后增策略）</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class RoleMenuService {

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    /**
     * 根据角色ID查询该角色关联的所有菜单ID
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<Integer> getMenuIdsByRoleId(Integer roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 为角色分配菜单权限
     * 使用先删后增策略：先删除该角色所有旧的菜单关联，再批量插入新的菜单关联
     *
     * @param roleId  角色ID
     * @param menuIds 要分配的菜单ID列表
     * @return 操作结果
     */
    @Transactional
    public Result assignMenus(Integer roleId, List<Integer> menuIds) {
        // 先删除该角色所有旧的菜单关联
        roleMenuMapper.deleteByRoleId(roleId);
        // 如果新的菜单ID列表不为空，批量插入新的关联关系
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMenuMapper.batchInsert(roleId, menuIds);
        }
        return Result.success();
    }
}

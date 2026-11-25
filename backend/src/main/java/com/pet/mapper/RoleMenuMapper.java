package com.pet.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色-菜单关联数据访问层接口
 *
 * <p>管理角色与菜单的多对多关系，包括：</p>
 * <ul>
 *   <li>查询角色已分配的菜单ID列表</li>
 *   <li>为角色批量分配菜单（先删后增策略）</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface RoleMenuMapper {

    /**
     * 根据角色ID查询该角色关联的所有菜单ID
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Integer> selectMenuIdsByRoleId(@Param("roleId") Integer roleId);

    /**
     * 根据角色ID删除所有关联的菜单记录
     * 通常在重新分配菜单权限前调用
     *
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(@Param("roleId") Integer roleId);

    /**
     * 为角色批量分配菜单
     * 使用 foreach 批量插入角色-菜单关联记录
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     * @return 影响行数
     */
    int batchInsert(@Param("roleId") Integer roleId,
                    @Param("menuIds") List<Integer> menuIds);
}

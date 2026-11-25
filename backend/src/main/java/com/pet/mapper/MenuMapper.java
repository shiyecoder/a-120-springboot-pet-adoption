package com.pet.mapper;

import com.pet.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单数据访问层接口
 *
 * <p>提供菜单信息的增删改查操作，包括：</p>
 * <ul>
 *   <li>查询全部菜单（用于构建菜单树）</li>
 *   <li>根据角色ID查询该角色拥有的菜单权限</li>
 *   <li>菜单的增删改查基础操作</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface MenuMapper {

    /**
     * 查询全部菜单
     * 按排序号升序排列，用于后台菜单管理及菜单树构建
     *
     * @return 全部菜单列表
     */
    List<Menu> selectAll();

    /**
     * 根据角色ID查询该角色关联的菜单列表
     * 通过 role_menu 中间表进行关联查询
     *
     * @param roleId 角色ID
     * @return 该角色拥有权限的菜单列表
     */
    List<Menu> selectByRoleId(@Param("roleId") Integer roleId);

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单信息，不存在返回null
     */
    Menu selectById(@Param("id") Integer id);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息（name、path必填）
     * @return 影响行数，成功返回1
     */
    int insert(Menu menu);

    /**
     * 根据ID修改菜单信息
     *
     * @param menu 菜单信息（id必填）
     * @return 影响行数，成功返回1
     */
    int updateById(Menu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);
}

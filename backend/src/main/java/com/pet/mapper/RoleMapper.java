package com.pet.mapper;

import com.pet.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色数据访问层接口
 *
 * <p>提供角色信息的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询角色列表（支持角色名称模糊搜索）</li>
 *   <li>角色的增删改查基础操作</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface RoleMapper {

    /**
     * 条件查询角色列表
     *
     * @param name 角色名称（模糊查询，可为null）
     * @return 满足条件的角色列表
     */
    List<Role> selectList(@Param("name") String name);

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息，不存在返回null
     */
    Role selectById(@Param("id") Integer id);

    /**
     * 新增角色
     *
     * @param role 角色信息（name必填）
     * @return 影响行数，成功返回1
     */
    int insert(Role role);

    /**
     * 根据ID修改角色信息
     *
     * @param role 角色信息（id必填）
     * @return 影响行数，成功返回1
     */
    int updateById(Role role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);
}

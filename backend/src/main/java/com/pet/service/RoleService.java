package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Role;
import com.pet.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色业务逻辑层
 *
 * <p>提供角色相关的业务操作，包括：</p>
 * <ul>
 *   <li>角色分页查询（支持按名称模糊搜索）</li>
 *   <li>角色的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;

    /**
     * 分页查询角色列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @param name     角色名称（模糊查询，可为null）
     * @return 分页结果，包含角色列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, String name) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<Role> list = roleMapper.selectList(name);
        // 封装分页信息
        PageInfo<Role> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息，不存在返回null
     */
    public Role getById(Integer id) {
        return roleMapper.selectById(id);
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    public Result add(Role role) {
        roleMapper.insert(role);
        return Result.success();
    }

    /**
     * 修改角色信息
     *
     * @param role 角色信息（id必填）
     * @return 操作结果
     */
    public Result update(Role role) {
        roleMapper.updateById(role);
        return Result.success();
    }

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        roleMapper.deleteById(id);
        return Result.success();
    }
}

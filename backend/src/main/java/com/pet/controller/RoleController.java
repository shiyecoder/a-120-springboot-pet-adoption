package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Role;
import com.pet.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 *
 * <p>提供角色相关的接口，包括：</p>
 * <ul>
 *   <li>角色列表查询（分页）</li>
 *   <li>角色信息的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;

    /**
     * 分页查询角色列表
     * 支持按角色名称模糊搜索
     *
     * @param pageNum  当前页码，默认第1页
     * @param pageSize 每页条数，默认10条
     * @param name     角色名称（模糊查询，可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Role> list = roleMapper.selectList(name);
        PageInfo<Role> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色详情信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody Role role) {
        roleMapper.insert(role);
        return Result.success();
    }

    /**
     * 修改角色信息
     *
     * @param role 角色信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody Role role) {
        roleMapper.updateById(role);
        return Result.success();
    }

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        roleMapper.deleteById(id);
        return Result.success();
    }
}

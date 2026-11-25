package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.PetDynamic;
import com.pet.mapper.PetDynamicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物动态管理控制器
 *
 * <p>提供宠物动态相关的接口，包括：</p>
 * <ul>
 *   <li>动态列表查询（分页，支持标题搜索和按用户筛选）</li>
 *   <li>动态信息的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/dynamic")
public class PetDynamicController {

    @Autowired
    private PetDynamicMapper petDynamicMapper;

    /**
     * 分页查询宠物动态列表
     * 支持按标题模糊搜索和按发布者ID筛选
     *
     * @param pageNum  当前页码，默认第1页
     * @param pageSize 每页条数，默认10条
     * @param title    动态标题（模糊查询，可选）
     * @param userId   发布者用户ID（精确匹配，可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) Integer userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<PetDynamic> list = petDynamicMapper.selectList(title, userId);
        PageInfo<PetDynamic> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询宠物动态详情
     *
     * @param id 动态ID
     * @return 动态详情信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        PetDynamic dynamic = petDynamicMapper.selectById(id);
        if (dynamic == null) {
            return Result.error("动态不存在");
        }
        return Result.success(dynamic);
    }

    /**
     * 新增宠物动态
     *
     * @param dynamic 动态信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody PetDynamic dynamic) {
        petDynamicMapper.insert(dynamic);
        return Result.success();
    }

    /**
     * 修改宠物动态
     *
     * @param dynamic 动态信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody PetDynamic dynamic) {
        petDynamicMapper.updateById(dynamic);
        return Result.success();
    }

    /**
     * 根据ID删除宠物动态
     *
     * @param id 动态ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        petDynamicMapper.deleteById(id);
        return Result.success();
    }
}

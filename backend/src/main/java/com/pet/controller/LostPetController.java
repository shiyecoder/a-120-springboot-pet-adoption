package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.LostPet;
import com.pet.mapper.LostPetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 寻宠启事管理控制器
 *
 * <p>提供寻宠启事相关的接口，包括：</p>
 * <ul>
 *   <li>寻宠启事列表查询（分页，支持标题搜索和状态筛选）</li>
 *   <li>寻宠启事的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/lostPet")
public class LostPetController {

    @Autowired
    private LostPetMapper lostPetMapper;

    /**
     * 分页查询寻宠启事列表
     * 支持按标题模糊搜索和状态筛选
     *
     * @param pageNum  当前页码，默认第1页
     * @param pageSize 每页条数，默认10条
     * @param title    标题（模糊查询，可选）
     * @param status   状态：0-寻找中 1-已找到（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<LostPet> list = lostPetMapper.selectList(title, status);
        PageInfo<LostPet> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询寻宠启事详情
     *
     * @param id 寻宠启事ID
     * @return 寻宠启事详情
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        LostPet lostPet = lostPetMapper.selectById(id);
        if (lostPet == null) {
            return Result.error("寻宠启事不存在");
        }
        return Result.success(lostPet);
    }

    /**
     * 新增寻宠启事
     *
     * @param lostPet 寻宠启事信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody LostPet lostPet) {
        lostPetMapper.insert(lostPet);
        return Result.success();
    }

    /**
     * 修改寻宠启事
     *
     * @param lostPet 寻宠启事信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody LostPet lostPet) {
        lostPetMapper.updateById(lostPet);
        return Result.success();
    }

    /**
     * 根据ID删除寻宠启事
     *
     * @param id 寻宠启事ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        lostPetMapper.deleteById(id);
        return Result.success();
    }
}

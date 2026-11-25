package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Pet;
import com.pet.mapper.PetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 宠物管理控制器
 *
 * <p>提供宠物相关的接口，包括：</p>
 * <ul>
 *   <li>宠物列表查询（分页，支持多条件筛选）</li>
 *   <li>宠物信息的增删改查</li>
 *   <li>宠物统计数据（总数、领养状态分布、分类分布等）</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/pet")
public class PetController {

    @Autowired
    private PetMapper petMapper;

    /**
     * 分页查询宠物列表
     * 支持按名称、品种模糊搜索，按分类、领养状态精确筛选
     *
     * @param pageNum     当前页码，默认第1页
     * @param pageSize    每页条数，默认10条
     * @param name        宠物名称（模糊查询，可选）
     * @param breed       宠物品种（模糊查询，可选）
     * @param category    宠物分类（精确匹配，可选）
     * @param adoptStatus 领养状态：0-待领养 1-已领养 2-已下架（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) String breed,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) Integer adoptStatus,
                       @RequestParam(required = false) String gender,
                       @RequestParam(required = false) Integer minAge,
                       @RequestParam(required = false) Integer maxAge) {
        PageHelper.startPage(pageNum, pageSize);
        List<Pet> list = petMapper.selectList(name, breed, category, adoptStatus, gender, minAge, maxAge);
        PageInfo<Pet> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询宠物详情
     *
     * @param id 宠物ID
     * @return 宠物详情信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            return Result.error("宠物不存在");
        }
        return Result.success(pet);
    }

    /**
     * 新增宠物
     *
     * @param pet 宠物信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody Pet pet) {
        petMapper.insert(pet);
        return Result.success();
    }

    /**
     * 修改宠物信息
     *
     * @param pet 宠物信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody Pet pet) {
        petMapper.updateById(pet);
        return Result.success();
    }

    /**
     * 根据ID删除宠物
     *
     * @param id 宠物ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        petMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 获取宠物统计数据
     * 包括宠物总数、各领养状态数量、按分类统计、按品种统计、按健康状况统计
     *
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        // 宠物总数
        stats.put("total", petMapper.countTotal());
        // 按领养状态统计
        stats.put("waitingAdopt", petMapper.countByAdoptStatus(0));
        stats.put("inReview", petMapper.countByAdoptStatus(1));
        stats.put("adopted", petMapper.countByAdoptStatus(2));
        // 按分类统计
        stats.put("categoryStats", petMapper.countByCategory());
        // 按品种统计
        stats.put("breedStats", petMapper.countByBreed());
        // 按健康状况统计
        stats.put("healthStats", petMapper.countByHealthStatus());
        return Result.success(stats);
    }
}

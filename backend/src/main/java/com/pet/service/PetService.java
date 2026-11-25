package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Pet;
import com.pet.mapper.PetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 宠物业务逻辑层
 *
 * <p>提供宠物相关的业务操作，包括：</p>
 * <ul>
 *   <li>宠物分页查询（支持名称、品种、分类、领养状态筛选）</li>
 *   <li>宠物的增删改查</li>
 *   <li>宠物统计（总数、按领养状态、按分类、按品种、按健康状况）</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class PetService {

    @Autowired
    private PetMapper petMapper;

    /**
     * 分页查询宠物列表
     *
     * @param pageNum     当前页码
     * @param pageSize    每页显示条数
     * @param name        宠物名称（模糊查询，可为null）
     * @param breed       宠物品种（模糊查询，可为null）
     * @param category    宠物分类（精确匹配，可为null）
     * @param adoptStatus 领养状态：0-待领养 1-已领养 2-已下架（可为null）
     * @return 分页结果，包含宠物列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, String name, String breed, String category, Integer adoptStatus, String gender, Integer minAge, Integer maxAge) {
        PageHelper.startPage(pageNum, pageSize);
        List<Pet> list = petMapper.selectList(name, breed, category, adoptStatus, gender, minAge, maxAge);
        // 封装分页信息
        PageInfo<Pet> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询宠物详情
     *
     * @param id 宠物ID
     * @return 宠物信息，不存在返回null
     */
    public Pet getById(Integer id) {
        return petMapper.selectById(id);
    }

    /**
     * 新增宠物
     * 自动设置创建时间和更新时间为当前时间
     *
     * @param pet 宠物信息
     * @return 操作结果
     */
    public Result add(Pet pet) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        pet.setCreatedAt(now);
        pet.setUpdatedAt(now);
        petMapper.insert(pet);
        return Result.success();
    }

    /**
     * 修改宠物信息
     *
     * @param pet 宠物信息（id必填）
     * @return 操作结果
     */
    public Result update(Pet pet) {
        pet.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        petMapper.updateById(pet);
        return Result.success();
    }

    /**
     * 根据ID删除宠物
     *
     * @param id 宠物ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        petMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 获取宠物统计数据
     * 包括：总数、各领养状态数量、按分类统计、按品种统计、按健康状况统计
     *
     * @return 统计数据Map，包含以下字段：
     *         total - 宠物总数
     *         pending - 待领养数量
     *         reviewing - 审核中数量
     *         adopted - 已领养数量
     *         byCategory - 按分类统计列表
     *         byBreed - 按品种统计列表
     *         byHealthStatus - 按健康状况统计列表
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        // 宠物总数
        statistics.put("total", petMapper.countTotal());
        // 按领养状态统计：0-待领养 1-审核中 2-已领养
        statistics.put("pending", petMapper.countByAdoptStatus(0));
        statistics.put("reviewing", petMapper.countByAdoptStatus(1));
        statistics.put("adopted", petMapper.countByAdoptStatus(2));
        // 按分类统计
        statistics.put("byCategory", petMapper.countByCategory());
        // 按品种统计
        statistics.put("byBreed", petMapper.countByBreed());
        // 按健康状况统计
        statistics.put("byHealthStatus", petMapper.countByHealthStatus());
        return statistics;
    }
}

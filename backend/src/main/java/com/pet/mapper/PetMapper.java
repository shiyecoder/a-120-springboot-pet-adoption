package com.pet.mapper;

import com.pet.entity.Pet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 宠物数据访问层接口
 *
 * <p>提供宠物信息的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询宠物列表（支持名称、品种、分类、领养状态筛选）</li>
 *   <li>宠物统计（总数、按领养状态、按分类、按品种、按健康状况）</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface PetMapper {

    /**
     * 条件查询宠物列表
     *
     * @param name        宠物名称（模糊查询，可为null）
     * @param breed       宠物品种（模糊查询，可为null）
     * @param category    宠物分类（精确匹配，可为null）
     * @param adoptStatus 领养状态：0-待领养 1-已领养 2-已下架（可为null）
     * @return 满足条件的宠物列表
     */
    List<Pet> selectList(@Param("name") String name,
                         @Param("breed") String breed,
                         @Param("category") String category,
                         @Param("adoptStatus") Integer adoptStatus,
                         @Param("gender") String gender,
                         @Param("minAge") Integer minAge,
                         @Param("maxAge") Integer maxAge);

    /**
     * 根据ID查询宠物详情
     *
     * @param id 宠物ID
     * @return 宠物信息，不存在返回null
     */
    Pet selectById(@Param("id") Integer id);

    /**
     * 新增宠物
     *
     * @param pet 宠物信息
     * @return 影响行数，成功返回1
     */
    int insert(Pet pet);

    /**
     * 根据ID修改宠物信息
     *
     * @param pet 宠物信息（id必填）
     * @return 影响行数，成功返回1
     */
    int updateById(Pet pet);

    /**
     * 根据ID删除宠物
     *
     * @param id 宠物ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询宠物总数
     *
     * @return 宠物总数量
     */
    int countTotal();

    /**
     * 按领养状态统计宠物数量
     *
     * @param status 领养状态：0-待领养 1-已领养 2-已下架
     * @return 该状态下的宠物数量
     */
    int countByAdoptStatus(@Param("status") Integer status);

    /**
     * 按宠物分类统计数量
     * 用于图表展示各分类宠物占比
     *
     * @return 统计数据列表，包含 name（分类名称）和 count（数量）
     */
    List<Map<String, Object>> countByCategory();

    /**
     * 按宠物品种统计数量
     * 用于图表展示各品种宠物占比
     *
     * @return 统计数据列表，包含 name（品种名称）和 count（数量）
     */
    List<Map<String, Object>> countByBreed();

    /**
     * 按健康状况统计数量
     * 用于图表展示宠物健康分布
     *
     * @return 统计数据列表，包含 name（健康状况）和 count（数量）
     */
    List<Map<String, Object>> countByHealthStatus();
}

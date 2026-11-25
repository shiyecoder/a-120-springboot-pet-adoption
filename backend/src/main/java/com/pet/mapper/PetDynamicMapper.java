package com.pet.mapper;

import com.pet.entity.PetDynamic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 宠物动态数据访问层接口
 *
 * <p>提供宠物动态的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询动态列表（支持标题模糊搜索、按用户筛选），关联用户信息</li>
 *   <li>动态的增删改查基础操作</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface PetDynamicMapper {

    /**
     * 条件查询宠物动态列表
     * 关联查询发布者用户名和头像
     *
     * @param title  标题（模糊查询，可为null）
     * @param userId 发布者用户ID（精确匹配，可为null）
     * @return 满足条件的宠物动态列表
     */
    List<PetDynamic> selectList(@Param("title") String title,
                                @Param("userId") Integer userId);

    /**
     * 根据ID查询宠物动态详情
     *
     * @param id 动态ID
     * @return 动态信息，不存在返回null
     */
    PetDynamic selectById(@Param("id") Integer id);

    /**
     * 新增宠物动态
     *
     * @param dynamic 动态信息
     * @return 影响行数，成功返回1
     */
    int insert(PetDynamic dynamic);

    /**
     * 根据ID修改宠物动态
     *
     * @param dynamic 动态信息（id必填）
     * @return 影响行数，成功返回1
     */
    int updateById(PetDynamic dynamic);

    /**
     * 根据ID删除宠物动态
     *
     * @param id 动态ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);
}

package com.pet.mapper;

import com.pet.entity.LostPet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寻宠启事数据访问层接口
 *
 * <p>提供寻宠启事的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询寻宠列表（支持标题模糊搜索、状态筛选），关联用户信息</li>
 *   <li>寻宠启事的增删改查基础操作</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface LostPetMapper {

    /**
     * 条件查询寻宠启事列表
     * 关联查询发布者用户名
     *
     * @param title  标题（模糊查询，可为null）
     * @param status 状态：0-寻找中 1-已找到（可为null）
     * @return 满足条件的寻宠启事列表
     */
    List<LostPet> selectList(@Param("title") String title,
                             @Param("status") Integer status);

    /**
     * 根据ID查询寻宠启事详情
     *
     * @param id 寻宠启事ID
     * @return 寻宠启事信息，不存在返回null
     */
    LostPet selectById(@Param("id") Integer id);

    /**
     * 新增寻宠启事
     *
     * @param lostPet 寻宠启事信息
     * @return 影响行数，成功返回1
     */
    int insert(LostPet lostPet);

    /**
     * 根据ID修改寻宠启事
     *
     * @param lostPet 寻宠启事信息（id必填）
     * @return 影响行数，成功返回1
     */
    int updateById(LostPet lostPet);

    /**
     * 根据ID删除寻宠启事
     *
     * @param id 寻宠启事ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);
}

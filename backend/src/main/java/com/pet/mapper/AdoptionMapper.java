package com.pet.mapper;

import com.pet.entity.Adoption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 领养记录数据访问层接口
 *
 * <p>提供领养申请的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询领养列表（支持按用户、状态、宠物名称筛选），关联用户和宠物信息</li>
 *   <li>领养统计（总数、按状态、按月份范围）</li>
 *   <li>检查用户是否已对某宠物发起领养申请</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface AdoptionMapper {

    /**
     * 条件查询领养记录列表
     * 关联查询用户名、宠物名称、宠物照片
     *
     * @param userId  领养人ID（精确匹配，可为null，用于普通用户查看自己的申请）
     * @param status  审核状态：0-待审核 1-已通过 2-已拒绝（可为null）
     * @param petName 宠物名称（模糊查询，可为null）
     * @return 满足条件的领养记录列表
     */
    List<Adoption> selectList(@Param("userId") Integer userId,
                              @Param("status") Integer status,
                              @Param("petName") String petName);

    /**
     * 根据ID查询领养记录详情
     *
     * @param id 领养记录ID
     * @return 领养记录信息，不存在返回null
     */
    Adoption selectById(@Param("id") Integer id);

    /**
     * 根据用户ID和宠物ID查询领养记录
     * 用于判断用户是否已申请领养某宠物，避免重复申请
     *
     * @param userId 用户ID
     * @param petId  宠物ID
     * @return 领养记录，不存在返回null
     */
    Adoption selectByUserAndPet(@Param("userId") Integer userId,
                                @Param("petId") Integer petId);

    /**
     * 新增领养申请
     *
     * @param adoption 领养信息（userId、petId、reason必填）
     * @return 影响行数，成功返回1
     */
    int insert(Adoption adoption);

    /**
     * 根据ID修改领养记录（用于审核操作）
     *
     * @param adoption 领养信息（id必填，通常更新status和remark）
     * @return 影响行数，成功返回1
     */
    int updateById(Adoption adoption);

    /**
     * 根据ID删除领养记录
     *
     * @param id 领养记录ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询领养记录总数
     *
     * @return 领养记录总数量
     */
    int countTotal();

    /**
     * 按审核状态统计领养数量
     *
     * @param status 审核状态：0-待审核 1-已通过 2-已拒绝
     * @return 该状态下的领养数量
     */
    int countByStatus(@Param("status") Integer status);

    /**
     * 统计指定月份范围内每月的领养数量
     * 用于图表展示领养趋势
     *
     * @param startMonth 起始月份，格式：yyyy-MM
     * @param endMonth   结束月份，格式：yyyy-MM
     * @return 每月统计数据列表，包含 month（月份）和 count（数量）
     */
    List<Map<String, Object>> countByMonthRange(@Param("startMonth") String startMonth,
                                                 @Param("endMonth") String endMonth);
}

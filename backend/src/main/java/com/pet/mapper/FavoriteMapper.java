package com.pet.mapper;

import com.pet.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收藏数据访问层接口
 *
 * <p>提供收藏功能的增删查操作，包括：</p>
 * <ul>
 *   <li>查询用户收藏列表（支持按收藏类型筛选）</li>
 *   <li>判断用户是否已收藏某目标</li>
 *   <li>取消收藏（支持按ID删除和按用户+目标删除）</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface FavoriteMapper {

    /**
     * 查询用户的收藏列表
     *
     * @param userId     用户ID
     * @param targetType 收藏目标类型：pet/article/dynamic（可为null，为null查全部）
     * @return 用户的收藏列表
     */
    List<Favorite> selectByUser(@Param("userId") Integer userId,
                                @Param("targetType") String targetType);

    /**
     * 查询用户是否已收藏某目标
     * 用于前端展示收藏状态（已收藏/未收藏）
     *
     * @param userId     用户ID
     * @param targetId   收藏目标ID
     * @param targetType 收藏目标类型
     * @return 收藏记录，未收藏返回null
     */
    Favorite selectByUserAndTarget(@Param("userId") Integer userId,
                                   @Param("targetId") Integer targetId,
                                   @Param("targetType") String targetType);

    /**
     * 新增收藏
     *
     * @param favorite 收藏信息（userId、targetId、targetType必填）
     * @return 影响行数，成功返回1
     */
    int insert(Favorite favorite);

    /**
     * 根据ID删除收藏
     *
     * @param id 收藏记录ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 根据用户ID和目标信息取消收藏
     * 用于用户点击"取消收藏"按钮时调用
     *
     * @param userId     用户ID
     * @param targetId   收藏目标ID
     * @param targetType 收藏目标类型
     * @return 影响行数，成功返回1
     */
    int deleteByUserAndTarget(@Param("userId") Integer userId,
                              @Param("targetId") Integer targetId,
                              @Param("targetType") String targetType);
}

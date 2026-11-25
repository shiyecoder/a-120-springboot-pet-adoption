package com.pet.mapper;

import com.pet.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论数据访问层接口
 *
 * <p>提供评论的增删查操作，包括：</p>
 * <ul>
 *   <li>按目标查询评论列表（支持按目标ID和目标类型筛选），关联用户信息</li>
 *   <li>评论统计</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface CommentMapper {

    /**
     * 条件查询评论列表
     * 关联查询评论者用户名和头像
     *
     * @param targetId   评论目标ID（可为null）
     * @param targetType 评论目标类型：article/dynamic/pet（可为null）
     * @return 满足条件的评论列表
     */
    List<Comment> selectList(@Param("targetId") Integer targetId,
                             @Param("targetType") String targetType);

    /**
     * 新增评论
     *
     * @param comment 评论信息（userId、targetId、targetType、content必填）
     * @return 影响行数，成功返回1
     */
    int insert(Comment comment);

    /**
     * 根据ID删除评论
     *
     * @param id 评论ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询评论总数
     *
     * @return 评论总数量
     */
    int countTotal();
}

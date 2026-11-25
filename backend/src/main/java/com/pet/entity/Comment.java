package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论实体类
 * 对应数据库表: comment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    /** 评论ID，主键自增 */
    private Integer id;

    /** 评论者用户ID */
    private Integer userId;

    /** 评论目标ID（文章ID/动态ID等） */
    private Integer targetId;

    /** 评论目标类型（article/dynamic/pet） */
    private String targetType;

    /** 评论内容 */
    private String content;

    /** 创建时间 */
    private String createdAt;

    // ========== 非数据库字段 ==========

    /** 评论者用户名，关联查询时填充 */
    private String username;

    /** 评论者头像，关联查询时填充 */
    private String userAvatar;
}

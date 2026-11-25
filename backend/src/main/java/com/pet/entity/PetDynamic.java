package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宠物动态实体类
 * 对应数据库表: pet_dynamic
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDynamic {

    /** 动态ID，主键自增 */
    private Integer id;

    /** 发布者用户ID */
    private Integer userId;

    /** 动态标题 */
    private String title;

    /** 动态内容 */
    private String content;

    /** 图片地址 */
    private String photo;

    /** 点赞数 */
    private Integer likeCount;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;

    // ========== 非数据库字段 ==========

    /** 发布者用户名，关联查询时填充 */
    private String username;

    /** 发布者头像，关联查询时填充 */
    private String userAvatar;
}

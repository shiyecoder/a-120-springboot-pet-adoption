package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章/公告实体类
 * 对应数据库表: article
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {

    /** 文章ID，主键自增 */
    private Integer id;

    /** 作者用户ID */
    private Integer authorId;

    /** 文章标题 */
    private String title;

    /** 文章内容 */
    private String content;

    /** 封面图片地址 */
    private String cover;

    /** 浏览量 */
    private Integer viewCount;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;

    // ========== 非数据库字段 ==========

    /** 作者名称，关联查询时填充 */
    private String authorName;
}

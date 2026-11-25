package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏实体类
 * 对应数据库表: favorite
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Favorite {

    /** 收藏ID，主键自增 */
    private Integer id;

    /** 收藏者用户ID */
    private Integer userId;

    /** 收藏目标ID（宠物ID/文章ID等） */
    private Integer targetId;

    /** 收藏目标类型（pet/article/dynamic） */
    private String targetType;

    /** 创建时间 */
    private String createdAt;

    // ========== 关联查询填充（用于收藏列表展示） ==========

    private String petName;
    private String petPhoto;
    private String petBreed;
    private String petCategory;
    private String articleTitle;
    private String articleCover;
    private String articleSummary;

    /** 获取目标详情对象，供前端展示 */
    public java.util.Map<String, Object> getTargetInfo() {
        java.util.Map<String, Object> info = new java.util.HashMap<>();
        if ("pet".equals(targetType)) {
            info.put("name", petName);
            info.put("photo", petPhoto);
            info.put("breed", petBreed);
            info.put("category", petCategory);
        } else if ("article".equals(targetType)) {
            info.put("title", articleTitle);
            info.put("cover", articleCover);
            info.put("summary", articleSummary);
        }
        return info;
    }
}

package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 领养记录实体类
 * 对应数据库表: adoption
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Adoption {

    /** 领养记录ID，主键自增 */
    private Integer id;

    /** 领养人ID，关联用户表 */
    private Integer userId;

    /** 被领养宠物ID，关联宠物表 */
    private Integer petId;

    /** 领养理由/申请说明 */
    private String reason;

    /** 家庭环境描述 */
    private String homeEnvironment;

    /** 资质材料图片URL */
    private String materialPhoto;

    /** 审核状态: 0-待审核 1-已通过 2-已拒绝 */
    private Integer status;

    /** 审核意见（管理员审核时填写） */
    private String reviewComment;

    /** 审核人ID */
    private Integer reviewerId;

    /** 审核时间 */
    private String reviewTime;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;

    // ========== 非数据库字段 ==========

    /** 领养人用户名，关联查询时填充 */
    private String username;

    /** 宠物名称，关联查询时填充 */
    private String petName;

    /** 宠物类别，关联查询时填充 */
    private String petCategory;

    /** 宠物照片，关联查询时填充 */
    private String petPhoto;

    /** 申请人手机号，关联查询时填充 */
    private String phone;
}

package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寻宠启事实体类
 * 对应数据库表: lost_pet
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LostPet {

    /** 寻宠启事ID，主键自增 */
    private Integer id;

    /** 发布者用户ID */
    private Integer userId;

    /** 标题 */
    private String title;

    /** 详细内容 */
    private String content;

    /** 照片地址 */
    private String photo;

    /** 联系方式 */
    private String contact;

    /** 丢失地点 */
    private String location;

    /** 状态: 0=寻找中, 1=已找到 */
    private Integer status;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;

    // ========== 非数据库字段 ==========

    /** 发布者用户名，关联查询时填充 */
    private String username;
}

package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宠物实体类
 * 对应数据库表: pet
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pet {

    /** 宠物ID，主键自增 */
    private Integer id;

    /** 宠物名称 */
    private String name;

    /** 宠物分类（如：猫、狗、兔子） */
    private String category;

    /** 宠物品种（如：金毛、英短、哈士奇） */
    private String breed;

    /** 宠物年龄（月） */
    private Integer age;

    /** 宠物性别: 公/母 */
    private String gender;

    /** 宠物照片地址 */
    private String photo;

    /** 健康状况（如：健康、已绝育、已免疫） */
    private String healthStatus;

    /** 宠物描述/介绍 */
    private String description;

    /** 领养状态: 0-待领养 1-审核中 2-已领养 */
    private Integer adoptStatus = 0;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;
}

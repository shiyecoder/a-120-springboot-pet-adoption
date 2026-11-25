package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色实体类
 * 对应数据库表: role
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    /** 角色ID，主键自增 */
    private Integer id;

    /** 角色名称（如：管理员、普通用户） */
    private String name;

    /** 角色编码（如：admin、user） */
    private String code;

    /** 角色描述 */
    private String description;

    /** 创建时间 */
    private String createdAt;
}

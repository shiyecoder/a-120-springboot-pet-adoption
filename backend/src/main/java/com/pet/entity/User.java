package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户实体类
 * 对应数据库表: user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /** 用户ID，主键自增 */
    private Integer id;

    /** 用户名，用于登录 */
    private String username;

    /** 密码，加密存储 */
    private String password;

    /** 用户昵称，用于前端展示 */
    private String nickname;

    /** 用户头像地址 */
    private String avatar;

    /** 手机号码 */
    private String phone;

    /** 电子邮箱 */
    private String email;

    /** 角色ID，关联角色表 */
    private Integer roleId;

    /** 账号状态: 0-禁用 1-正常 */
    private Integer status;

    /** 个人简介 */
    private String intro;

    /** 创建时间 */
    private String createdAt;

    /** 更新时间 */
    private String updatedAt;

    // ========== 非数据库字段 ==========

    /** 角色名称，关联查询时填充 */
    private String roleName;
}

package com.pet.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 菜单实体类
 * 对应数据库表: menu
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Menu {

    /** 菜单ID，主键自增 */
    private Integer id;

    /** 菜单名称 */
    private String name;

    /** 菜单路径（前端路由路径） */
    private String path;

    /** 菜单图标 */
    private String icon;

    /** 父级菜单ID，顶级菜单为0 */
    private Integer parentId;

    /** 排序号，值越小越靠前 */
    private Integer sortOrder;

    /** 是否可见: 0=隐藏, 1=显示 */
    private Integer visible;

    /** 创建时间 */
    private String createdAt;

    // ========== 非数据库字段 ==========

    /** 子菜单列表，构建菜单树时填充 */
    private List<Menu> children;
}

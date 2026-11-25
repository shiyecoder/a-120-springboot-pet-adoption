package com.pet.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果封装类
 *
 * <p>用于封装分页查询返回的数据，包括数据列表和分页信息。
 * 通常与 PageHelper 分页插件配合使用。</p>
 *
 * <p>响应格式示例：</p>
 * <pre>
 * {
 *   "total": 100,
 *   "list": [ ... ],
 *   "pageNum": 1,
 *   "pageSize": 10
 * }
 * </pre>
 *
 * @author pet
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult {

    /** 总记录数 */
    private long total;

    /** 当前页的数据列表 */
    private List<?> list;

    /** 当前页码（从 1 开始） */
    private int pageNum;

    /** 每页显示的记录数 */
    private int pageSize;
}

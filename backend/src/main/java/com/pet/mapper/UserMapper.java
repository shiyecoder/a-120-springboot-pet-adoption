package com.pet.mapper;

import com.pet.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户数据访问层接口
 *
 * <p>提供用户信息的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询用户列表（支持用户名、手机号、状态筛选）</li>
 *   <li>根据ID/用户名精确查询</li>
 *   <li>用户统计（总数、按月统计）</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface UserMapper {

    /**
     * 条件查询用户列表
     * 支持按用户名模糊搜索、手机号模糊搜索、账号状态筛选
     *
     * @param username 用户名（模糊查询，可为null）
     * @param phone    手机号（模糊查询，可为null）
     * @param status   账号状态：0-禁用 1-正常（可为null）
     * @return 满足条件的用户列表，包含关联的角色名称
     */
    List<User> selectList(@Param("username") String username,
                          @Param("phone") String phone,
                          @Param("status") Integer status);

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户信息（包含角色名称），不存在返回null
     */
    User selectById(@Param("id") Integer id);

    /**
     * 根据用户名查询用户（用于登录校验、用户名唯一性检查）
     *
     * @param username 用户名（精确匹配）
     * @return 用户信息，不存在返回null
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 新增用户
     *
     * @param user 用户信息（username、password等必填）
     * @return 影响行数，成功返回1
     */
    int insert(User user);

    /**
     * 根据ID修改用户信息
     *
     * @param user 用户信息（id必填，其他字段选择性更新）
     * @return 影响行数，成功返回1
     */
    int updateById(User user);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询用户总数
     *
     * @return 用户总数量
     */
    int countTotal();

    /**
     * 统计指定月份新增的用户数量
     *
     * @param month 月份，格式：yyyy-MM
     * @return 该月份新注册的用户数量
     */
    int countByMonth(@Param("month") String month);

    /**
     * 统计指定月份范围内每月新增的用户数量
     * 用于图表展示用户增长趋势
     *
     * @param startMonth 起始月份，格式：yyyy-MM
     * @param endMonth   结束月份，格式：yyyy-MM
     * @return 每月统计数据列表，包含 month（月份）和 count（数量）
     */
    List<Map<String, Object>> countByMonthRange(@Param("startMonth") String startMonth,
                                                 @Param("endMonth") String endMonth);
}

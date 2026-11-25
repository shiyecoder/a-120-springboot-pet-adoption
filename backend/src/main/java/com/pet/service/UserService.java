package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.User;
import com.pet.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 用户业务逻辑层
 *
 * <p>提供用户相关的业务操作，包括：</p>
 * <ul>
 *   <li>用户分页查询</li>
 *   <li>用户登录与注册</li>
 *   <li>用户信息的增删改查</li>
 *   <li>密码修改</li>
 *   <li>用户统计（总数、按月统计、月份范围统计）</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 分页查询用户列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @param username 用户名（模糊查询，可为null）
     * @param phone    手机号（模糊查询，可为null）
     * @param status   账号状态：0-禁用 1-正常（可为null）
     * @return 分页结果，包含用户列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, String username, String phone, Integer status) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<User> list = userMapper.selectList(username, phone, status);
        // 封装分页信息
        PageInfo<User> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户信息，不存在返回null
     */
    public User getById(Integer id) {
        return userMapper.selectById(id);
    }

    /**
     * 用户登录
     * 根据用户名查找用户，校验密码是否匹配
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户信息，失败返回null
     */
    public User login(String username, String password) {
        // 根据用户名查找用户
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        // 校验密码是否匹配
        if (!user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    /**
     * 用户注册
     * 检查用户名是否已存在，设置默认值后新增用户
     *
     * @param user 注册用户信息
     * @return 注册结果
     */
    public Result register(User user) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        // 设置默认值：普通用户角色、正常状态
        user.setRoleId(2);
        user.setStatus(1);
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userMapper.insert(user);
        return Result.success();
    }

    /**
     * 修改用户信息
     *
     * @param user 用户信息（id必填）
     * @return 操作结果
     */
    public Result update(User user) {
        user.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        userMapper.updateById(user);
        return Result.success();
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        userMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 修改用户密码
     * 需要验证旧密码是否正确
     *
     * @param id          用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    public Result updatePassword(Integer id, String oldPassword, String newPassword) {
        // 查询当前用户信息
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 验证旧密码是否正确
        if (!user.getPassword().equals(oldPassword)) {
            return Result.error("旧密码不正确");
        }
        // 更新密码
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setPassword(newPassword);
        updateUser.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        userMapper.updateById(updateUser);
        return Result.success();
    }

    /**
     * 查询用户总数
     *
     * @return 用户总数量
     */
    public int countTotal() {
        return userMapper.countTotal();
    }

    /**
     * 统计指定月份新增的用户数量
     *
     * @param month 月份，格式：yyyy-MM
     * @return 该月份新注册的用户数量
     */
    public int countByMonth(String month) {
        return userMapper.countByMonth(month);
    }

    /**
     * 统计指定月份范围内每月新增的用户数量
     * 用于图表展示用户增长趋势
     *
     * @param startMonth 起始月份，格式：yyyy-MM
     * @param endMonth   结束月份，格式：yyyy-MM
     * @return 每月统计数据列表，包含 month 和 count
     */
    public List<Map<String, Object>> countByMonthRange(String startMonth, String endMonth) {
        return userMapper.countByMonthRange(startMonth, endMonth);
    }
}

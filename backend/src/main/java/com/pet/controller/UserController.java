package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.User;
import com.pet.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 *
 * <p>提供用户相关的接口，包括：</p>
 * <ul>
 *   <li>用户登录、注册</li>
 *   <li>用户列表查询（分页）</li>
 *   <li>用户信息的增删改查</li>
 *   <li>修改密码</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录
     * 根据用户名和密码进行验证，登录成功返回用户信息（密码置空）
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录结果，成功时返回用户信息
     */
    @PostMapping("/login")
    public Result login(@RequestParam String username, @RequestParam String password) {
        // 根据用户名查询用户
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }
        // 校验密码
        if (!user.getPassword().equals(password)) {
            return Result.error("密码错误");
        }
        // 校验账号状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("该账号已被禁用，请联系管理员");
        }
        // 密码置空后返回用户信息
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 用户注册
     * 校验用户名是否已存在，不存在则新增用户
     *
     * @param user 用户注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        // 设置默认角色为普通用户，状态为启用
        if (user.getRoleId() == null) {
            user.setRoleId(2);
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userMapper.insert(user);
        return Result.success();
    }

    /**
     * 分页查询用户列表
     * 支持按用户名、手机号模糊搜索和账号状态筛选
     *
     * @param pageNum  当前页码，默认第1页
     * @param pageSize 每页条数，默认10条
     * @param username 用户名（模糊查询，可选）
     * @param phone    手机号（模糊查询，可选）
     * @param status   账号状态：0-禁用 1-正常（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String username,
                       @RequestParam(required = false) String phone,
                       @RequestParam(required = false) Integer status) {
        // 使用 PageHelper 进行分页
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectList(username, phone, status);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详情信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 管理员新增用户
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody User user) {
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        if (user.getRoleId() == null) {
            user.setRoleId(2);
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userMapper.insert(user);
        return Result.success();
    }

    /**
     * 修改用户信息
     *
     * @param user 用户信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody User user) {
        userMapper.updateById(user);
        return Result.success();
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        userMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 修改密码
     * 校验旧密码是否正确，正确则更新为新密码
     *
     * @param id          用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestParam Integer id,
                                 @RequestParam String oldPassword,
                                 @RequestParam String newPassword) {
        // 查询用户信息
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 校验旧密码
        if (!user.getPassword().equals(oldPassword)) {
            return Result.error("旧密码错误");
        }
        // 更新密码
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setPassword(newPassword);
        userMapper.updateById(updateUser);
        return Result.success();
    }

    /**
     * 获取用户个人信息
     * 用于个人中心页面展示
     *
     * @param id 用户ID
     * @return 用户个人信息
     */
    @GetMapping("/info/{id}")
    public Result getUserInfo(@PathVariable Integer id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }
}

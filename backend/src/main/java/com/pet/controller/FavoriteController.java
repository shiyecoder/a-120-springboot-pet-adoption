package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Favorite;
import com.pet.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收藏管理控制器
 *
 * <p>提供收藏相关的接口，包括：</p>
 * <ul>
 *   <li>收藏列表查询（分页，支持按收藏类型筛选）</li>
 *   <li>收藏/取消收藏切换（toggle）</li>
 *   <li>检查是否已收藏</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteMapper favoriteMapper;

    /**
     * 分页查询用户收藏列表
     * 支持按收藏目标类型筛选
     *
     * @param pageNum    当前页码，默认第1页
     * @param pageSize   每页条数，默认10条
     * @param userId     用户ID（可选）
     * @param targetType 收藏目标类型：pet/article/dynamic（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) Integer userId,
                       @RequestParam(required = false) String targetType) {
        PageHelper.startPage(pageNum, pageSize);
        List<Favorite> list = favoriteMapper.selectByUser(userId, targetType);
        PageInfo<Favorite> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 收藏/取消收藏切换
     * 如果已收藏则取消收藏，未收藏则添加收藏
     *
     * @param userId     用户ID
     * @param targetId   收藏目标ID
     * @param targetType 收藏目标类型：pet/article/dynamic
     * @return 操作结果
     */
    @PostMapping("/toggle")
    public Result toggle(@RequestParam Integer userId,
                         @RequestParam Integer targetId,
                         @RequestParam String targetType) {
        // 查询是否已收藏
        Favorite exist = favoriteMapper.selectByUserAndTarget(userId, targetId, targetType);
        if (exist != null) {
            // 已收藏，执行取消收藏
            favoriteMapper.deleteByUserAndTarget(userId, targetId, targetType);
            return Result.success("取消收藏成功");
        } else {
            // 未收藏，执行添加收藏
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setTargetId(targetId);
            favorite.setTargetType(targetType);
            favoriteMapper.insert(favorite);
            return Result.success("收藏成功");
        }
    }

    /**
     * 检查用户是否已收藏某目标
     * 用于前端展示收藏按钮的状态（已收藏/未收藏）
     *
     * @param userId     用户ID
     * @param targetId   收藏目标ID
     * @param targetType 收藏目标类型
     * @return 是否已收藏（true/false）
     */
    @GetMapping("/check")
    public Result isFavorited(@RequestParam Integer userId,
                              @RequestParam Integer targetId,
                              @RequestParam String targetType) {
        Favorite favorite = favoriteMapper.selectByUserAndTarget(userId, targetId, targetType);
        return Result.success(favorite != null);
    }
}

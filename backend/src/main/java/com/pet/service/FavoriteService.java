package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Favorite;
import com.pet.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 收藏业务逻辑层
 *
 * <p>提供收藏相关的业务操作，包括：</p>
 * <ul>
 *   <li>收藏列表分页查询（支持按用户和目标类型筛选）</li>
 *   <li>收藏/取消收藏切换（toggle模式）</li>
 *   <li>判断用户是否已收藏某目标</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    /**
     * 分页查询收藏列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页显示条数
     * @param userId     用户ID
     * @param targetType 收藏目标类型：pet/article/dynamic（可为null）
     * @return 分页结果，包含收藏列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, Integer userId, String targetType) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<Favorite> list = favoriteMapper.selectByUser(userId, targetType);
        // 封装分页信息
        PageInfo<Favorite> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 收藏/取消收藏切换
     * 如果用户已收藏该目标则取消收藏，未收藏则添加收藏
     *
     * @param userId     用户ID
     * @param targetId   收藏目标ID
     * @param targetType 收藏目标类型
     * @return 操作结果（提示已收藏或已取消收藏）
     */
    public Result toggle(Integer userId, Integer targetId, String targetType) {
        // 查询用户是否已收藏该目标
        Favorite existing = favoriteMapper.selectByUserAndTarget(userId, targetId, targetType);
        if (existing != null) {
            // 已收藏则取消收藏
            favoriteMapper.deleteByUserAndTarget(userId, targetId, targetType);
            return Result.success("取消收藏成功");
        } else {
            // 未收藏则添加收藏
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setTargetId(targetId);
            favorite.setTargetType(targetType);
            favorite.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            favoriteMapper.insert(favorite);
            return Result.success("收藏成功");
        }
    }

    /**
     * 判断用户是否已收藏某目标
     *
     * @param userId     用户ID
     * @param targetId   收藏目标ID
     * @param targetType 收藏目标类型
     * @return true-已收藏 false-未收藏
     */
    public boolean isFavorited(Integer userId, Integer targetId, String targetType) {
        Favorite favorite = favoriteMapper.selectByUserAndTarget(userId, targetId, targetType);
        return favorite != null;
    }
}

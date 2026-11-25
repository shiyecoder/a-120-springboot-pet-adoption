package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Comment;
import com.pet.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 评论业务逻辑层
 *
 * <p>提供评论相关的业务操作，包括：</p>
 * <ul>
 *   <li>评论分页查询（支持按目标ID和目标类型筛选）</li>
 *   <li>发表评论</li>
 *   <li>删除评论</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    /**
     * 分页查询评论列表
     *
     * @param pageNum    当前页码
     * @param pageSize   每页显示条数
     * @param targetId   评论目标ID（可为null）
     * @param targetType 评论目标类型：article/dynamic/pet（可为null）
     * @return 分页结果，包含评论列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, Integer targetId, String targetType) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<Comment> list = commentMapper.selectList(targetId, targetType);
        // 封装分页信息
        PageInfo<Comment> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 发表评论
     *
     * @param comment 评论信息（userId、targetId、targetType、content必填）
     * @return 操作结果
     */
    public Result add(Comment comment) {
        comment.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        commentMapper.insert(comment);
        return Result.success();
    }

    /**
     * 根据ID删除评论
     *
     * @param id 评论ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        commentMapper.deleteById(id);
        return Result.success();
    }
}

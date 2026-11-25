package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Comment;
import com.pet.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论管理控制器
 *
 * <p>提供评论相关的接口，包括：</p>
 * <ul>
 *   <li>评论列表查询（分页，支持按目标筛选）</li>
 *   <li>新增评论</li>
 *   <li>删除评论</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentMapper commentMapper;

    /**
     * 分页查询评论列表
     * 支持按评论目标ID和目标类型筛选
     *
     * @param pageNum    当前页码，默认第1页
     * @param pageSize   每页条数，默认10条
     * @param targetId   评论目标ID（可选）
     * @param targetType 评论目标类型：article/dynamic/pet（可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) Integer targetId,
                       @RequestParam(required = false) String targetType) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = commentMapper.selectList(targetId, targetType);
        PageInfo<Comment> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 新增评论
     *
     * @param comment 评论信息（userId、targetId、targetType、content必填）
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        commentMapper.insert(comment);
        return Result.success();
    }

    /**
     * 根据ID删除评论
     *
     * @param id 评论ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        commentMapper.deleteById(id);
        return Result.success();
    }
}

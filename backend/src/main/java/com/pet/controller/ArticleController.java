package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Article;
import com.pet.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章/公告管理控制器
 *
 * <p>提供文章相关的接口，包括：</p>
 * <ul>
 *   <li>文章列表查询（分页，支持标题搜索）</li>
 *   <li>文章信息的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 分页查询文章列表
     * 支持按标题模糊搜索
     *
     * @param pageNum  当前页码，默认第1页
     * @param pageSize 每页条数，默认10条
     * @param title    文章标题（模糊查询，可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleMapper.selectList(title);
        PageInfo<Article> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询文章详情
     * 每次查看文章时自动增加浏览量
     *
     * @param id 文章ID
     * @return 文章详情信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        // 浏览量+1
        articleMapper.updateViewCount(id);
        Article article = articleMapper.selectById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }

    /**
     * 新增文章
     *
     * @param article 文章信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result add(@RequestBody Article article) {
        articleMapper.insert(article);
        return Result.success();
    }

    /**
     * 修改文章
     *
     * @param article 文章信息（id必填）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result update(@RequestBody Article article) {
        articleMapper.updateById(article);
        return Result.success();
    }

    /**
     * 根据ID删除文章
     *
     * @param id 文章ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        articleMapper.deleteById(id);
        return Result.success();
    }
}

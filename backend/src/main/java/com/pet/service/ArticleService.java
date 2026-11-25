package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Article;
import com.pet.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 文章/公告业务逻辑层
 *
 * <p>提供文章相关的业务操作，包括：</p>
 * <ul>
 *   <li>文章分页查询（支持标题模糊搜索）</li>
 *   <li>文章详情查看（自动增加浏览量）</li>
 *   <li>文章的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 分页查询文章列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @param title    文章标题（模糊查询，可为null）
     * @return 分页结果，包含文章列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, String title) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<Article> list = articleMapper.selectList(title);
        // 封装分页信息
        PageInfo<Article> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询文章详情
     * 同时自动增加文章浏览量
     *
     * @param id 文章ID
     * @return 文章信息，不存在返回null
     */
    public Article getById(Integer id) {
        // 自增浏览量
        articleMapper.updateViewCount(id);
        // 查询文章详情
        return articleMapper.selectById(id);
    }

    /**
     * 新增文章
     *
     * @param article 文章信息
     * @return 操作结果
     */
    public Result add(Article article) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        article.setCreatedAt(now);
        article.setUpdatedAt(now);
        if (article.getViewCount() == null) {
            article.setViewCount(0);
        }
        articleMapper.insert(article);
        return Result.success();
    }

    /**
     * 修改文章
     *
     * @param article 文章信息（id必填）
     * @return 操作结果
     */
    public Result update(Article article) {
        article.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        articleMapper.updateById(article);
        return Result.success();
    }

    /**
     * 根据ID删除文章
     *
     * @param id 文章ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        articleMapper.deleteById(id);
        return Result.success();
    }
}

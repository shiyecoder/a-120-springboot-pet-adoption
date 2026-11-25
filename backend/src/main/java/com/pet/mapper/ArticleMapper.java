package com.pet.mapper;

import com.pet.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章/公告数据访问层接口
 *
 * <p>提供文章的增删改查操作，包括：</p>
 * <ul>
 *   <li>条件查询文章列表（支持标题模糊搜索），关联用户信息获取作者名称</li>
 *   <li>文章浏览量更新</li>
 *   <li>文章的增删改查基础操作</li>
 * </ul>
 *
 * @author pet
 */
@Mapper
public interface ArticleMapper {

    /**
     * 条件查询文章列表
     * 关联查询作者名称
     *
     * @param title 文章标题（模糊查询，可为null）
     * @return 满足条件的文章列表
     */
    List<Article> selectList(@Param("title") String title);

    /**
     * 根据ID查询文章详情
     *
     * @param id 文章ID
     * @return 文章信息（包含作者名称），不存在返回null
     */
    Article selectById(@Param("id") Integer id);

    /**
     * 新增文章
     *
     * @param article 文章信息
     * @return 影响行数，成功返回1
     */
    int insert(Article article);

    /**
     * 根据ID修改文章
     *
     * @param article 文章信息（id必填）
     * @return 影响行数，成功返回1
     */
    int updateById(Article article);

    /**
     * 根据ID删除文章
     *
     * @param id 文章ID
     * @return 影响行数，成功返回1
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 更新文章浏览量（自增1）
     *
     * @param id 文章ID
     * @return 影响行数，成功返回1
     */
    int updateViewCount(@Param("id") Integer id);
}

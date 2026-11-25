package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.PetDynamic;
import com.pet.mapper.PetDynamicMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 宠物动态业务逻辑层
 *
 * <p>提供宠物动态相关的业务操作，包括：</p>
 * <ul>
 *   <li>宠物动态分页查询（支持标题模糊搜索、按用户筛选）</li>
 *   <li>宠物动态的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class PetDynamicService {

    @Autowired
    private PetDynamicMapper petDynamicMapper;

    /**
     * 分页查询宠物动态列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @param title    标题（模糊查询，可为null）
     * @param userId   发布者用户ID（精确匹配，可为null）
     * @return 分页结果，包含宠物动态列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, String title, Integer userId) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<PetDynamic> list = petDynamicMapper.selectList(title, userId);
        // 封装分页信息
        PageInfo<PetDynamic> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询宠物动态详情
     *
     * @param id 动态ID
     * @return 动态信息，不存在返回null
     */
    public PetDynamic getById(Integer id) {
        return petDynamicMapper.selectById(id);
    }

    /**
     * 新增宠物动态
     *
     * @param dynamic 动态信息
     * @return 操作结果
     */
    public Result add(PetDynamic dynamic) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        dynamic.setCreatedAt(now);
        dynamic.setUpdatedAt(now);
        petDynamicMapper.insert(dynamic);
        return Result.success();
    }

    /**
     * 修改宠物动态
     *
     * @param dynamic 动态信息（id必填）
     * @return 操作结果
     */
    public Result update(PetDynamic dynamic) {
        dynamic.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        petDynamicMapper.updateById(dynamic);
        return Result.success();
    }

    /**
     * 根据ID删除宠物动态
     *
     * @param id 动态ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        petDynamicMapper.deleteById(id);
        return Result.success();
    }
}

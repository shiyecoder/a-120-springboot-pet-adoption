package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.LostPet;
import com.pet.mapper.LostPetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 寻宠启事业务逻辑层
 *
 * <p>提供寻宠启事相关的业务操作，包括：</p>
 * <ul>
 *   <li>寻宠启事分页查询（支持标题模糊搜索、状态筛选）</li>
 *   <li>寻宠启事的增删改查</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class LostPetService {

    @Autowired
    private LostPetMapper lostPetMapper;

    /**
     * 分页查询寻宠启事列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @param title    标题（模糊查询，可为null）
     * @param status   状态：0-寻找中 1-已找到（可为null）
     * @return 分页结果，包含寻宠启事列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, String title, Integer status) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<LostPet> list = lostPetMapper.selectList(title, status);
        // 封装分页信息
        PageInfo<LostPet> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询寻宠启事详情
     *
     * @param id 寻宠启事ID
     * @return 寻宠启事信息，不存在返回null
     */
    public LostPet getById(Integer id) {
        return lostPetMapper.selectById(id);
    }

    /**
     * 新增寻宠启事
     *
     * @param lostPet 寻宠启事信息
     * @return 操作结果
     */
    public Result add(LostPet lostPet) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        lostPet.setCreatedAt(now);
        lostPet.setUpdatedAt(now);
        lostPetMapper.insert(lostPet);
        return Result.success();
    }

    /**
     * 修改寻宠启事
     *
     * @param lostPet 寻宠启事信息（id必填）
     * @return 操作结果
     */
    public Result update(LostPet lostPet) {
        lostPet.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        lostPetMapper.updateById(lostPet);
        return Result.success();
    }

    /**
     * 根据ID删除寻宠启事
     *
     * @param id 寻宠启事ID
     * @return 操作结果
     */
    public Result delete(Integer id) {
        lostPetMapper.deleteById(id);
        return Result.success();
    }
}

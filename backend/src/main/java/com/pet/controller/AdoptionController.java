package com.pet.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Adoption;
import com.pet.entity.Pet;
import com.pet.mapper.AdoptionMapper;
import com.pet.mapper.PetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 领养管理控制器
 *
 * <p>提供领养申请相关的接口，包括：</p>
 * <ul>
 *   <li>领养记录列表查询（分页，支持多条件筛选）</li>
 *   <li>领养申请提交</li>
 *   <li>领养申请审核</li>
 *   <li>领养记录删除</li>
 *   <li>领养统计数据</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/adoption")
public class AdoptionController {

    @Autowired
    private AdoptionMapper adoptionMapper;

    @Autowired
    private PetMapper petMapper;

    /**
     * 分页查询领养记录列表
     * 支持按领养人ID、审核状态精确筛选，按宠物名称模糊搜索
     *
     * @param pageNum  当前页码，默认第1页
     * @param pageSize 每页条数，默认10条
     * @param userId   领养人ID（精确匹配，可选，用于普通用户查看自己的申请）
     * @param status   审核状态：0-待审核 1-已通过 2-已拒绝（可选）
     * @param petName  宠物名称（模糊查询，可选）
     * @return 分页结果
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) Integer userId,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String petName) {
        PageHelper.startPage(pageNum, pageSize);
        List<Adoption> list = adoptionMapper.selectList(userId, status, petName);
        PageInfo<Adoption> pageInfo = new PageInfo<>(list);
        PageResult pageResult = new PageResult(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询领养记录详情
     *
     * @param id 领养记录ID
     * @return 领养记录详情
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Adoption adoption = adoptionMapper.selectById(id);
        if (adoption == null) {
            return Result.error("领养记录不存在");
        }
        return Result.success(adoption);
    }

    /**
     * 提交领养申请
     * 校验用户是否已对该宠物发起过申请，避免重复申请
     *
     * @param adoption 领养申请信息（userId、petId、reason必填）
     * @return 操作结果
     */
    @PostMapping("/apply")
    public Result apply(@RequestBody Adoption adoption) {
        // 检查是否已存在该用户对该宠物的领养申请
        Adoption exist = adoptionMapper.selectByUserAndPet(adoption.getUserId(), adoption.getPetId());
        if (exist != null) {
            return Result.error("您已对该宠物提交过领养申请，请勿重复申请");
        }
        // 默认状态为待审核
        adoption.setStatus(0);
        adoptionMapper.insert(adoption);
        return Result.success();
    }

    /**
     * 审核领养申请
     * 管理员对领养申请进行审核（通过/拒绝）
     *
     * @param id            领养记录ID
     * @param status        审核状态：1-通过 2-拒绝
     * @param reviewComment 审核备注
     * @param reviewerId    审核人ID
     * @return 操作结果
     */
    @PutMapping("/review")
    public Result review(@RequestParam Integer id,
                         @RequestParam Integer status,
                         @RequestParam(required = false) String reviewComment,
                         @RequestParam(required = false) Integer reviewerId) {
        Adoption adoption = new Adoption();
        adoption.setId(id);
        adoption.setStatus(status);
        adoption.setReviewComment(reviewComment);
        adoption.setReviewerId(reviewerId);
        adoption.setReviewTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        adoptionMapper.updateById(adoption);
        // 审核通过时，更新宠物的领养状态为已领养(2)
        if (status != null && status == 1) {
            Adoption adoptionFull = adoptionMapper.selectById(id);
            if (adoptionFull != null && adoptionFull.getPetId() != null) {
                Pet pet = new Pet();
                pet.setId(adoptionFull.getPetId());
                pet.setAdoptStatus(2);
                petMapper.updateById(pet);
            }
        }
        return Result.success();
    }

    /**
     * 根据ID删除领养记录
     *
     * @param id 领养记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        adoptionMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 获取领养统计数据
     * 包括领养总数、各审核状态数量、近6个月领养趋势
     *
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        // 领养记录总数
        stats.put("total", adoptionMapper.countTotal());
        // 按审核状态统计
        stats.put("pending", adoptionMapper.countByStatus(0));
        stats.put("approved", adoptionMapper.countByStatus(1));
        stats.put("rejected", adoptionMapper.countByStatus(2));
        // 近6个月领养趋势
        LocalDate now = LocalDate.now();
        String endMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String startMonth = now.minusMonths(5).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        stats.put("monthlyTrend", adoptionMapper.countByMonthRange(startMonth, endMonth));
        return Result.success(stats);
    }
}

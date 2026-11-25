package com.pet.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pet.common.PageResult;
import com.pet.common.Result;
import com.pet.entity.Adoption;
import com.pet.entity.Pet;
import com.pet.mapper.AdoptionMapper;
import com.pet.mapper.PetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 领养业务逻辑层
 *
 * <p>提供领养申请相关的业务操作，包括：</p>
 * <ul>
 *   <li>领养记录分页查询（支持按用户、状态、宠物名称筛选）</li>
 *   <li>提交领养申请（防重复申请校验）</li>
 *   <li>审核领养申请（通过后自动更新宠物领养状态）</li>
 *   <li>领养统计（总数、按状态、月度趋势）</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class AdoptionService {

    @Autowired
    private AdoptionMapper adoptionMapper;

    @Autowired
    private PetMapper petMapper;

    /**
     * 分页查询领养记录列表
     *
     * @param pageNum  当前页码
     * @param pageSize 每页显示条数
     * @param userId   领养人ID（可为null，管理员查看全部时传null）
     * @param status   审核状态：0-待审核 1-已通过 2-已拒绝（可为null）
     * @param petName  宠物名称（模糊查询，可为null）
     * @return 分页结果，包含领养记录列表和分页信息
     */
    public PageResult list(Integer pageNum, Integer pageSize, Integer userId, Integer status, String petName) {
        // 使用PageHelper设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行条件查询
        List<Adoption> list = adoptionMapper.selectList(userId, status, petName);
        // 封装分页信息
        PageInfo<Adoption> pageInfo = new PageInfo<>(list);
        PageResult result = new PageResult();
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getList());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }

    /**
     * 根据ID查询领养记录详情
     *
     * @param id 领养记录ID
     * @return 领养记录信息，不存在返回null
     */
    public Adoption getById(Integer id) {
        return adoptionMapper.selectById(id);
    }

    /**
     * 提交领养申请
     * 校验用户是否已对同一宠物发起过申请，避免重复申请
     *
     * @param adoption 领养申请信息（userId、petId、reason必填）
     * @return 操作结果
     */
    public Result apply(Adoption adoption) {
        // 检查用户是否已对同一宠物发起过领养申请
        Adoption existAdoption = adoptionMapper.selectByUserAndPet(adoption.getUserId(), adoption.getPetId());
        if (existAdoption != null) {
            return Result.error("您已对该宠物提交过领养申请，请勿重复申请");
        }
        // 设置默认状态为待审核，设置创建时间
        adoption.setStatus(0);
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        adoption.setCreatedAt(now);
        adoption.setUpdatedAt(now);
        adoptionMapper.insert(adoption);
        return Result.success();
    }

    /**
     * 审核领养申请
     * 如果审核通过，自动将对应宠物的领养状态更新为已领养
     *
     * @param id            领养记录ID
     * @param status        审核结果：1-通过 2-拒绝
     * @param reviewComment 审核备注
     * @param reviewerId    审核人ID
     * @return 操作结果
     */
    @Transactional
    public Result review(Integer id, Integer status, String reviewComment, Integer reviewerId) {
        // 更新领养记录的审核状态和备注
        Adoption adoption = new Adoption();
        adoption.setId(id);
        adoption.setStatus(status);
        adoption.setReviewComment(reviewComment);
        adoption.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        adoptionMapper.updateById(adoption);

        // 如果审核通过，更新宠物领养状态为已领养（状态值为2）
        if (status == 1) {
            Adoption record = adoptionMapper.selectById(id);
            if (record != null) {
                Pet pet = new Pet();
                pet.setId(record.getPetId());
                pet.setAdoptStatus(2);
                pet.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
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
    public Result delete(Integer id) {
        adoptionMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 获取领养统计数据
     * 包括：总数、各审核状态数量、月度趋势
     *
     * @return 统计数据Map，包含以下字段：
     *         total - 领养记录总数
     *         pending - 待审核数量
     *         approved - 已通过数量
     *         rejected - 已拒绝数量
     *         monthlyTrend - 月度领养趋势（近6个月）
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        // 领养记录总数
        statistics.put("total", adoptionMapper.countTotal());
        // 按审核状态统计：0-待审核 1-已通过 2-已拒绝
        statistics.put("pending", adoptionMapper.countByStatus(0));
        statistics.put("approved", adoptionMapper.countByStatus(1));
        statistics.put("rejected", adoptionMapper.countByStatus(2));
        // 月度领养趋势（近6个月）
        LocalDateTime now = LocalDateTime.now();
        String endMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String startMonth = now.minusMonths(5).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        statistics.put("monthlyTrend", adoptionMapper.countByMonthRange(startMonth, endMonth));
        return statistics;
    }
}

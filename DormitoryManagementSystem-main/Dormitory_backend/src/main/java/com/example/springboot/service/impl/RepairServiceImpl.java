package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Repair;
import com.example.springboot.mapper.RepairMapper;
import com.example.springboot.service.RepairService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;


@Service
public class RepairServiceImpl extends ServiceImpl<RepairMapper, Repair> implements RepairService {

    /**
     * 注入DAO层对象
     */
    @Resource
    private RepairMapper repairMapper;

    /**
     * 添加订单
     */
    @Override
    public int addNewOrder(Repair repair) {
        // 如果状态为空，设置默认状态为'未处理'
        if (repair.getState() == null || repair.getState().isEmpty()) {
            repair.setState(Repair.State.UNFINISHED); // 默认状态为'未完成'(兼容数据库枚举)
        }
        int insert = repairMapper.insert(repair);
        return insert;
    }

    /**
     * 查找订单
     */
    @Override
    public Page find(Integer pageNum, Integer pageSize, String search) {
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        qw.like("title", search);
        Page orderPage = repairMapper.selectPage(page, qw);
        return orderPage;
    }

    @Override
    public Page individualFind(Integer pageNum, Integer pageSize, String search, String name) {
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        qw.like("title", search);
        qw.eq("repairer", name);
        // 排除已撤回的记录
        qw.ne("state", Repair.State.REVOKED);
        Page orderPage = repairMapper.selectPage(page, qw);
        return orderPage;
    }

    /**
     * 获取当前日期时间
     */
    private String getCurrentDateTime() {
        java.util.Date now = new java.util.Date();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(now);
    }
    
    /**
     * 更新订单（审批功能）
     */
    @Override
    public int updateNewOrder(Repair repair) {
        // 验证报修单是否存在
        Repair existingRepair = repairMapper.selectById(repair.getId());
        if (existingRepair == null) {
            throw new RuntimeException("报修单不存在");
        }
        
        // 检查状态，只有在'未完成'(待受理)或'未处理'状态下才能审批
        if (!Repair.State.UNFINISHED.equals(existingRepair.getState()) && 
            !Repair.State.PENDING.equals(existingRepair.getState()) &&
            !"未处理".equals(existingRepair.getState())) {
            throw new RuntimeException("只有待受理状态的报修单才能审批");
        }
        
        // 如果状态为'完成'，设置完成时间为当前时间
        if ("完成".equals(repair.getState())) {
            repair.setOrderFinishTime(this.getCurrentDateTime());
        } else if ("处理中".equals(repair.getState())) {
            // 如果状态为'处理中'，清除完成时间
            repair.setOrderFinishTime(null);
        }
        
        int i = repairMapper.updateById(repair);
        Assert.notNull(i, "保修单为空");
        return i;
    }

    /**
     * 删除订单
     */
    @Override
    public int deleteOrder(Integer id) {
        int i = repairMapper.deleteById(id);
        Assert.notNull(i, "保修单为空");
        return i;
    }

    /**
     * 首页顶部：报修统计
     */
    @Override
    public int showOrderNum() {
        QueryWrapper<Repair> qw = new QueryWrapper<>();
        int orderCount = Math.toIntExact(repairMapper.selectCount(qw));
        return orderCount;
    }

    @Override
    public int revokeRepair(Integer id, String repairer) {
        // 查询报修单是否存在以及是否为当前用户申请
        QueryWrapper<Repair> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", id);
        queryWrapper.eq("repairer", repairer);
        Repair repair = repairMapper.selectOne(queryWrapper);
        
        if (repair == null) {
            throw new RuntimeException("报修单不存在或您无权操作此报修单");
        }
        
        // 检查状态，只有在'未完成'(待受理)或'未处理'状态下才能撤回
        if (!Repair.State.UNFINISHED.equals(repair.getState()) && 
            !Repair.State.PENDING.equals(repair.getState()) &&
            !"未处理".equals(repair.getState())) {
            throw new RuntimeException("只有待受理状态的报修单才能撤回");
        }
        
        // 直接删除记录，而不是更新状态
        int result = repairMapper.deleteById(id);
        return result;
    }
}

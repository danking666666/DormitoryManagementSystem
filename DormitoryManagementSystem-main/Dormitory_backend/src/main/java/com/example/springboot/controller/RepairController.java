package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Repair;
import com.example.springboot.mapper.RepairMapper;
import com.example.springboot.service.RepairService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/repair")
public class RepairController {

    @Resource
    private RepairService repairService;
    
    @Resource
    private RepairMapper repairMapper;

    /**
     * 添加订单
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Repair repair) {
        int i = repairService.addNewOrder(repair);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    /**
     * 更新订单（审批功能）
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Repair repair) {
        // 验证报修单是否存在
        QueryWrapper<Repair> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", repair.getId());
        Repair existingRepair = repairMapper.selectOne(queryWrapper);
        
        if (existingRepair == null) {
            throw new RuntimeException("报修单不存在");
        }
        
        // 检查状态，只有在'未完成'(待受理)或'未处理'状态下才能审批
        if (!Repair.State.UNFINISHED.equals(existingRepair.getState()) && 
            !Repair.State.PENDING.equals(existingRepair.getState()) &&
            !"未处理".equals(existingRepair.getState())) {
            throw new RuntimeException("只有待受理状态的报修单才能审批");
        }
        
        // 执行更新操作
        int i = repairService.updateNewOrder(repair);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        int i = repairService.deleteOrder(id);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    /**
     * 查找订单
     */
    @GetMapping("/find")
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search) {
        Page page = repairService.find(pageNum, pageSize, search);
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 个人申报报修 分页查询
     */
    @GetMapping("/find/{name}")
    public Result<?> individualFind(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(defaultValue = "") String search,
                                    @PathVariable String name) {
        System.out.println(name);
        Page page = repairService.individualFind(pageNum, pageSize, search, name);
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 首页顶部：报修统计
     */
    @GetMapping("/orderNum")
    public Result<?> orderNum() {
        int num = repairService.showOrderNum();
        if (num >= 0) {
            return Result.success(num);
        } else {
            return Result.error("-1", "报修统计查询失败");
        }
    }

    /**
     * 删除报修申请（撤回功能）
     */
    @DeleteMapping("/revoke/{id}")
    public Result<?> revokeRepair(@PathVariable Integer id, @RequestParam String repairer) {
        try {
            // 验证报修单是否存在以及是否为当前用户申请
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
            
            // 执行删除操作
            int result = repairService.deleteOrder(id);
            if (result == 1) {
                return Result.success("撤回成功");
            } else {
                return Result.error("-1", "撤回失败");
            }
        } catch (RuntimeException e) {
            return Result.error("-1", e.getMessage());
        }
    }
}

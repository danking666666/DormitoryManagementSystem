package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.AdjustRoom;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.service.AdjustRoomService;
import com.example.springboot.service.DormRoomService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/adjustRoom")
public class AdjustRoomController {

    @Resource
    private AdjustRoomService adjustRoomService;

    @Resource
    private DormRoomService dormRoomService;


    /**
     * 添加订单
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody AdjustRoom adjustRoom) {
        try {
            int result = adjustRoomService.addApply(adjustRoom);
            if (result == 1) {
                return Result.success();
            } else {
                return Result.error("-1", "添加失败");
            }
        } catch (RuntimeException e) {
            return Result.error("-1", e.getMessage());
        }
    }


    /**
     * 更新订单（仅限管理员）
     */
    @PutMapping("/update/{state}")
    public Result<?> update(@RequestBody AdjustRoom adjustRoom, @PathVariable Boolean state) {
        // 从数据库获取申请的最新状态
        AdjustRoom existingApply = adjustRoomService.getById(adjustRoom.getId());
        if (existingApply == null) {
            return Result.error("-1", "申请不存在");
        }
        
        // 检查申请状态，只有未处理的申请才能被审批
        if (!"未处理".equals(existingApply.getState())) {
            return Result.error("-1", "无法直接更新已处理的申请");
        }
        
        // 管理员审批操作
        if (state) {
            // 检查性别与目标宿舍楼性别要求是否匹配
            DormRoom targetRoom = dormRoomService.getById(adjustRoom.getTowardsRoomId());
            if (targetRoom == null) {
                return Result.error("-1", "目标房间不存在");
            }
            
            if (!dormRoomService.checkGenderMatch(adjustRoom.getUsername(), targetRoom.getDormBuildId())) {
                return Result.error("-1", "性别与宿舍楼性别要求不匹配");
            }
            
            // 更新房间表信息
            int i = dormRoomService.adjustRoomUpdate(adjustRoom);
            if (i == -1) {
                return Result.error("-1", "重复操作");
            } else if (i == -3) {
                return Result.error("-1", "目标房间不存在");
            } else if (i == -4) {
                return Result.error("-1", "性别与宿舍楼性别要求不匹配");
            }
        }
        // 设置申请状态
        adjustRoom.setState(state ? "通过" : "驳回");
        // 设置完成时间
        adjustRoom.setFinishTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        //更新调宿表信息
        int i = adjustRoomService.updateApply(adjustRoom);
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
        int i = adjustRoomService.deleteAdjustment(id);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    /**
     * 撤回调宿申请
     */
    @PutMapping("/withdraw/{id}")
    public Result<?> withdraw(@PathVariable Integer id, @RequestBody AdjustRoom adjustRoom) {
        // 验证学号格式
        if (adjustRoom.getUsername() != null && !adjustRoom.getUsername().matches("^\\d{12}$")) {
            return Result.error("-1", "学号必须是12位数字");
        }
        
        // 验证申请是否属于当前用户
        AdjustRoom existingApply = adjustRoomService.getById(id);
        if (existingApply == null) {
            return Result.error("-1", "申请不存在");
        }
        
        // 检查当前用户是否是申请者
        if (!existingApply.getUsername().equals(adjustRoom.getUsername())) {
            return Result.error("-1", "无权限撤回他人申请");
        }
        
        // 检查申请状态，只有未处理的申请才能撤回
        if (!"未处理".equals(existingApply.getState())) {
            return Result.error("-1", "只有未处理的申请才能撤回");
        }
        
        // 删除申请
        adjustRoomService.removeById(id);
        return Result.success();
    }

    /**
     * 查找订单
     */
    @GetMapping("/find")
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search,
                              @RequestParam(defaultValue = "") String username) {
        Page page = adjustRoomService.find(pageNum, pageSize, search, username);
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }
}
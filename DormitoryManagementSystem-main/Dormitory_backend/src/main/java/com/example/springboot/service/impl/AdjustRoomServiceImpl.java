package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.AdjustRoom;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.mapper.AdjustRoomMapper;
import com.example.springboot.service.AdjustRoomService;
import com.example.springboot.service.DormRoomService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AdjustRoomServiceImpl extends ServiceImpl<AdjustRoomMapper, AdjustRoom> implements AdjustRoomService {


    @Resource
    private AdjustRoomMapper adjustRoomMapper;

    @Resource
    private DormRoomService dormRoomService;

    /**
     * 添加调宿申请
     */
    @Override
    public int addApply(AdjustRoom adjustRoom) {
        // 验证学号格式
        if (adjustRoom.getUsername() == null || !adjustRoom.getUsername().matches("^\\d{12}$")) {
            throw new RuntimeException("学号必须是12位数字");
        }
        
        // 设置默认状态为"未处理"
        if (adjustRoom.getState() == null || adjustRoom.getState().isEmpty()) {
            adjustRoom.setState("未处理");
        }
        
        // 检查该学生是否已有未处理的申请
        QueryWrapper<AdjustRoom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", adjustRoom.getUsername())
                  .eq("state", "未处理"); // 只有状态为"未处理"的申请才算未完成
        int existingCount = Math.toIntExact(adjustRoomMapper.selectCount(queryWrapper));
        
        if (existingCount > 0) {
            // 如果存在未处理的申请，不允许再次提交
            throw new RuntimeException("您已有未处理的调宿申请，请等待管理员处理后再提交新申请");
        }
        
        // 验证学生性别与目标宿舍楼性别是否匹配
        DormRoom targetRoom = dormRoomService.getById(adjustRoom.getTowardsRoomId());
        if (targetRoom == null) {
            throw new RuntimeException("目标房间不存在");
        }
        
        if (!dormRoomService.checkGenderMatch(adjustRoom.getUsername(), targetRoom.getDormBuildId())) {
            throw new RuntimeException("性别与目标宿舍楼性别要求不匹配，无法提交调宿申请");
        }
        
        int insert = adjustRoomMapper.insert(adjustRoom);
        return insert;
    }

    /**
     * 查找调宿申请
     */
    @Override
    public Page find(Integer pageNum, Integer pageSize, String search) {
        // 保留原始方法以供其他用途
        return find(pageNum, pageSize, search, "");
    }
    
    /**
     * 查找调宿申请（按用户名过滤）
     */
    @Override
    public Page find(Integer pageNum, Integer pageSize, String search, String username) {
        Page<AdjustRoom> page = new Page<>(pageNum, pageSize);
        QueryWrapper<AdjustRoom> qw = new QueryWrapper<>();
        qw.like("username", search);
        
        // 如果提供了用户名，只查询该用户的数据
        if (username != null && !username.isEmpty()) {
            qw.eq("username", username);
        }
        
        Page<AdjustRoom> orderPage = adjustRoomMapper.selectPage(page, qw);
        return orderPage;
    }

    /**
     * 删除调宿申请
     */
    @Override
    public int deleteAdjustment(Integer id) {
        int i = adjustRoomMapper.deleteById(id);
        return i;
    }


    /**
     * 更新调宿申请
     */
    @Override
    public int updateApply(AdjustRoom adjustRoom) {
        // 验证学号格式
        if (adjustRoom.getUsername() != null && !adjustRoom.getUsername().matches("^\\d{12}$")) {
            throw new RuntimeException("学号必须是12位数字");
        }
        
        int i = adjustRoomMapper.updateById(adjustRoom);
        return i;
    }
}
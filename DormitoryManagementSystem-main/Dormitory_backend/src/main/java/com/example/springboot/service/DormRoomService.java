package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.AdjustRoom;
import com.example.springboot.entity.DormRoom;


public interface DormRoomService extends IService<DormRoom> {
    //统计没有住满的宿舍数量
    public int notFullRoom();

    //新增房间
    int addNewRoom(DormRoom dormRoom);

    //查询房间
    Page find(Integer pageNum, Integer pageSize, String search);

    //更新房间信息
    int updateNewRoom(DormRoom dormRoom);

    //删除房间信息
    int deleteRoom(String dormRoomId);

    //删除床位上的学生信息
    int deleteBedInfo(String bedName, String dormRoomId, int calCurrentNum);

    //床位信息，查询该学生是否已有宿舍
    DormRoom judgeHadBed(String username);

    //主页 住宿人数
    Long selectHaveRoomStuNum();

    //获取每栋宿舍学生总人数
    Long getEachBuildingStuNum(String dormBuildId);

    //根据调宿申请 更新房间住宿信息
    int adjustRoomUpdate(AdjustRoom adjustRoom);

    // 检查该房间是否满了
    DormRoom checkRoomState(String dormRoomId);

    // 检查房间是否存在
    DormRoom checkRoomExist(String dormRoomId);

    // 检查床位是否有人
    DormRoom checkBedState(String dormRoomId, String bedNum);
    
    // 检查床位是否真正可用（排除被未处理调宿申请锁定的床位）
    boolean isBedTrulyAvailable(String dormRoomId, String bedNum);
    
    // 分页查询有空床位的房间
    Page findAvailableRooms(Integer pageNum, Integer pageSize);
    
    // 分页查询有空床位的房间（按性别筛选）
    Page findAvailableRoomsWithGender(Integer pageNum, Integer pageSize, String studentUsername);
    
    // 统计空床位总数
    int emptyBedCount();
    
    // 根据退宿申请更新房间住宿信息
    int leaveRoomUpdate(String username, String roomId, String bedId);
    
    // 批量新生入住分配床位
    int batchNewStudentAdmission(String college, Integer admissionYear);
    
    // 检查学生性别与宿舍楼性别是否匹配
    boolean checkGenderMatch(String studentUsername, String dormBuildId);
    
    // 按楼栋批量新生入住分配床位
    int batchNewStudentAdmissionByBuilding(java.util.List<String> studentUsernames, String buildingId);
}
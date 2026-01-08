package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.common.JudgeBedName;
import com.example.springboot.entity.AdjustRoom;
import com.example.springboot.entity.DormBuild;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.entity.Student;
import com.example.springboot.mapper.DormRoomMapper;
import com.example.springboot.service.DormRoomService;
import com.example.springboot.service.StudentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.List;

import static com.example.springboot.common.CalPeopleNum.calNum;


@Service
public class DormRoomImpl extends ServiceImpl<DormRoomMapper, DormRoom> implements DormRoomService {

    @Resource
    private DormRoomMapper dormRoomMapper;

    @Resource
    private StudentService studentService;
    
    @Resource
    private com.example.springboot.mapper.DormBuildMapper dormBuildMapper;
    
    @Resource
    private com.example.springboot.mapper.AdjustRoomMapper adjustRoomMapper;

    /**
     * 首页顶部：空宿舍统计
     */
    @Override
    public int notFullRoom() {
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.lt("current_capacity", 4);
        int notFullRoomNum = Math.toIntExact(dormRoomMapper.selectCount(qw));
        return notFullRoomNum;
    }

    /**
     * 添加房间
     */
    @Override
    public int addNewRoom(DormRoom dormRoom) {
        int insert = dormRoomMapper.insert(dormRoom);
        return insert;
    }

    /**
     * 查找房间
     */
    @Override
    public Page find(Integer pageNum, Integer pageSize, String search) {
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.like("Dormroom_id", search);
        Page roomPage = dormRoomMapper.selectPage(page, qw);
        return roomPage;
    }

    /**
     * 更新房间
     */
    @Override
    public int updateNewRoom(DormRoom dormRoom) {
        int i = dormRoomMapper.updateById(dormRoom);
        return i;
    }

    /**
     * 删除房间
     */
    @Override
    public int deleteRoom(String dormRoomId) {
        int i = dormRoomMapper.deleteById(dormRoomId);
        return i;
    }

    /**
     * 删除床位上的学生信息
     */
    @Override
    public int deleteBedInfo(String bedName, String dormRoomId, int calCurrentNum) {
        // 先查询房间当前状态
        DormRoom currentRoom = dormRoomMapper.selectById(dormRoomId);
        if (currentRoom == null) {
            return 0;
        }
        
        UpdateWrapper updateWrapper = new UpdateWrapper();
        updateWrapper.eq("dormroom_id", dormRoomId);
        updateWrapper.set(bedName, null);
        
        // 实时计算当前床位数量，减去被删除的床位
        int newCapacity = Math.max(0, calNum(currentRoom) - 1);
        updateWrapper.set("current_capacity", newCapacity);
        
        int update = dormRoomMapper.update(null, updateWrapper);
        return update;

    }

    /**
     * 床位信息，查询该学生是否已由床位
     */
    @Override
    public DormRoom judgeHadBed(String username) {
        QueryWrapper qw = new QueryWrapper();
        qw.eq("first_bed", username);
        qw.or();
        qw.eq("second_bed", username);
        qw.or();
        qw.eq("third_bed", username);
        qw.or();
        qw.eq("fourth_bed", username);
        DormRoom dormRoom = dormRoomMapper.selectOne(qw);
        return dormRoom;
    }

    /**
     * 主页 住宿人数
     */
    @Override
    public Long selectHaveRoomStuNum() {
        QueryWrapper<DormRoom> qw1 = new QueryWrapper<>();
        qw1.isNotNull("first_bed");
        Long first_bed = dormRoomMapper.selectCount(qw1);

        QueryWrapper<DormRoom> qw2 = new QueryWrapper<>();
        qw2.isNotNull("second_bed");
        Long second_bed = dormRoomMapper.selectCount(qw2);

        QueryWrapper<DormRoom> qw3 = new QueryWrapper<>();
        qw3.isNotNull("third_bed");
        Long third_bed = dormRoomMapper.selectCount(qw3);

        QueryWrapper<DormRoom> qw4 = new QueryWrapper<>();
        qw4.isNotNull("fourth_bed");
        Long fourth_bed = dormRoomMapper.selectCount(qw4);

        Long count = first_bed + second_bed + third_bed + fourth_bed;
        return count;
    }

    /**
     * 获取每栋宿舍学生总人数
     */
    @Override
    public Long getEachBuildingStuNum(String dormBuildId) {

        QueryWrapper<DormRoom> qw1 = new QueryWrapper<>();
        qw1.eq("dormbuild_id", dormBuildId);
        qw1.isNotNull("first_bed");
        Long first_bed = dormRoomMapper.selectCount(qw1);

        QueryWrapper<DormRoom> qw2 = new QueryWrapper<>();
        qw2.eq("dormbuild_id", dormBuildId);
        qw2.isNotNull("second_bed");
        Long second_bed = dormRoomMapper.selectCount(qw2);

        QueryWrapper<DormRoom> qw3 = new QueryWrapper<>();
        qw3.eq("dormbuild_id", dormBuildId);
        qw3.isNotNull("third_bed");
        Long third_bed = dormRoomMapper.selectCount(qw3);

        QueryWrapper<DormRoom> qw4 = new QueryWrapper<>();
        qw4.eq("dormbuild_id", dormBuildId);
        qw4.isNotNull("fourth_bed");
        Long fourth_bed = dormRoomMapper.selectCount(qw4);

        Long count = first_bed + second_bed + third_bed + fourth_bed;

        return count;
    }

    /**
     * 根据调宿申请表对房间表内的学生床位进行调整
     */
    @Override
    public int adjustRoomUpdate(AdjustRoom adjustRoom) {
        //调宿人
        String username = adjustRoom.getUsername();
        //当前房间号
        String currentRoomId = adjustRoom.getCurrentRoomId();
        //当前床位名称
        String currentBedName = JudgeBedName.getBedName(Integer.parseInt(adjustRoom.getCurrentBedId()));
        //目标房间号
        String towardsRoomId = adjustRoom.getTowardsRoomId();
        //目标目标房间号
        String towardsBedName = JudgeBedName.getBedName(Integer.parseInt(adjustRoom.getTowardsBedId()));
        
        // 检查目标房间是否符合性别要求
        DormRoom targetRoom = dormRoomMapper.selectById(towardsRoomId);
        if (targetRoom == null) {
            return -3; // 目标房间不存在
        }
        
        // 检查性别匹配
        if (!checkGenderMatch(username, targetRoom.getDormBuildId())) {
            return -4; // 性别不匹配
        }
        
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", currentRoomId);
        qw.isNotNull(currentBedName);
        DormRoom dormRoom1 = dormRoomMapper.selectOne(qw);
        if (dormRoom1 == null) {
            return -2;
        }
        
        // 获取当前房间的实时状态并计算容量
        DormRoom currentRoom = dormRoomMapper.selectById(currentRoomId);
        if (currentRoom == null) {
            return -2;
        }
        
        UpdateWrapper uw1 = new UpdateWrapper();
        uw1.eq("dormroom_id", currentRoomId);
        uw1.set(currentBedName, null);
        // 实时计算新容量，减去被移除的床位
        int newCurrentCapacity = Math.max(0, calNum(currentRoom) - 1);
        uw1.set("current_capacity", newCurrentCapacity);
        int result1 = dormRoomMapper.update(null, uw1);
        
        if (result1 == 1) {
            // 获取目标房间的实时状态并计算容量
            DormRoom targetRoomState = dormRoomMapper.selectById(towardsRoomId);
            if (targetRoomState == null) {
                return -3;
            }
            
            UpdateWrapper uw2 = new UpdateWrapper();
            uw2.eq("dormroom_id", towardsRoomId);
            uw2.set(towardsBedName, username);
            // 实时计算新容量，加上新增的床位
            int newTargetCapacity = Math.min(4, calNum(targetRoomState) + 1);
            uw2.set("current_capacity", newTargetCapacity);
            int result2 = dormRoomMapper.update(null, uw2);
            return result2;
        }
        return -1;
    }


    /**
     * 检查该房间是否满了
     */
    @Override
    public DormRoom checkRoomState(String dormRoomId) {
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", dormRoomId);
        qw.lt("current_capacity", 4);
        DormRoom dormRoom = dormRoomMapper.selectOne(qw);
        return dormRoom;
    }

    /**
     * 检查该房间是否存在
     */
    @Override
    public DormRoom checkRoomExist(String dormRoomId) {
        DormRoom dormRoom = dormRoomMapper.selectById(dormRoomId);
        return dormRoom;
    }


    /**
     * 检查床位是否有人
     */
    @Override
    public DormRoom checkBedState(String dormRoomId, String bedNum) {
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", dormRoomId);
        qw.isNull(JudgeBedName.getBedName(Integer.parseInt(bedNum)));
        DormRoom dormRoom = dormRoomMapper.selectOne(qw);
        return dormRoom;
    }

    /**
     * 检查床位是否真正可用（排除被未处理调宿申请锁定的床位）
     */
    @Override
    public boolean isBedTrulyAvailable(String dormRoomId, String bedNum) {
        // 首先检查床位是否有人
        DormRoom room = checkBedState(dormRoomId, bedNum);
        if (room == null) {
            // 床位已有人占用
            return false;
        }
        
        // 检查是否有未处理的调宿申请锁定了这个床位
        // 检查是否有未处理的申请将此床位作为目标床位
        QueryWrapper<AdjustRoom> adjustQueryWrapper = new QueryWrapper<>();
        adjustQueryWrapper.eq("towardsroom_id", dormRoomId)
                         .eq("towardsbed_id", bedNum)
                         .eq("state", "未处理");
        int pendingCount = Math.toIntExact(adjustRoomMapper.selectCount(adjustQueryWrapper));
        
        if (pendingCount > 0) {
            // 有未处理的申请锁定了这个床位
            return false;
        }
        
        // 检查是否有未处理的申请将此床位作为当前床位（当前床位不能被其他人申请）
        adjustQueryWrapper = new QueryWrapper<>();
        adjustQueryWrapper.eq("currentroom_id", dormRoomId)
                         .eq("currentbed_id", bedNum)
                         .eq("state", "未处理");
        pendingCount = Math.toIntExact(adjustRoomMapper.selectCount(adjustQueryWrapper));
        
        return pendingCount == 0; // 如果没有未处理的申请锁定这个床位，则可用
    }

    /**
     * 分页查询有空床位的房间
     */
    @Override
    public Page findAvailableRooms(Integer pageNum, Integer pageSize) {
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.lt("current_capacity", 4); // 小于4表示有空床位
        Page availableRoomsPage = dormRoomMapper.selectPage(page, qw);
        return availableRoomsPage;
    }
    
    /**
     * 分页查询有空床位的房间（按性别筛选）
     */
    @Override
    public Page findAvailableRoomsWithGender(Integer pageNum, Integer pageSize, String studentUsername) {
        // 获取学生性别
        Student student = studentService.stuInfo(studentUsername);
        if (student == null) {
            return new Page<>(); // 学生不存在，返回空页
        }
        String studentGender = student.getGender();
        
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        qw.lt("current_capacity", 4); // 小于4表示有空床位
        
        // 获取匹配学生性别的宿舍楼ID列表
        QueryWrapper<DormBuild> buildQueryWrapper = new QueryWrapper<>();
        buildQueryWrapper.like("dormbuild_detail", studentGender + "宿舍");
        List<DormBuild> matchingBuilds = dormBuildMapper.selectList(buildQueryWrapper);
        List<String> buildingIds = matchingBuilds.stream().map(build -> build.getDormBuildId()).collect(java.util.stream.Collectors.toList());
        
        if (!buildingIds.isEmpty()) {
            qw.in("dormbuild_id", buildingIds);
        }
        
        Page availableRoomsPage = dormRoomMapper.selectPage(page, qw);
        return availableRoomsPage;
    }

    /**
     * 统计空床位总数
     */
    @Override
    public int emptyBedCount() {
        QueryWrapper<DormRoom> qw = new QueryWrapper<>();
        // 获取所有房间
        List<DormRoom> allRooms = dormRoomMapper.selectList(qw);
        int totalBeds = allRooms.size() * 4; // 每个房间4个床位
        int occupiedBeds = 0;
        
        for (DormRoom room : allRooms) {
            occupiedBeds += room.getCurrentCapacity();
        }
        
        return totalBeds - occupiedBeds;
    }
    
    /**
     * 根据退宿申请对房间表内的学生床位进行移除
     */
    @Override
    public int leaveRoomUpdate(String username, String roomId, String bedId) {
        // 床位名称
        String bedName = com.example.springboot.common.JudgeBedName.getBedName(Integer.parseInt(bedId));
        
        QueryWrapper qw = new QueryWrapper();
        qw.eq("dormroom_id", roomId);
        qw.isNotNull(bedName);
        DormRoom dormRoom = dormRoomMapper.selectOne(qw);
        
        if (dormRoom == null) {
            return -2;
        }
        
        // 获取房间的实时状态并计算容量
        DormRoom currentRoom = dormRoomMapper.selectById(roomId);
        if (currentRoom == null) {
            return -2;
        }
        
        UpdateWrapper uw = new UpdateWrapper();
        uw.eq("dormroom_id", roomId);
        uw.set(bedName, null);
        // 实时计算新容量，减去被移除的床位
        int newCapacity = Math.max(0, calNum(currentRoom) - 1);
        uw.set("current_capacity", newCapacity);
        
        int result = dormRoomMapper.update(null, uw);
        
        // 如果房间床位更新成功，删除学生信息
        if (result == 1) {
            // 删除学生信息
            studentService.deleteStudent(username);
        }
        
        return result;
    }
    
    /**
     * 批量新生入住分配床位
     * 按照学号顺序，依次分配给属于该学生学院楼栋的空床位，并确保性别匹配
     */
    @Override
    public int batchNewStudentAdmission(String college, Integer admissionYear) {
        try {
            // 1. 获取指定学院和入学年份的学生列表，按学号排序
            QueryWrapper<Student> studentQueryWrapper = new QueryWrapper<>();
            studentQueryWrapper.eq("college", college);
            if (admissionYear != null) {
                studentQueryWrapper.eq("admission_year", admissionYear);
            }
            // 按学号升序排列
            studentQueryWrapper.orderByAsc("username");
            List<Student> students = studentService.list(studentQueryWrapper);
            
            // 2. 获取所有对应性别的宿舍楼（不再按学院限制）
            QueryWrapper<DormBuild> buildQueryWrapper = new QueryWrapper<>();
            buildQueryWrapper.like("dormbuild_detail", college.contains("男") ? "男" : "女");
            List<DormBuild> dormBuilds = dormBuildMapper.selectList(buildQueryWrapper);
            
            List<String> buildingIds = dormBuilds.stream().map(build -> build.getDormBuildId()).collect(java.util.stream.Collectors.toList());
            
            if (buildingIds.isEmpty()) {
                System.out.println("未找到对应性别的宿舍楼");
                return -1; // 没有对应性别的宿舍楼
            }
            
            int assignedCount = 0;
            
            // 3. 遍历学生，为每个学生分配床位
            for (Student student : students) {
                // 检查学生是否已有床位
                if (judgeHadBed(student.getUsername()) != null) {
                    continue; // 学生已有床位，跳过
                }
                
                boolean assigned = false;
                
                // 根据学生性别筛选对应的宿舍楼
                String studentGender = student.getGender(); // 学生性别
                String requiredDetail = "男宿舍";
                if ("女".equals(studentGender)) {
                    requiredDetail = "女宿舍";
                }
                
                // 获取对应性别的有空床位的房间，按房间号排序
                QueryWrapper<DormRoom> roomQueryWrapper = new QueryWrapper<>();
                roomQueryWrapper.in("dormbuild_id", buildingIds);
                
                // 按性别筛选楼栋
                QueryWrapper<DormBuild> genderBuildQuery = new QueryWrapper<>();
                genderBuildQuery.in("dormbuild_id", buildingIds).eq("dormbuild_detail", requiredDetail);
                List<DormBuild> genderBuilds = dormBuildMapper.selectList(genderBuildQuery);
                
                List<String> genderBuildingIds = genderBuilds.stream().map(build -> build.getDormBuildId()).collect(java.util.stream.Collectors.toList());
                
                if (!genderBuildingIds.isEmpty()) {
                    roomQueryWrapper.in("dormbuild_id", genderBuildingIds);
                } else {
                    // 如果没有对应性别的宿舍楼，则跳过该学生
                    continue;
                }
                
                roomQueryWrapper.lt("current_capacity", 4); // 小于4表示有空床位
                roomQueryWrapper.orderByAsc("dormroom_id"); // 按房间号升序排列
                List<DormRoom> availableRooms = dormRoomMapper.selectList(roomQueryWrapper);
                
                // 遍历可用房间，尝试为学生分配床位
                for (DormRoom room : availableRooms) {
                    // 查询房间的实时状态，确保使用最新的数据
                    DormRoom realRoom = dormRoomMapper.selectById(room.getDormRoomId());
                    if (realRoom == null) {
                        continue; // 房间不存在，跳过
                    }
                    
                    // 尝试分配床位
                    if (realRoom.getFirstBed() == null) {
                        realRoom.setFirstBed(student.getUsername());
                        assigned = true;
                    } else if (realRoom.getSecondBed() == null) {
                        realRoom.setSecondBed(student.getUsername());
                        assigned = true;
                    } else if (realRoom.getThirdBed() == null) {
                        realRoom.setThirdBed(student.getUsername());
                        assigned = true;
                    } else if (realRoom.getFourthBed() == null) {
                        realRoom.setFourthBed(student.getUsername());
                        assigned = true;
                    }
                    
                    if (assigned) {
                        // 使用实时计算的床位数量更新容量
                        int newCapacity = Math.min(4, calNum(realRoom));
                        realRoom.setCurrentCapacity(newCapacity);
                        dormRoomMapper.updateById(realRoom);
                        assignedCount++;
                        break; // 为该学生分配成功，跳出房间循环
                    }
                }
            }
            
            return assignedCount; // 返回成功分配床位的学生数量
        } catch (Exception e) {
            System.out.println("批量新生入住分配发生错误: " + e.getMessage());
            e.printStackTrace();
            return -2; // 分配过程发生错误
        }
    }
    
    @Override
    public boolean checkGenderMatch(String studentUsername, String dormBuildId) {
        // 获取学生性别
        Student student = studentService.stuInfo(studentUsername);
        if (student == null) {
            return false; // 学生不存在
        }
        String studentGender = student.getGender();
        
        // 获取宿舍楼性别要求
        QueryWrapper<DormBuild> buildQueryWrapper = new QueryWrapper<>();
        buildQueryWrapper.eq("dormbuild_id", dormBuildId);
        DormBuild dormBuild = dormBuildMapper.selectOne(buildQueryWrapper);
        if (dormBuild == null) {
            return false; // 宿舍楼不存在
        }
        String buildingDetail = dormBuild.getDormBuildDetail();
        String requiredGender = buildingDetail.contains("男") ? "男" : "女";
        
        // 比较性别是否匹配
        return studentGender != null && studentGender.equals(requiredGender);
    }
    
    @Override
    public int batchNewStudentAdmissionByBuilding(java.util.List<String> studentUsernames, String buildingId) {
        try {
            // 1. 获取指定学号的学生列表
            java.util.List<Student> students = new java.util.ArrayList<>();
            for (String username : studentUsernames) {
                Student student = studentService.getById(username);
                if (student != null) {
                    students.add(student);
                }
            }
            
            // 2. 获取指定的宿舍楼信息
            DormBuild dormBuild = dormBuildMapper.selectById(buildingId);
            if (dormBuild == null) {
                System.out.println("宿舍楼不存在: " + buildingId);
                return -1; // 宿舍楼不存在
            }
            
            int assignedCount = 0;
            
            // 3. 遍历学生，为每个学生分配床位
            for (Student student : students) {
                // 检查学生是否已有床位
                if (judgeHadBed(student.getUsername()) != null) {
                    continue; // 学生已有床位，跳过
                }
                
                // 检查学生性别是否与楼栋性别要求匹配
                if (!checkGenderMatch(student.getUsername(), buildingId)) {
                    System.out.println("学生性别与楼栋性别要求不匹配: " + student.getUsername() + " - " + dormBuild.getDormBuildDetail());
                    continue; // 性别不匹配，跳过该学生
                }
                
                boolean assigned = false;
                
                // 获取该楼栋有空床位的房间，按房间号排序
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DormRoom> roomQueryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
                roomQueryWrapper.eq("dormbuild_id", buildingId);
                roomQueryWrapper.lt("current_capacity", 4); // 小于4表示有空床位
                roomQueryWrapper.orderByAsc("dormroom_id"); // 按房间号升序排列
                java.util.List<DormRoom> availableRooms = dormRoomMapper.selectList(roomQueryWrapper);
                
                // 遍历可用房间，尝试为学生分配床位
                for (DormRoom room : availableRooms) {
                    // 查询房间的实时状态，确保使用最新的数据
                    DormRoom realRoom = dormRoomMapper.selectById(room.getDormRoomId());
                    if (realRoom == null) {
                        continue; // 房间不存在，跳过
                    }
                    
                    // 尝试分配床位
                    if (realRoom.getFirstBed() == null) {
                        realRoom.setFirstBed(student.getUsername());
                        assigned = true;
                    } else if (realRoom.getSecondBed() == null) {
                        realRoom.setSecondBed(student.getUsername());
                        assigned = true;
                    } else if (realRoom.getThirdBed() == null) {
                        realRoom.setThirdBed(student.getUsername());
                        assigned = true;
                    } else if (realRoom.getFourthBed() == null) {
                        realRoom.setFourthBed(student.getUsername());
                        assigned = true;
                    }
                    
                    if (assigned) {
                        // 使用实时计算的床位数量更新容量
                        int newCapacity = Math.min(4, calNum(realRoom));
                        realRoom.setCurrentCapacity(newCapacity);
                        dormRoomMapper.updateById(realRoom);
                        assignedCount++;
                        break; // 为该学生分配成功，跳出房间循环
                    }
                }
            }
            
            return assignedCount; // 返回成功分配床位的学生数量
        } catch (Exception e) {
            System.out.println("按楼栋批量新生入住分配发生错误: " + e.getMessage());
            e.printStackTrace();
            return -2; // 分配过程发生错误
        }
    }
}

package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.entity.Student;
import com.example.springboot.service.BatchLeaveRoomService;
import com.example.springboot.service.DormRoomService;
import com.example.springboot.service.StudentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

import static com.example.springboot.common.CalPeopleNum.calNum;

@Service
public class BatchLeaveRoomServiceImpl implements BatchLeaveRoomService {

    @Resource
    private DormRoomService dormRoomService;

    @Resource
    private StudentService studentService;
    
    @Resource
    private com.example.springboot.mapper.DormRoomMapper dormRoomMapper;

    /**
     * 批量按年份退宿（不记录申请）
     */
    @Override
    public int batchLeaveByYear(Integer admissionYear) {
        // 获取指定入学年份的所有学生
        QueryWrapper<Student> studentQw = new QueryWrapper<>();
        studentQw.eq("admission_year", admissionYear);
        List<Student> students = studentService.list(studentQw);

        int processedCount = 0;

        for (Student student : students) {
            // 查找该学生当前所在的宿舍
            DormRoom currentRoom = dormRoomService.judgeHadBed(student.getUsername());
            if (currentRoom != null) {
                // 查询房间的实时状态，确保使用最新的数据
                DormRoom realRoom = dormRoomMapper.selectById(currentRoom.getDormRoomId());
                if (realRoom == null) {
                    continue; // 房间不存在，跳过
                }
                
                // 确定床位号并清空
                if (realRoom.getFirstBed() != null && realRoom.getFirstBed().equals(student.getUsername())) {
                    realRoom.setFirstBed(null);
                } else if (realRoom.getSecondBed() != null && realRoom.getSecondBed().equals(student.getUsername())) {
                    realRoom.setSecondBed(null);
                } else if (realRoom.getThirdBed() != null && realRoom.getThirdBed().equals(student.getUsername())) {
                    realRoom.setThirdBed(null);
                } else if (realRoom.getFourthBed() != null && realRoom.getFourthBed().equals(student.getUsername())) {
                    realRoom.setFourthBed(null);
                }
                
                // 使用实时计算的床位数量更新容量
                int newCapacity = Math.max(0, calNum(realRoom));
                realRoom.setCurrentCapacity(newCapacity);
                dormRoomService.updateById(realRoom);
                
                // 删除学生信息
                studentService.deleteStudent(student.getUsername());
                
                processedCount++;
            }
        }

        return processedCount;
    }
    
    /**
     * 批量按年份和学院退宿（不记录申请）
     */
    @Override
    public int batchLeaveByYearAndCollege(Integer admissionYear, String college) {
        // 获取指定入学年份和学院的所有学生
        QueryWrapper<Student> studentQw = new QueryWrapper<>();
        studentQw.eq("admission_year", admissionYear);
        studentQw.eq("college", college);
        List<Student> students = studentService.list(studentQw);

        int processedCount = 0;

        for (Student student : students) {
            // 查找该学生当前所在的宿舍
            DormRoom currentRoom = dormRoomService.judgeHadBed(student.getUsername());
            if (currentRoom != null) {
                // 查询房间的实时状态，确保使用最新的数据
                DormRoom realRoom = dormRoomMapper.selectById(currentRoom.getDormRoomId());
                if (realRoom == null) {
                    continue; // 房间不存在，跳过
                }
                
                // 确定床位号并清空
                if (realRoom.getFirstBed() != null && realRoom.getFirstBed().equals(student.getUsername())) {
                    realRoom.setFirstBed(null);
                } else if (realRoom.getSecondBed() != null && realRoom.getSecondBed().equals(student.getUsername())) {
                    realRoom.setSecondBed(null);
                } else if (realRoom.getThirdBed() != null && realRoom.getThirdBed().equals(student.getUsername())) {
                    realRoom.setThirdBed(null);
                } else if (realRoom.getFourthBed() != null && realRoom.getFourthBed().equals(student.getUsername())) {
                    realRoom.setFourthBed(null);
                }
                
                // 使用实时计算的床位数量更新容量
                int newCapacity = Math.max(0, calNum(realRoom));
                realRoom.setCurrentCapacity(newCapacity);
                dormRoomService.updateById(realRoom);
                
                // 删除学生信息
                studentService.deleteStudent(student.getUsername());
                
                processedCount++;
            }
        }

        return processedCount;
    }
    
    /**
     * 批量按年份和多个学院退宿（不记录申请）
     */
    @Override
    public int batchLeaveByYearAndColleges(Integer admissionYear, List<String> colleges) {
        // 获取指定入学年份和多个学院的所有学生
        QueryWrapper<Student> studentQw = new QueryWrapper<>();
        studentQw.eq("admission_year", admissionYear);
        studentQw.in("college", colleges);
        List<Student> students = studentService.list(studentQw);

        int processedCount = 0;

        for (Student student : students) {
            // 查找该学生当前所在的宿舍
            DormRoom currentRoom = dormRoomService.judgeHadBed(student.getUsername());
            if (currentRoom != null) {
                // 查询房间的实时状态，确保使用最新的数据
                DormRoom realRoom = dormRoomMapper.selectById(currentRoom.getDormRoomId());
                if (realRoom == null) {
                    continue; // 房间不存在，跳过
                }
                
                // 确定床位号并清空
                if (realRoom.getFirstBed() != null && realRoom.getFirstBed().equals(student.getUsername())) {
                    realRoom.setFirstBed(null);
                } else if (realRoom.getSecondBed() != null && realRoom.getSecondBed().equals(student.getUsername())) {
                    realRoom.setSecondBed(null);
                } else if (realRoom.getThirdBed() != null && realRoom.getThirdBed().equals(student.getUsername())) {
                    realRoom.setThirdBed(null);
                } else if (realRoom.getFourthBed() != null && realRoom.getFourthBed().equals(student.getUsername())) {
                    realRoom.setFourthBed(null);
                }
                
                // 使用实时计算的床位数量更新容量
                int newCapacity = Math.max(0, calNum(realRoom));
                realRoom.setCurrentCapacity(newCapacity);
                dormRoomService.updateById(realRoom);
                
                // 删除学生信息
                studentService.deleteStudent(student.getUsername());
                
                processedCount++;
            }
        }

        return processedCount;
    }
}
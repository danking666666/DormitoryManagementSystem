package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.common.PasswordValidator;
import com.example.springboot.entity.Student;
import com.example.springboot.mapper.StudentMapper;
import com.example.springboot.entity.DormRoom;
import com.example.springboot.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.List;

import java.util.List;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    /**
     * 注入DAO层对象
     */
    @Resource
    private StudentMapper studentMapper;

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 学生登陆
     */
    @Override
    public Student stuLogin(String username, String password) {
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.eq("username", username);
        qw.eq("password", password);
        Student student = studentMapper.selectOne(qw);
        if (student != null) {
            return student;
        } else {
            return null;
        }
    }

    /**
     * 学生新增
     */
    @Override
    public int addNewStudent(Student student) {
        // 验证用户名是否为12位数字
        if (student.getUsername() == null || !student.getUsername().matches("^\\d{12}$")) {
            throw new RuntimeException("用户名必须是12位数字");
        }
        
        // 验证密码长度
        if (student.getPassword() != null && !PasswordValidator.validatePasswordLength(student.getPassword())) {
            throw new RuntimeException(PasswordValidator.getPasswordLengthErrorMessage());
        }
        
        int insert = studentMapper.insert(student);
        return insert;
    }

    /**
     * 分页查询学生
     */
    @Override
    public Page find(Integer pageNum, Integer pageSize, String search) {
        return find(pageNum, pageSize, search, null, null);
    }

    @Override
    public Page find(Integer pageNum, Integer pageSize, String search, String sortField, String sortOrder) {
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.like("name", search);
        
        // 如果指定了排序字段，则按指定字段排序，否则使用默认排序
        if (sortField != null && !sortField.isEmpty() && sortOrder != null && !sortOrder.isEmpty()) {
            // 为确保同一学院的学生聚集在一起，总是先按学院排序
            qw.orderByAsc("college");
            
            // 然后按指定字段排序
            if ("admissionYear".equals(sortField) || "admission_year".equals(sortField)) {
                if ("desc".equalsIgnoreCase(sortOrder)) {
                    qw.orderByDesc("admission_year");
                } else {
                    qw.orderByAsc("admission_year");
                }
            } else if ("username".equals(sortField) || "name".equals(sortField) || "age".equals(sortField)) {
                if ("desc".equalsIgnoreCase(sortOrder)) {
                    qw.orderByDesc(sortField);
                } else {
                    qw.orderByAsc(sortField);
                }
            } else {
                // 默认按学号排序
                qw.orderByAsc("username");
            }
        } else {
            // 默认排序：先按入学年份降序，再按学号升序
            qw.orderByDesc("admission_year").orderByAsc("username");
        }
        
        Page studentPage = studentMapper.selectPage(page, qw);
        return studentPage;
    }

    /**
     * 更新学生信息
     */
    @Override
    public int updateNewStudent(Student student) {
        // 验证用户名是否为12位数字
        if (student.getUsername() != null && !student.getUsername().matches("^\\d{12}$")) {
            throw new RuntimeException("用户名必须是12位数字");
        }
        
        // 验证密码长度
        if (student.getPassword() != null && !PasswordValidator.validatePasswordLength(student.getPassword())) {
            throw new RuntimeException(PasswordValidator.getPasswordLengthErrorMessage());
        }
        
        int i = studentMapper.updateById(student);
        return i;
    }

    /**
     * 删除学生信息
     */
    @Override
    public int deleteStudent(String username) {
        // 获取DormRoomService实例（避免循环依赖）
        com.example.springboot.service.DormRoomService dormRoomService = 
            applicationContext.getBean(com.example.springboot.service.DormRoomService.class);
        
        // 首先查找该学生是否占用床位
        DormRoom dormRoom = dormRoomService.judgeHadBed(username);
        if (dormRoom != null) {
            // 释放该学生占用的床位
            String bedName = null;
            if (username.equals(dormRoom.getFirstBed())) {
                bedName = "first_bed";
            } else if (username.equals(dormRoom.getSecondBed())) {
                bedName = "second_bed";
            } else if (username.equals(dormRoom.getThirdBed())) {
                bedName = "third_bed";
            } else if (username.equals(dormRoom.getFourthBed())) {
                bedName = "fourth_bed";
            }
            
            if (bedName != null) {
                // 计算新的容量
                int newCapacity = Math.max(0, dormRoom.getCurrentCapacity() - 1);
                // 释放床位
                dormRoomService.deleteBedInfo(bedName, dormRoom.getDormRoomId().toString(), newCapacity);
            }
        }
        
        int i = studentMapper.deleteById(username);
        return i;
    }


    /**
     * 主页顶部：学生统计
     */
    @Override
    public int stuNum() {
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.isNotNull("username");
        int stuNum = Math.toIntExact(studentMapper.selectCount(qw));
        return stuNum;
    }

    /**
     * 床位信息，查询该学生信息
     */
    @Override
    public Student stuInfo(String username) {
        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.eq("username", username);
        Student student = studentMapper.selectOne(qw);
        return student;
    }
    
    /**
     * 批量导入学生信息
     */
    @Override
    public int batchImportStudents(List<Student> students) {
        int successCount = 0;
        for (Student student : students) {
            try {
                // 检查学生是否已存在
                Student existingStudent = studentMapper.selectById(student.getUsername());
                if (existingStudent != null) {
                    // 如果学生已存在，则跳过
                    continue;
                }
                // 设置默认密码
                if (student.getPassword() == null || student.getPassword().isEmpty()) {
                    student.setPassword("123456"); // 默认密码
                } else {
                    // 验证密码长度
                    if (!PasswordValidator.validatePasswordLength(student.getPassword())) {
                        System.err.println("跳过学生 " + student.getUsername() + ": " + PasswordValidator.getPasswordLengthErrorMessage());
                        continue; // 跳过当前学生，继续处理下一个
                    }
                }
                int result = studentMapper.insert(student);
                if (result > 0) {
                    successCount++;
                }
            } catch (Exception e) {
                // 记录错误但继续处理其他学生
                System.err.println("导入学生失败: " + student.getUsername() + ", 错误: " + e.getMessage());
            }
        }
        return successCount;
    }

    /**
     * 批量删除学生信息
     */
    @Override
    public int batchDeleteStudents(List<String> usernames) {
        int deleteCount = 0;
        
        // 获取DormRoomService实例（避免循环依赖）
        com.example.springboot.service.DormRoomService dormRoomService = 
            applicationContext.getBean(com.example.springboot.service.DormRoomService.class);
        
        // 先逐个处理床位释放
        for (String username : usernames) {
            // 查找该学生是否占用床位
            DormRoom dormRoom = dormRoomService.judgeHadBed(username);
            if (dormRoom != null) {
                // 释放该学生占用的床位
                String bedName = null;
                if (username.equals(dormRoom.getFirstBed())) {
                    bedName = "first_bed";
                } else if (username.equals(dormRoom.getSecondBed())) {
                    bedName = "second_bed";
                } else if (username.equals(dormRoom.getThirdBed())) {
                    bedName = "third_bed";
                } else if (username.equals(dormRoom.getFourthBed())) {
                    bedName = "fourth_bed";
                }
                
                if (bedName != null) {
                    // 计算新的容量
                    int newCapacity = Math.max(0, dormRoom.getCurrentCapacity() - 1);
                    // 释放床位
                    dormRoomService.deleteBedInfo(bedName, dormRoom.getDormRoomId(), newCapacity);
                }
            }
            
            // 删除学生信息
            int result = studentMapper.deleteById(username);
            if (result > 0) {
                deleteCount++;
            }
        }
        
        return deleteCount;
    }
}
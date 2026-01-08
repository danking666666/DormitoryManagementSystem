package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Student;
import com.example.springboot.entity.User;
import com.example.springboot.service.StudentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import java.util.List;

@RestController
@RequestMapping("/stu")
public class StudentController {

    @Resource
    private StudentService studentService;

    /**
     * 添加学生信息
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Student student) {
        int i = studentService.addNewStudent(student);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }

    }

    /**
     * 更新学生信息
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Student student, HttpSession session) {
        // 获取当前登录用户身份
        String identity = (String) session.getAttribute("Identity");
        
        // 如果不是管理员身份，且尝试更新入学年份字段，则移除该字段
        if (!"admin".equals(identity) && student.getAdmissionYear() != null) {
            // 查询数据库中该学生的原始信息
            Student originalStudent = studentService.getById(student.getUsername());
            if (originalStudent != null) {
                // 保持原始的入学年份信息，不允许非管理员修改此字段
                student.setAdmissionYear(originalStudent.getAdmissionYear());
            } else {
                // 如果找不到学生，设置为null以避免更新
                student.setAdmissionYear(null);
            }
        }
        
        int i = studentService.updateNewStudent(student);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    /**
     * 删除学生信息
     */
    @DeleteMapping("/delete/{username}")
    public Result<?> delete(@PathVariable String username) {
        int i = studentService.deleteStudent(username);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    /**
     * 查找学生信息
     */
    @GetMapping("/find")
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search,
                              @RequestParam(required = false) String sortField,
                              @RequestParam(required = false) String sortOrder) {
        Page page = studentService.find(pageNum, pageSize, search, sortField, sortOrder);
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 学生登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody User user, HttpSession session) {
        System.out.println(user.getUsername());
        System.out.println(user.getPassword());
        Object o = studentService.stuLogin(user.getUsername(), user.getPassword());
        if (o != null) {
            System.out.println(o);
            //存入session
            session.setAttribute("Identity", "stu");
            session.setAttribute("User", o);
            return Result.success(o);
        } else {
            return Result.error("-1", "用户名或密码错误");
        }
    }

    /**
     * 主页顶部：学生统计
     */
    @GetMapping("/stuNum")
    public Result<?> stuNum() {
        int num = studentService.stuNum();
        if (num > 0) {
            return Result.success(num);
        } else {
            return Result.error("-1", "查询失败");
        }
    }


    /**
     * 床位信息，查询是否存在该学生
     * 床位信息，查询床位上的学生信息
     */
    @GetMapping("/exist/{value}")
    public Result<?> exist(@PathVariable String value) {
        Student student = studentService.stuInfo(value);
        if (student != null) {
            return Result.success(student);
        } else {
            return Result.error("-1", "不存在该学生");
        }
    }
    
    /**
     * 批量导入学生信息
     */
    @PostMapping("/batchImport")
    public Result<?> batchImportStudents(@RequestBody List<Student> students) {
        int successCount = studentService.batchImportStudents(students);
        return Result.success(successCount);
    }

    /**
     * 批量删除学生信息
     */
    @DeleteMapping("/batchDelete")
    public Result<?> batchDelete(@RequestBody List<String> usernames) {
        int count = studentService.batchDeleteStudents(usernames);
        if (count > 0) {
            return Result.success(count);
        } else {
            return Result.error("-1", "批量删除失败");
        }
    }
}
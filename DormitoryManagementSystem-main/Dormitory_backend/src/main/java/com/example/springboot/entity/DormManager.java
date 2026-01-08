package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "dorm_manager")
public class DormManager {

    @TableId(value = "username")
    private String username;

    @TableField(value = "password")
    private String password;

    @TableField(value = "dormbuild_id")
    private String dormBuildId;

    @TableField(value = "name")
    private String name;

    @TableField(value = "gender")
    private String gender;

    @TableField(value = "age")
    private Integer age;

    @TableField(value = "phone_num")
    private String phoneNum;
}
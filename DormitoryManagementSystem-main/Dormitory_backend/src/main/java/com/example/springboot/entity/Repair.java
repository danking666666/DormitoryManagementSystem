package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报修单
 */
@Data
@AllArgsConstructor
@NoArgsConstructor

@TableName(value = "repair")
public class Repair {

    @TableId(value = "id" ,type = IdType.AUTO)
    private Integer id;
    @TableField("repairer")
    private String repairer;
    @TableField("dormbuild_id")
    private String dormBuildId;
    @TableField("dormroom_id")
    private String dormRoomId;
    @TableField("title")
    private String title;
    @TableField("content")
    private String content;
    @TableField("state")
    private String state;
    @TableField("order_buildtime")
    private String orderBuildTime;
    @TableField("order_finishtime")
    private String orderFinishTime;
    
    // 添加一个常量来定义各种状态
    public static class State {
        public static final String PENDING = "待受理";      // 待受理
        public static final String IN_PROGRESS = "处理中";   // 处理中
        public static final String COMPLETED = "已完成";    // 已完成
        public static final String REJECTED = "已驳回";     // 已驳回
        public static final String REVOKED = "已撤回";      // 已撤回
        // 保持原有状态值以兼容现有数据
        public static final String UNFINISHED = "未完成";
        public static final String FINISHED = "完成";
    }
}
/*
Java实体类,判断
 */


package com.example.springboot.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "adjust_room")
public class AdjustRoom {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @TableField(value = "username")
    private String username;
    @TableField(value = "name")
    private String name;
    @TableField(value = "currentroom_id")
    private String currentRoomId;
    @TableField(value = "currentbed_id")
    private String currentBedId;
    @TableField(value = "towardsroom_id")
    private String towardsRoomId;
    @TableField(value = "towardsbed_id")
    private String towardsBedId;
    @TableField("state")
    private String state;
    @TableField("apply_time")
    private String applyTime;
    @TableField("finish_time")
    private String finishTime;
}

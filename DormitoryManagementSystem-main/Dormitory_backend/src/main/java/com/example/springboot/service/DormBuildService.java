package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.DormBuild;

import java.util.List;


public interface DormBuildService extends IService<DormBuild> {

    //新增楼宇
    int addNewBuilding(DormBuild dormBuild);

    //查询楼宇
    Page find(Integer pageNum, Integer pageSize, String search);

    //更新楼宇信息
    int updateNewBuilding(DormBuild dormBuild);

    //删除楼宇信息
    int deleteBuilding(String id);

    List<DormBuild> getBuildingId();
    
    // 根据性别类型获取宿舍楼
    List<DormBuild> findByGenderType(String genderType);
    
    // 获取所有学院列表
    List<String> getColleges();
}

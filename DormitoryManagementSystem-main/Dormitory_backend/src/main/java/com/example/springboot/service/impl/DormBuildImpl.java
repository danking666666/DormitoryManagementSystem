package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.DormBuild;
import com.example.springboot.mapper.DormBuildMapper;
import com.example.springboot.service.DormBuildService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


@Service
public class DormBuildImpl extends ServiceImpl<DormBuildMapper, DormBuild> implements DormBuildService {


    /**
     * 注入DAO层对象
     */
    @Resource
    private DormBuildMapper dormBuildMapper;
    
    @Resource
    private com.example.springboot.mapper.StudentMapper studentMapper;

    /**
     * 楼宇添加
     */
    @Override
    public int addNewBuilding(DormBuild dormBuild) {
        int insert = dormBuildMapper.insert(dormBuild);
        return insert;
    }

    /**
     * 楼宇查找
     */
    @Override
    public Page find(Integer pageNum, Integer pageSize, String search) {
        Page page = new Page<>(pageNum, pageSize);
        QueryWrapper<DormBuild> qw = new QueryWrapper<>();
        qw.like("DormBuild_id", search);
        Page buildingPage = dormBuildMapper.selectPage(page, qw);
        return buildingPage;
    }

    /**
     * 楼宇信息更新
     */
    @Override
    public int updateNewBuilding(DormBuild dormBuild) {
        int i = dormBuildMapper.updateById(dormBuild);
        return i;
    }

    /**
     * 楼宇删除
     */
    @Override
    public int deleteBuilding(String id) {
        int i = dormBuildMapper.deleteById(id);
        return i;
    }

    /**
     * 首页 获取建筑名称
     */
    @Override
    public List<DormBuild> getBuildingId() {
        QueryWrapper<DormBuild> qw = new QueryWrapper<>();
        qw.select("dormbuild_id, dormbuild_name");
        List<DormBuild> dormBuilds = dormBuildMapper.selectList(qw);
        return dormBuilds;
    }
    
    @Override
    public List<DormBuild> findByGenderType(String genderType) {
        QueryWrapper<DormBuild> qw = new QueryWrapper<>();
        qw.like("dormbuild_detail", genderType);
        List<DormBuild> dormBuilds = dormBuildMapper.selectList(qw);
        return dormBuilds;
    }
    
    @Override
    public List<String> getColleges() {
        // 从学生表中获取所有学院列表
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.example.springboot.entity.Student> studentQw = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        studentQw.select("DISTINCT college");
        studentQw.isNotNull("college");
        List<com.example.springboot.entity.Student> students = studentMapper.selectList(studentQw);
        
        return students.stream()
                .map(com.example.springboot.entity.Student::getCollege)
                .filter(college -> college != null && !college.isEmpty())
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }
    
    // 修复：获取所有楼栋信息
    public List<DormBuild> findAll() {
        return dormBuildMapper.selectList(null);
    }

}

package com.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.DormBuild;
import com.example.springboot.service.DormBuildService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/building")
public class DormBuildController {

    @Resource
    private DormBuildService dormBuildService;

    /**
     * 楼宇添加
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody DormBuild dormBuild) {
        int i = dormBuildService.addNewBuilding(dormBuild);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "添加失败");
        }
    }

    /**
     * 楼宇信息更新
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody DormBuild dormBuild) {
        int i = dormBuildService.updateNewBuilding(dormBuild);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "更新失败");
        }
    }

    /**
     * 楼宇删除
     */
    @DeleteMapping("/delete/{dormBuildId}")
    public Result<?> delete(@PathVariable String dormBuildId) {
        int i = dormBuildService.deleteBuilding(dormBuildId);
        if (i == 1) {
            return Result.success();
        } else {
            return Result.error("-1", "删除失败");
        }
    }

    /**
     * 楼宇查找
     */
    @GetMapping("/find")
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search) {
        Page page = dormBuildService.find(pageNum, pageSize, search);
        if (page != null) {
            return Result.success(page);
        } else {
            return Result.error("-1", "查询失败");
        }
    }

    /**
     * 首页Echarts 获取楼宇信息
     */
    @GetMapping("/getBuildingName")
    public Result<?> getBuildingName() {
        List<DormBuild> buildingList = dormBuildService.getBuildingId();
        List<String> buildingNames = buildingList.stream()
                .map(dormBuild -> dormBuild.getDormBuildName())
                .collect(Collectors.toList());
        return !buildingNames.isEmpty() ?
                Result.success(buildingNames) : Result.error("-1", "查询失败");
    }
    
    /**
     * 根据性别类型获取宿舍楼信息
     */
    @GetMapping("/findByGenderType/{genderType}")
    public Result<?> findByGenderType(@PathVariable String genderType) {
        List<DormBuild> dormBuilds = dormBuildService.findByGenderType(genderType);
        return Result.success(dormBuilds);
    }
    
    /**
     * 根据楼栋ID查询宿舍楼信息
     */
    @GetMapping("/findById/{dormBuildId}")
    public Result<?> findById(@PathVariable String dormBuildId) {
        // 由于DormBuildService中没有直接按ID查询的方法，我们使用find方法并添加搜索条件
        Page page = dormBuildService.find(1, 1, String.valueOf(dormBuildId));
        if (page != null && page.getRecords() != null && !page.getRecords().isEmpty()) {
            return Result.success(page.getRecords().get(0));
        } else {
            return Result.error("-1", "查询失败");
        }
    }
    
    /**
     * 获取所有学院列表
     */
    @GetMapping("/getColleges")
    public Result<?> getColleges() {
        List<String> colleges = dormBuildService.getColleges();
        return Result.success(colleges);
    }
    
    /**
     * 获取所有宿舍楼信息
     */
    @GetMapping("/findAll")
    public Result<?> findAll() {
        List<DormBuild> allBuildings = dormBuildService.list();
        return Result.success(allBuildings);
    }
    
    //        if (!buildingId.isEmpty()) {
//            return Result.success(buildingId);
//        } else {
//            return Result.error("-1", "查询失败");
//        }
}

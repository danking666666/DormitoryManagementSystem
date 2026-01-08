package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.service.BatchLeaveRoomService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/batchLeaveRoom")
public class BatchLeaveRoomController {

    @Resource
    private BatchLeaveRoomService batchLeaveRoomService;

    /**
     * 按年份批量退宿（不记录申请）
     */
    @PutMapping("/batchLeaveByYear/{admissionYear}")
    public Result<?> batchLeaveByYear(@PathVariable Integer admissionYear, 
                                      @RequestParam(required = false) String college) {
        int processedCount;
        if (college != null && !college.isEmpty()) {
            // 检查是否为多学院参数（以逗号分隔）
            if (college.contains(",")) {
                List<String> collegeList = Arrays.asList(college.split(","));
                processedCount = batchLeaveRoomService.batchLeaveByYearAndColleges(admissionYear, collegeList);
            } else {
                processedCount = batchLeaveRoomService.batchLeaveByYearAndCollege(admissionYear, college);
            }
        } else {
            processedCount = batchLeaveRoomService.batchLeaveByYear(admissionYear);
        }
        return Result.success(processedCount);
    }
}
package com.example.springboot.service;

import java.util.List;

public interface BatchLeaveRoomService {
    // 批量按年份退宿（不记录申请）
    int batchLeaveByYear(Integer admissionYear);
    
    // 批量按年份和学院退宿（不记录申请）
    int batchLeaveByYearAndCollege(Integer admissionYear, String college);
    
    // 批量按年份和多个学院退宿（不记录申请）
    int batchLeaveByYearAndColleges(Integer admissionYear, List<String> colleges);
}
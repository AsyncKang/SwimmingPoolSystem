package com.swimmingpool.controller;

import com.swimmingpool.common.Result;
import com.swimmingpool.service.BusinessStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class BusinessStatisticsController {
    
    @Autowired
    private BusinessStatisticsService businessStatisticsService;

    @PostMapping("/generate-daily")
    public Result<?> generateDailyStatistics(
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        businessStatisticsService.generateDailyStatistics(date);
        return Result.success();
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> data = businessStatisticsService.getDashboardData();
        return Result.success(data);
    }

    @GetMapping("/daily")
    public Result<Map<String, Object>> getDailyStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Map<String, Object> data = businessStatisticsService.getStatistics("daily", startDate, endDate);
        return Result.success(data);
    }

    @GetMapping("/monthly")
    public Result<Map<String, Object>> getMonthlyStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Map<String, Object> data = businessStatisticsService.getStatistics("monthly", startDate, endDate);
        return Result.success(data);
    }

    @GetMapping("/yearly")
    public Result<Map<String, Object>> getYearlyStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Map<String, Object> data = businessStatisticsService.getStatistics("yearly", startDate, endDate);
        return Result.success(data);
    }
}


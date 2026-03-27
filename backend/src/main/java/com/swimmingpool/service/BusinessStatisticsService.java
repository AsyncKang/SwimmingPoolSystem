package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.BusinessStatistics;

import java.time.LocalDate;
import java.util.Map;

public interface BusinessStatisticsService extends IService<BusinessStatistics> {
    void generateDailyStatistics(LocalDate date);
    Map<String, Object> getStatistics(String statType, LocalDate startDate, LocalDate endDate);
    Map<String, Object> getDashboardData();
}


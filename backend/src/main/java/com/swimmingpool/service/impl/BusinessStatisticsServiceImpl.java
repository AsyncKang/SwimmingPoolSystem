package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.*;
import com.swimmingpool.mapper.BusinessStatisticsMapper;
import com.swimmingpool.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BusinessStatisticsServiceImpl extends ServiceImpl<BusinessStatisticsMapper, BusinessStatistics> implements BusinessStatisticsService {
    
    @Autowired
    private TicketSaleService ticketSaleService;
    
    @Autowired
    private EntryRecordService entryRecordService;
    
    @Autowired
    private CourseEnrollmentService courseEnrollmentService;
    
    @Autowired
    private MemberService memberService;
    
    @Override
    @Transactional
    public void generateDailyStatistics(LocalDate date) {
        QueryWrapper<BusinessStatistics> wrapper = new QueryWrapper<>();
        wrapper.eq("stat_date", date);
        wrapper.eq("stat_type", "daily");
        wrapper.eq("deleted", 0);
        BusinessStatistics exist = this.getOne(wrapper);
        
        if (exist != null) {
            // 更新现有记录
            exist = calculateDailyStatistics(exist, date);
            this.updateById(exist);
        } else {
            // 创建新记录
            BusinessStatistics statistics = new BusinessStatistics();
            statistics.setStatDate(date);
            statistics.setStatType("daily");
            statistics = calculateDailyStatistics(statistics, date);
            this.save(statistics);
        }
    }
    
    private BusinessStatistics calculateDailyStatistics(BusinessStatistics statistics, LocalDate date) {
        LocalDateTime startTime = date.atStartOfDay();
        LocalDateTime endTime = date.plusDays(1).atStartOfDay();
        
        // 统计票务销售
        QueryWrapper<TicketSale> ticketWrapper = new QueryWrapper<>();
        ticketWrapper.ge("create_time", startTime);
        ticketWrapper.lt("create_time", endTime);
        ticketWrapper.eq("deleted", 0);
        long ticketCount = ticketSaleService.count(ticketWrapper);
        
        // 计算票务销售金额
        BigDecimal ticketAmount = BigDecimal.ZERO;
        for (TicketSale sale : ticketSaleService.list(ticketWrapper)) {
            ticketAmount = ticketAmount.add(sale.getTotalAmount());
        }
        
        // 统计入场人数
        QueryWrapper<EntryRecord> entryWrapper = new QueryWrapper<>();
        entryWrapper.ge("entry_time", startTime);
        entryWrapper.lt("entry_time", endTime);
        entryWrapper.eq("deleted", 0);
        long entryCount = entryRecordService.count(entryWrapper);
        
        // 统计课程销售
        QueryWrapper<CourseEnrollment> courseWrapper = new QueryWrapper<>();
        courseWrapper.ge("enrollment_time", startTime);
        courseWrapper.lt("enrollment_time", endTime);
        courseWrapper.eq("deleted", 0);
        long courseCount = courseEnrollmentService.count(courseWrapper);
        
        // 计算课程销售金额
        BigDecimal courseAmount = BigDecimal.ZERO;
        for (CourseEnrollment enrollment : courseEnrollmentService.list(courseWrapper)) {
            courseAmount = courseAmount.add(enrollment.getPaymentAmount());
        }
        
        // 统计会员数量
        QueryWrapper<Member> memberWrapper = new QueryWrapper<>();
        memberWrapper.eq("deleted", 0);
        long memberCount = memberService.count(memberWrapper);
        
        // 统计新增会员
        QueryWrapper<Member> newMemberWrapper = new QueryWrapper<>();
        newMemberWrapper.ge("create_time", startTime);
        newMemberWrapper.lt("create_time", endTime);
        newMemberWrapper.eq("deleted", 0);
        long newMemberCount = memberService.count(newMemberWrapper);
        
        statistics.setTicketSalesCount((int) ticketCount);
        statistics.setTicketSalesAmount(ticketAmount);
        statistics.setEntryCount((int) entryCount);
        statistics.setCourseSalesCount((int) courseCount);
        statistics.setCourseSalesAmount(courseAmount);
        statistics.setMemberCount((int) memberCount);
        statistics.setNewMemberCount((int) newMemberCount);
        
        return statistics;
    }
    
    @Override
    public Map<String, Object> getStatistics(String statType, LocalDate startDate, LocalDate endDate) {
        // 如果是日统计，确保日期范围内的每一天都有统计数据
        if ("daily".equals(statType)) {
            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                generateDailyStatistics(current);
                current = current.plusDays(1);
            }
        } else if ("monthly".equals(statType)) {
            // 月统计：根据日统计数据聚合生成
            generateMonthlyStatistics(startDate, endDate);
        } else if ("yearly".equals(statType)) {
            // 年统计：根据日统计数据聚合生成
            generateYearlyStatistics(startDate, endDate);
        }
        
        QueryWrapper<BusinessStatistics> wrapper = new QueryWrapper<>();
        wrapper.eq("stat_type", statType);
        wrapper.ge("stat_date", startDate);
        wrapper.le("stat_date", endDate);
        wrapper.eq("deleted", 0);
        wrapper.orderByAsc("stat_date");
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", this.list(wrapper));
        
        // 计算总计
        BigDecimal totalTicketAmount = BigDecimal.ZERO;
        BigDecimal totalCourseAmount = BigDecimal.ZERO;
        int totalTicketCount = 0;
        int totalEntryCount = 0;
        int totalCourseCount = 0;
        
        for (BusinessStatistics stat : this.list(wrapper)) {
            totalTicketAmount = totalTicketAmount.add(stat.getTicketSalesAmount() != null ? stat.getTicketSalesAmount() : BigDecimal.ZERO);
            totalCourseAmount = totalCourseAmount.add(stat.getCourseSalesAmount() != null ? stat.getCourseSalesAmount() : BigDecimal.ZERO);
            totalTicketCount += stat.getTicketSalesCount() != null ? stat.getTicketSalesCount() : 0;
            totalEntryCount += stat.getEntryCount() != null ? stat.getEntryCount() : 0;
            totalCourseCount += stat.getCourseSalesCount() != null ? stat.getCourseSalesCount() : 0;
        }
        
        result.put("totalTicketAmount", totalTicketAmount);
        result.put("totalCourseAmount", totalCourseAmount);
        result.put("totalTicketCount", totalTicketCount);
        result.put("totalEntryCount", totalEntryCount);
        result.put("totalCourseCount", totalCourseCount);
        result.put("totalAmount", totalTicketAmount.add(totalCourseAmount));
        
        return result;
    }
    
    /**
     * 生成月统计数据（根据日统计数据聚合）
     */
    private void generateMonthlyStatistics(LocalDate startDate, LocalDate endDate) {
        // 确保日期范围内的每一天都有日统计数据
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            generateDailyStatistics(current);
            current = current.plusDays(1);
        }
        
        // 按月份聚合日统计数据
        LocalDate monthStart = startDate.withDayOfMonth(1);
        
        while (!monthStart.isAfter(endDate)) {
            // 计算该月的结束日期
            LocalDate monthEndDate = monthStart.plusMonths(1).minusDays(1);
            if (monthEndDate.isAfter(endDate)) {
                monthEndDate = endDate;
            }
            
            // 查询该月的日统计数据
            QueryWrapper<BusinessStatistics> dailyWrapper = new QueryWrapper<>();
            dailyWrapper.eq("stat_type", "daily");
            dailyWrapper.ge("stat_date", monthStart);
            dailyWrapper.le("stat_date", monthEndDate);
            dailyWrapper.eq("deleted", 0);
            List<BusinessStatistics> dailyStats = this.list(dailyWrapper);
            
            // 聚合数据
            BusinessStatistics monthlyStat = new BusinessStatistics();
            monthlyStat.setStatDate(monthStart);
            monthlyStat.setStatType("monthly");
            
            int ticketSalesCount = 0;
            BigDecimal ticketSalesAmount = BigDecimal.ZERO;
            int entryCount = 0;
            int courseSalesCount = 0;
            BigDecimal courseSalesAmount = BigDecimal.ZERO;
            int memberCount = 0;
            int newMemberCount = 0;
            
            for (BusinessStatistics daily : dailyStats) {
                ticketSalesCount += daily.getTicketSalesCount() != null ? daily.getTicketSalesCount() : 0;
                ticketSalesAmount = ticketSalesAmount.add(daily.getTicketSalesAmount() != null ? daily.getTicketSalesAmount() : BigDecimal.ZERO);
                entryCount += daily.getEntryCount() != null ? daily.getEntryCount() : 0;
                courseSalesCount += daily.getCourseSalesCount() != null ? daily.getCourseSalesCount() : 0;
                courseSalesAmount = courseSalesAmount.add(daily.getCourseSalesAmount() != null ? daily.getCourseSalesAmount() : BigDecimal.ZERO);
                newMemberCount += daily.getNewMemberCount() != null ? daily.getNewMemberCount() : 0;
            }
            
            // 会员数量取该月最后一天的数据
            if (!dailyStats.isEmpty()) {
                BusinessStatistics lastDaily = dailyStats.get(dailyStats.size() - 1);
                memberCount = lastDaily.getMemberCount() != null ? lastDaily.getMemberCount() : 0;
            }
            
            monthlyStat.setTicketSalesCount(ticketSalesCount);
            monthlyStat.setTicketSalesAmount(ticketSalesAmount);
            monthlyStat.setEntryCount(entryCount);
            monthlyStat.setCourseSalesCount(courseSalesCount);
            monthlyStat.setCourseSalesAmount(courseSalesAmount);
            monthlyStat.setMemberCount(memberCount);
            monthlyStat.setNewMemberCount(newMemberCount);
            
            // 检查是否已存在该月的统计数据
            QueryWrapper<BusinessStatistics> existWrapper = new QueryWrapper<>();
            existWrapper.eq("stat_date", monthStart);
            existWrapper.eq("stat_type", "monthly");
            existWrapper.eq("deleted", 0);
            BusinessStatistics exist = this.getOne(existWrapper);
            
            if (exist != null) {
                monthlyStat.setId(exist.getId());
                this.updateById(monthlyStat);
            } else {
                this.save(monthlyStat);
            }
            
            monthStart = monthStart.plusMonths(1);
        }
    }
    
    /**
     * 生成年统计数据（根据日统计数据聚合）
     */
    private void generateYearlyStatistics(LocalDate startDate, LocalDate endDate) {
        // 确保日期范围内的每一天都有日统计数据
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            generateDailyStatistics(current);
            current = current.plusDays(1);
        }
        
        // 按年份聚合日统计数据
        LocalDate yearStart = startDate.withDayOfYear(1);
        
        while (!yearStart.isAfter(endDate)) {
            // 计算该年的结束日期
            LocalDate yearEndDate = yearStart.plusYears(1).minusDays(1);
            if (yearEndDate.isAfter(endDate)) {
                yearEndDate = endDate;
            }
            
            // 查询该年的日统计数据
            QueryWrapper<BusinessStatistics> dailyWrapper = new QueryWrapper<>();
            dailyWrapper.eq("stat_type", "daily");
            dailyWrapper.ge("stat_date", yearStart);
            dailyWrapper.le("stat_date", yearEndDate);
            dailyWrapper.eq("deleted", 0);
            List<BusinessStatistics> dailyStats = this.list(dailyWrapper);
            
            // 聚合数据
            BusinessStatistics yearlyStat = new BusinessStatistics();
            yearlyStat.setStatDate(yearStart);
            yearlyStat.setStatType("yearly");
            
            int ticketSalesCount = 0;
            BigDecimal ticketSalesAmount = BigDecimal.ZERO;
            int entryCount = 0;
            int courseSalesCount = 0;
            BigDecimal courseSalesAmount = BigDecimal.ZERO;
            int memberCount = 0;
            int newMemberCount = 0;
            
            for (BusinessStatistics daily : dailyStats) {
                ticketSalesCount += daily.getTicketSalesCount() != null ? daily.getTicketSalesCount() : 0;
                ticketSalesAmount = ticketSalesAmount.add(daily.getTicketSalesAmount() != null ? daily.getTicketSalesAmount() : BigDecimal.ZERO);
                entryCount += daily.getEntryCount() != null ? daily.getEntryCount() : 0;
                courseSalesCount += daily.getCourseSalesCount() != null ? daily.getCourseSalesCount() : 0;
                courseSalesAmount = courseSalesAmount.add(daily.getCourseSalesAmount() != null ? daily.getCourseSalesAmount() : BigDecimal.ZERO);
                newMemberCount += daily.getNewMemberCount() != null ? daily.getNewMemberCount() : 0;
            }
            
            // 会员数量取该年最后一天的数据
            if (!dailyStats.isEmpty()) {
                BusinessStatistics lastDaily = dailyStats.get(dailyStats.size() - 1);
                memberCount = lastDaily.getMemberCount() != null ? lastDaily.getMemberCount() : 0;
            }
            
            yearlyStat.setTicketSalesCount(ticketSalesCount);
            yearlyStat.setTicketSalesAmount(ticketSalesAmount);
            yearlyStat.setEntryCount(entryCount);
            yearlyStat.setCourseSalesCount(courseSalesCount);
            yearlyStat.setCourseSalesAmount(courseSalesAmount);
            yearlyStat.setMemberCount(memberCount);
            yearlyStat.setNewMemberCount(newMemberCount);
            
            // 检查是否已存在该年的统计数据
            QueryWrapper<BusinessStatistics> existWrapper = new QueryWrapper<>();
            existWrapper.eq("stat_date", yearStart);
            existWrapper.eq("stat_type", "yearly");
            existWrapper.eq("deleted", 0);
            BusinessStatistics exist = this.getOne(existWrapper);
            
            if (exist != null) {
                yearlyStat.setId(exist.getId());
                this.updateById(yearlyStat);
            } else {
                this.save(yearlyStat);
            }
            
            yearStart = yearStart.plusYears(1);
        }
    }
    
    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        
        // 今日数据
        LocalDate today = LocalDate.now();
        generateDailyStatistics(today);
        QueryWrapper<BusinessStatistics> todayWrapper = new QueryWrapper<>();
        todayWrapper.eq("stat_date", today);
        todayWrapper.eq("stat_type", "daily");
        todayWrapper.eq("deleted", 0);
        BusinessStatistics todayStat = this.getOne(todayWrapper);
        
        data.put("today", todayStat != null ? todayStat : new BusinessStatistics());
        
        // 当前场内人数
        Integer currentInsideCount = entryRecordService.getCurrentInsideCount();
        data.put("currentInsideCount", currentInsideCount);
        
        // 最近7天数据（包含今天）
        LocalDate sevenDaysAgo = today.minusDays(6);
        Map<String, Object> weekData = getStatistics("daily", sevenDaysAgo, today);
        data.put("weekData", weekData);
        
        return data;
    }
}


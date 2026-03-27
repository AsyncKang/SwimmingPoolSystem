package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.dto.TicketSaleDTO;
import com.swimmingpool.entity.TicketSale;
import com.swimmingpool.entity.Member;
import com.swimmingpool.vo.TicketSaleVO;
import com.swimmingpool.service.TicketSaleService;
import com.swimmingpool.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ticket-sale")
public class TicketSaleController {
    
    @Autowired
    private TicketSaleService ticketSaleService;
    
    @Autowired
    private MemberService memberService;

    @PostMapping
    public Result<TicketSale> createSale(@RequestBody TicketSaleDTO dto) {
        TicketSale ticketSale = ticketSaleService.createSale(dto);
        return Result.success(ticketSale);
    }

    @GetMapping("/page")
    public Result<PageResult<TicketSaleVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String saleNo,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Integer saleType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Page<TicketSale> page = new Page<>(current, size);
        QueryWrapper<TicketSale> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (saleNo != null && !saleNo.isEmpty()) {
            wrapper.like("sale_no", saleNo);
        }
        if (memberId != null) {
            wrapper.eq("member_id", memberId);
        }
        if (saleType != null) {
            wrapper.eq("sale_type", saleType);
        }
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge("create_time", startTime);
        }
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le("create_time", endTime);
        }
        wrapper.orderByDesc("create_time");
        Page<TicketSale> result = ticketSaleService.page(page, wrapper);
        
        // 转换为VO并填充会员信息
        List<TicketSaleVO> voList = convertToVO(result.getRecords());
        
        return Result.success(new PageResult<>(result.getTotal(), voList));
    }
    
    /**
     * 转换为VO并填充会员信息
     */
    private List<TicketSaleVO> convertToVO(List<TicketSale> ticketSales) {
        if (ticketSales == null || ticketSales.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 收集所有会员ID
        List<Long> memberIds = ticketSales.stream()
                .map(TicketSale::getMemberId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        // 批量查询会员信息
        Map<Long, Member> memberMap = null;
        if (!memberIds.isEmpty()) {
            List<Member> members = memberService.listByIds(memberIds);
            memberMap = members.stream()
                    .collect(Collectors.toMap(Member::getId, member -> member));
        }
        
        // 转换为VO
        final Map<Long, Member> finalMemberMap = memberMap;
        return ticketSales.stream().map(sale -> {
            TicketSaleVO vo = new TicketSaleVO();
            vo.setId(sale.getId());
            vo.setSaleNo(sale.getSaleNo());
            vo.setMemberId(sale.getMemberId());
            vo.setTicketTypeId(sale.getTicketTypeId());
            vo.setQuantity(sale.getQuantity());
            vo.setUnitPrice(sale.getUnitPrice());
            vo.setDiscountAmount(sale.getDiscountAmount());
            vo.setTotalAmount(sale.getTotalAmount());
            vo.setPaymentMethod(sale.getPaymentMethod());
            vo.setSaleType(sale.getSaleType());
            vo.setPromotionId(sale.getPromotionId());
            vo.setOperatorId(sale.getOperatorId());
            vo.setRemark(sale.getRemark());
            vo.setCreateTime(sale.getCreateTime());
            vo.setUpdateTime(sale.getUpdateTime());
            
            // 填充会员信息
            if (sale.getMemberId() != null && finalMemberMap != null) {
                Member member = finalMemberMap.get(sale.getMemberId());
                if (member != null) {
                    vo.setMemberNo(member.getMemberNo());
                    vo.setMemberName(member.getName());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public Result<TicketSale> getById(@PathVariable Long id) {
        TicketSale ticketSale = ticketSaleService.getById(id);
        return Result.success(ticketSale);
    }
}


package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.dto.EntryDTO;
import com.swimmingpool.entity.EntryRecord;
import com.swimmingpool.entity.Member;
import com.swimmingpool.entity.MemberCard;
import com.swimmingpool.entity.TicketSale;
import com.swimmingpool.service.EntryRecordService;
import com.swimmingpool.service.MemberService;
import com.swimmingpool.service.MemberCardService;
import com.swimmingpool.service.TicketSaleService;
import com.swimmingpool.vo.EntryRecordVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/entry-record")
public class EntryRecordController {
    
    @Autowired
    private EntryRecordService entryRecordService;
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private TicketSaleService ticketSaleService;

    @PostMapping("/entry")
    public Result<EntryRecord> entry(@RequestBody EntryDTO dto) {
        EntryRecord entryRecord = entryRecordService.entry(dto);
        return Result.success(entryRecord);
    }

    @PostMapping("/exit/{id}")
    public Result<EntryRecord> exit(@PathVariable Long id) {
        EntryRecord entryRecord = entryRecordService.exit(id);
        return Result.success(entryRecord);
    }

    @GetMapping("/current-count")
    public Result<Integer> getCurrentInsideCount() {
        Integer count = entryRecordService.getCurrentInsideCount();
        return Result.success(count);
    }

    @GetMapping("/page")
    public Result<PageResult<EntryRecordVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer entryType) {
        Page<EntryRecord> page = new Page<>(current, size);
        QueryWrapper<EntryRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0); // 只查询未删除的记录
        if (memberId != null) {
            wrapper.eq("member_id", memberId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        if (entryType != null) {
            wrapper.eq("entry_type", entryType);
        }
        wrapper.orderByDesc("entry_time");
        Page<EntryRecord> result = entryRecordService.page(page, wrapper);
        
        // 转换为VO并填充编号信息
        List<EntryRecordVO> voList = convertToVO(result.getRecords());
        
        Page<EntryRecordVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return Result.success(new PageResult<>(voPage.getTotal(), voPage.getRecords()));
    }
    
    /**
     * 转换为VO并填充编号信息
     */
    private List<EntryRecordVO> convertToVO(List<EntryRecord> entryRecords) {
        if (entryRecords == null || entryRecords.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 收集所有会员ID
        Set<Long> memberIds = entryRecords.stream()
                .map(EntryRecord::getMemberId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 收集所有会员卡ID
        Set<Long> memberCardIds = entryRecords.stream()
                .map(EntryRecord::getMemberCardId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 收集所有销售单ID
        Set<Long> ticketSaleIds = entryRecords.stream()
                .map(EntryRecord::getTicketSaleId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 批量查询会员信息（过滤已删除的记录）
        Map<Long, Member> memberMap = new java.util.HashMap<>();
        if (!memberIds.isEmpty()) {
            QueryWrapper<Member> memberWrapper = new QueryWrapper<>();
            memberWrapper.in("id", memberIds);
            memberWrapper.eq("deleted", 0);
            List<Member> members = memberService.list(memberWrapper);
            if (members != null && !members.isEmpty()) {
                memberMap = members.stream()
                        .collect(Collectors.toMap(Member::getId, member -> member));
            }
        }
        
        // 批量查询会员卡信息（过滤已删除的记录）
        Map<Long, MemberCard> memberCardMap = new java.util.HashMap<>();
        if (!memberCardIds.isEmpty()) {
            QueryWrapper<MemberCard> cardWrapper = new QueryWrapper<>();
            cardWrapper.in("id", memberCardIds);
            cardWrapper.eq("deleted", 0);
            List<MemberCard> memberCards = memberCardService.list(cardWrapper);
            if (memberCards != null && !memberCards.isEmpty()) {
                memberCardMap = memberCards.stream()
                        .collect(Collectors.toMap(MemberCard::getId, card -> card));
            }
        }
        
        // 批量查询销售单信息（过滤已删除的记录）
        // 1. 通过ticketSaleId查询（单次票入场）
        Map<Long, TicketSale> ticketSaleMap = new java.util.HashMap<>();
        if (!ticketSaleIds.isEmpty()) {
            QueryWrapper<TicketSale> saleWrapper = new QueryWrapper<>();
            saleWrapper.in("id", ticketSaleIds);
            saleWrapper.eq("deleted", 0);
            List<TicketSale> ticketSales = ticketSaleService.list(saleWrapper);
            if (ticketSales != null && !ticketSales.isEmpty()) {
                ticketSaleMap = ticketSales.stream()
                        .collect(Collectors.toMap(TicketSale::getId, sale -> sale));
            }
        }
        
        // 2. 通过会员卡关联查询销售单（会员卡入场）
        // 根据会员卡的memberId、ticketTypeId和purchaseTime来查找对应的销售单
        Map<Long, TicketSale> memberCardSaleMap = new java.util.HashMap<>();
        if (!memberCardMap.isEmpty()) {
            // 收集所有需要查询的会员卡信息
            Set<Long> memberIdsForSale = memberCardMap.values().stream()
                    .map(MemberCard::getMemberId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            
            Set<Long> ticketTypeIdsForSale = memberCardMap.values().stream()
                    .map(MemberCard::getTicketTypeId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            
            if (!memberIdsForSale.isEmpty() && !ticketTypeIdsForSale.isEmpty()) {
                // 查询这些会员和票务类型的销售单
                QueryWrapper<TicketSale> memberCardSaleWrapper = new QueryWrapper<>();
                memberCardSaleWrapper.in("member_id", memberIdsForSale);
                memberCardSaleWrapper.in("ticket_type_id", ticketTypeIdsForSale);
                memberCardSaleWrapper.eq("deleted", 0);
                memberCardSaleWrapper.orderByDesc("create_time");
                List<TicketSale> allRelatedSales = ticketSaleService.list(memberCardSaleWrapper);
                
                if (allRelatedSales != null && !allRelatedSales.isEmpty()) {
                    // 为每个会员卡找到对应的销售单（根据memberId、ticketTypeId和购买时间匹配）
                    for (MemberCard card : memberCardMap.values()) {
                        if (card.getMemberId() != null && card.getTicketTypeId() != null && card.getPurchaseTime() != null) {
                            // 查找匹配的销售单：相同的memberId、ticketTypeId，且创建时间接近购买时间（前后5分钟内）
                            TicketSale matchedSale = allRelatedSales.stream()
                                    .filter(sale -> {
                                        if (sale.getMemberId() == null || !sale.getMemberId().equals(card.getMemberId())) {
                                            return false;
                                        }
                                        if (sale.getTicketTypeId() == null || !sale.getTicketTypeId().equals(card.getTicketTypeId())) {
                                            return false;
                                        }
                                        if (sale.getCreateTime() == null || card.getPurchaseTime() == null) {
                                            return false;
                                        }
                                        // 计算时间差（绝对值）
                                        long timeDiffMinutes = java.time.Duration.between(
                                                sale.getCreateTime().isBefore(card.getPurchaseTime()) 
                                                    ? sale.getCreateTime() 
                                                    : card.getPurchaseTime(),
                                                sale.getCreateTime().isAfter(card.getPurchaseTime()) 
                                                    ? sale.getCreateTime() 
                                                    : card.getPurchaseTime()
                                        ).toMinutes();
                                        return timeDiffMinutes <= 5; // 5分钟内认为是同一笔交易
                                    })
                                    .findFirst()
                                    .orElse(null);
                            
                            if (matchedSale != null) {
                                memberCardSaleMap.put(card.getId(), matchedSale);
                            }
                        }
                    }
                }
            }
        }
        
        // 转换为VO
        final Map<Long, Member> finalMemberMap = memberMap;
        final Map<Long, MemberCard> finalMemberCardMap = memberCardMap;
        final Map<Long, TicketSale> finalTicketSaleMap = ticketSaleMap;
        final Map<Long, TicketSale> finalMemberCardSaleMap = memberCardSaleMap;
        
        return entryRecords.stream().map(record -> {
            EntryRecordVO vo = new EntryRecordVO();
            BeanUtils.copyProperties(record, vo);
            
            // 填充会员编号
            if (record.getMemberId() != null) {
                Member member = finalMemberMap.get(record.getMemberId());
                if (member != null) {
                    vo.setMemberNo(member.getMemberNo());
                }
            }
            
            // 填充会员卡编号
            if (record.getMemberCardId() != null) {
                MemberCard memberCard = finalMemberCardMap.get(record.getMemberCardId());
                if (memberCard != null) {
                    vo.setCardNo(memberCard.getCardNo());
                }
            }
            
            // 填充销售单编号
            // 优先使用ticketSaleId（单次票入场）
            if (record.getTicketSaleId() != null) {
                TicketSale ticketSale = finalTicketSaleMap.get(record.getTicketSaleId());
                if (ticketSale != null) {
                    vo.setSaleNo(ticketSale.getSaleNo());
                }
            } 
            // 如果是会员卡入场，通过会员卡查找对应的销售单
            else if (record.getMemberCardId() != null) {
                TicketSale ticketSale = finalMemberCardSaleMap.get(record.getMemberCardId());
                if (ticketSale != null) {
                    vo.setSaleNo(ticketSale.getSaleNo());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public Result<EntryRecord> getById(@PathVariable Long id) {
        EntryRecord entryRecord = entryRecordService.getById(id);
        return Result.success(entryRecord);
    }
}


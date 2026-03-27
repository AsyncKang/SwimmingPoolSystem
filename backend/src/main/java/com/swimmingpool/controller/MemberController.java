package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.Member;
import com.swimmingpool.entity.MemberCard;
import com.swimmingpool.entity.TicketSale;
import com.swimmingpool.entity.TicketType;
import com.swimmingpool.service.MemberService;
import com.swimmingpool.service.MemberCardService;
import com.swimmingpool.service.TicketSaleService;
import com.swimmingpool.service.TicketTypeService;
import com.swimmingpool.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/member")
public class MemberController {
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private TicketSaleService ticketSaleService;
    
    @Autowired
    private TicketTypeService ticketTypeService;

    @PostMapping
    public Result<Member> save(@Valid @RequestBody Member member) {
        Member result = memberService.createMember(member);
        return Result.success(result);
    }

    @GetMapping("/page")
    public Result<PageResult<Member>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) Integer status) {
        Page<Member> page = new Page<>(current, size);
        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        if (phone != null && !phone.isEmpty()) {
            wrapper.like("phone", phone);
        }
        if (memberNo != null && !memberNo.isEmpty()) {
            wrapper.like("member_no", memberNo);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Member> result = memberService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        Member member = memberService.getById(id);
        return Result.success(member);
    }

    @GetMapping("/by-phone/{phone}")
    public Result<Member> getByPhone(@PathVariable String phone) {
        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone);
        wrapper.eq("deleted", 0);
        Member member = memberService.getOne(wrapper);
        return Result.success(member);
    }
    
    /**
     * 搜索会员（支持会员编号、手机号、姓名）
     */
    @GetMapping("/search")
    public Result<Member> searchMember(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessException("搜索关键词不能为空");
        }
        
        String searchKeyword = keyword.trim();
        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.and(w -> w
            .eq("member_no", searchKeyword)
            .or()
            .eq("phone", searchKeyword)
            .or()
            .like("name", searchKeyword)
        );
        wrapper.last("LIMIT 1");
        Member member = memberService.getOne(wrapper);
        
        if (member == null) {
            throw new BusinessException("未找到匹配的会员，请检查会员编号、手机号或姓名是否正确");
        }
        
        return Result.success(member);
    }

    @PutMapping
    public Result<Member> update(@Valid @RequestBody Member member) {
        // 获取原有会员信息，保留积分和累计消费（不允许手动修改）
        Member existingMember = memberService.getById(member.getId());
        if (existingMember != null) {
            member.setPoints(existingMember.getPoints()); // 保留原有积分
            member.setTotalConsumption(existingMember.getTotalConsumption()); // 保留原有累计消费
        }
        memberService.updateById(member);
        return Result.success(member);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        memberService.removeById(id);
        return Result.success();
    }
    
    /**
     * 获取会员详情（包括会员卡信息）
     */
    @GetMapping("/{id}/detail")
    public Result<Map<String, Object>> getMemberDetail(@PathVariable Long id) {
        Member member = memberService.getById(id);
        if (member == null) {
            return Result.error(404, "会员不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        
        // 获取会员卡列表
        QueryWrapper<MemberCard> cardWrapper = new QueryWrapper<>();
        cardWrapper.eq("member_id", id);
        cardWrapper.eq("deleted", 0);
        cardWrapper.orderByDesc("create_time");
        List<MemberCard> memberCards = memberCardService.list(cardWrapper);
        
        // 为会员卡添加票务类型名称
        List<Map<String, Object>> memberCardList = new java.util.ArrayList<>();
        if (memberCards != null && !memberCards.isEmpty()) {
            Set<Long> ticketTypeIds = memberCards.stream()
                    .map(MemberCard::getTicketTypeId)
                    .filter(typeId -> typeId != null)
                    .collect(Collectors.toSet());
            
            Map<Long, TicketType> ticketTypeMap = new HashMap<>();
            if (!ticketTypeIds.isEmpty()) {
                List<TicketType> ticketTypes = ticketTypeService.listByIds(ticketTypeIds);
                if (ticketTypes != null && !ticketTypes.isEmpty()) {
                    ticketTypeMap = ticketTypes.stream()
                            .collect(Collectors.toMap(TicketType::getId, type -> type));
                }
            }
            
            // 为每个会员卡添加票务类型名称
            for (MemberCard card : memberCards) {
                Map<String, Object> cardMap = new HashMap<>();
                cardMap.put("id", card.getId());
                cardMap.put("memberId", card.getMemberId());
                cardMap.put("ticketTypeId", card.getTicketTypeId());
                if (card.getTicketTypeId() != null) {
                    TicketType ticketType = ticketTypeMap.get(card.getTicketTypeId());
                    if (ticketType != null && ticketType.getTypeName() != null) {
                        cardMap.put("ticketTypeName", ticketType.getTypeName());
                    } else {
                        cardMap.put("ticketTypeName", "-");
                    }
                } else {
                    cardMap.put("ticketTypeName", "-");
                }
                cardMap.put("cardNo", card.getCardNo());
                cardMap.put("totalTimes", card.getTotalTimes());
                cardMap.put("remainingTimes", card.getRemainingTimes());
                cardMap.put("startDate", card.getStartDate());
                cardMap.put("endDate", card.getEndDate());
                cardMap.put("status", card.getStatus());
                cardMap.put("purchasePrice", card.getPurchasePrice());
                cardMap.put("purchaseTime", card.getPurchaseTime());
                cardMap.put("createTime", card.getCreateTime());
                cardMap.put("updateTime", card.getUpdateTime());
                memberCardList.add(cardMap);
            }
        }
        
        result.put("memberCards", memberCardList);
        
        // 获取消费记录（票务销售）
        QueryWrapper<TicketSale> saleWrapper = new QueryWrapper<>();
        saleWrapper.eq("member_id", id);
        saleWrapper.eq("deleted", 0);
        saleWrapper.orderByDesc("create_time");
        List<TicketSale> ticketSales = ticketSaleService.list(saleWrapper);
        result.put("ticketSales", ticketSales);
        
        return Result.success(result);
    }
    
    // 积分调整功能已移除，积分仅根据消费自动增长
    // @PutMapping("/{id}/points")
    // public Result<Member> adjustPoints(...) { ... }
}


package com.swimmingpool.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.dto.TicketSaleDTO;
import com.swimmingpool.entity.MemberCard;
import com.swimmingpool.entity.Promotion;
import com.swimmingpool.entity.TicketSale;
import com.swimmingpool.entity.TicketType;
import com.swimmingpool.mapper.TicketSaleMapper;
import com.swimmingpool.service.MemberCardService;
import com.swimmingpool.service.MemberService;
import com.swimmingpool.service.PromotionService;
import com.swimmingpool.service.TicketSaleService;
import com.swimmingpool.service.TicketTypeService;
import com.swimmingpool.entity.Member;
import com.swimmingpool.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketSaleServiceImpl extends ServiceImpl<TicketSaleMapper, TicketSale> implements TicketSaleService {
    
    @Autowired
    private TicketTypeService ticketTypeService;
    
    @Autowired
    private PromotionService promotionService;
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private MemberService memberService;

    @Override
    @Transactional
    public TicketSale createSale(TicketSaleDTO dto) {
        // 如果提供了会员ID，验证会员是否存在
        if (dto.getMemberId() != null) {
            Member member = memberService.getById(dto.getMemberId());
            if (member == null) {
                throw new BusinessException("会员不存在，请检查会员ID");
            }
            if (member.getStatus() != 1) {
                throw new BusinessException("会员已被禁用");
            }
        }
        
        // 获取票务类型
        TicketType ticketType = ticketTypeService.getById(dto.getTicketTypeId());
        if (ticketType == null || ticketType.getStatus() != 1) {
            throw new BusinessException("票务类型不存在或已禁用");
        }
        
        // 判断票务类型
        // 次卡：times != null && times > 1 && durationDays != null
        boolean isTimesCard = ticketType.getTimes() != null && ticketType.getTimes() > 1 && ticketType.getDurationDays() != null;
        // 单次票（单次卡）：times == 1 && durationDays == null
        boolean isSingleTicket = ticketType.getTimes() != null && ticketType.getTimes() == 1 && ticketType.getDurationDays() == null;
        // 月卡/季卡/年卡：times == null && durationDays != null
        boolean isDurationCard = ticketType.getTimes() == null && ticketType.getDurationDays() != null;
        
        // 验证会员绑定规则
        if (isTimesCard && dto.getMemberId() != null) {
            throw new BusinessException("次卡不可绑定会员，请取消会员选择");
        }
        if (isSingleTicket && dto.getMemberId() != null) {
            throw new BusinessException("单次票不可绑定会员，请取消会员选择");
        }
        if (isDurationCard && dto.getMemberId() == null) {
            throw new BusinessException("月卡/季卡/年卡必须绑定会员，请选择会员");
        }

        // 计算价格
        BigDecimal unitPrice = ticketType.getPrice();
        BigDecimal discountAmount = BigDecimal.ZERO;
        
        // 检查促销活动
        if (dto.getPromotionId() != null) {
            Promotion promotion = promotionService.getById(dto.getPromotionId());
            if (promotion != null && promotion.getStatus() == 1) {
                LocalDateTime now = LocalDateTime.now();
                if (now.isAfter(promotion.getStartTime()) && now.isBefore(promotion.getEndTime())) {
                    if (promotion.getDiscountType() == 1) {
                        // 固定金额折扣
                        discountAmount = promotion.getDiscountValue();
                    } else if (promotion.getDiscountType() == 2) {
                        // 百分比折扣
                        discountAmount = unitPrice.multiply(promotion.getDiscountValue()).divide(new BigDecimal("100"));
                    }
                }
            }
        }

        BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(dto.getQuantity())).subtract(discountAmount);

        // 创建销售记录
        TicketSale ticketSale = new TicketSale();
        ticketSale.setSaleNo("SALE" + IdUtil.simpleUUID().substring(0, 16).toUpperCase());
        ticketSale.setMemberId(dto.getMemberId());
        ticketSale.setTicketTypeId(dto.getTicketTypeId());
        ticketSale.setQuantity(dto.getQuantity());
        ticketSale.setUnitPrice(unitPrice);
        ticketSale.setDiscountAmount(discountAmount);
        ticketSale.setTotalAmount(totalAmount);
        ticketSale.setPaymentMethod(dto.getPaymentMethod());
        ticketSale.setSaleType(dto.getSaleType());
        ticketSale.setPromotionId(dto.getPromotionId());
        ticketSale.setOperatorId(dto.getOperatorId());
        ticketSale.setRemark(dto.getRemark());
        
        this.save(ticketSale);

        // 如果是会员购买，更新会员积分和累计消费
        if (dto.getMemberId() != null) {
            Member member = memberService.getById(dto.getMemberId());
            if (member != null) {
                // 计算积分：每消费1元获得1积分（可以根据会员等级调整）
                int pointsEarned = totalAmount.intValue();
                int currentPoints = member.getPoints() != null ? member.getPoints() : 0;
                member.setPoints(currentPoints + pointsEarned);
                
                // 更新累计消费
                BigDecimal currentConsumption = member.getTotalConsumption() != null ? member.getTotalConsumption() : BigDecimal.ZERO;
                member.setTotalConsumption(currentConsumption.add(totalAmount));
                
                memberService.updateById(member);
            }
        }

        // 如果是会员购买，创建会员卡（单次票和次卡除外）
        // 只有月卡/季卡/年卡才创建会员卡（次卡和单次票不创建会员卡）
        if (dto.getMemberId() != null && !isSingleTicket && !isTimesCard) {
            MemberCard memberCard = new MemberCard();
            memberCard.setMemberId(dto.getMemberId());
            memberCard.setTicketTypeId(dto.getTicketTypeId());
            memberCard.setCardNo("CARD" + IdUtil.simpleUUID().substring(0, 16).toUpperCase());
            memberCard.setPurchasePrice(totalAmount);
            memberCard.setPurchaseTime(LocalDateTime.now());
            
            // 设置次数（如果有）
            if (ticketType.getTimes() != null) {
                memberCard.setTotalTimes(ticketType.getTimes());
                memberCard.setRemainingTimes(ticketType.getTimes());
            }
            
            // 设置有效期（如果有）
            if (ticketType.getDurationDays() != null) {
                LocalDate startDate;
                LocalDate today = LocalDate.now();
                
                // 查询该会员名下是否有会员卡
                QueryWrapper<MemberCard> cardWrapper = new QueryWrapper<>();
                cardWrapper.eq("member_id", dto.getMemberId());
                cardWrapper.eq("deleted", 0);
                cardWrapper.orderByDesc("end_date");
                List<MemberCard> existingCards = memberCardService.list(cardWrapper);
                
                if (existingCards != null && !existingCards.isEmpty()) {
                    // 找到最后到期的会员卡
                    MemberCard lastCard = existingCards.get(0);
                    if (lastCard.getEndDate() != null) {
                        // 判断是否过期
                        if (lastCard.getEndDate().isBefore(today) || lastCard.getEndDate().equals(today)) {
                            // 已过期，从当前时间开始计时
                            startDate = today;
                        } else {
                            // 未过期，从最后到期的结束时间作为新卡的开始时间
                            startDate = lastCard.getEndDate().plusDays(1);
                        }
                    } else {
                        // 如果没有结束日期，从当前时间开始
                        startDate = today;
                    }
                } else {
                    // 没有会员卡，从当前时间开始
                    startDate = today;
                }
                
                memberCard.setStartDate(startDate);
                memberCard.setEndDate(startDate.plusDays(ticketType.getDurationDays()));
            }
            
            memberCard.setStatus(1);
            memberCardService.save(memberCard);
        }

        return ticketSale;
    }
}


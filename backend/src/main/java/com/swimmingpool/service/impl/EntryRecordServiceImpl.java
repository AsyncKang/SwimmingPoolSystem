package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.dto.EntryDTO;
import com.swimmingpool.entity.EntryRecord;
import com.swimmingpool.entity.MemberCard;
import com.swimmingpool.entity.TicketSale;
import com.swimmingpool.mapper.EntryRecordMapper;
import com.swimmingpool.service.EntryRecordService;
import com.swimmingpool.service.MemberCardService;
import com.swimmingpool.service.TicketSaleService;
import com.swimmingpool.service.TicketTypeService;
import com.swimmingpool.entity.TicketType;
import com.swimmingpool.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class EntryRecordServiceImpl extends ServiceImpl<EntryRecordMapper, EntryRecord> implements EntryRecordService {
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private TicketSaleService ticketSaleService;
    
    @Autowired
    private TicketTypeService ticketTypeService;

    @Override
    @Transactional
    public EntryRecord entry(EntryDTO dto) {
        // 自动识别入场类型（如果未指定）
        if (dto.getEntryType() == null && dto.getCardNo() != null && !dto.getCardNo().trim().isEmpty()) {
            // 尝试通过卡号识别类型
            String cardNo = dto.getCardNo().trim();
            boolean found = false;
            
            // 先尝试查找会员卡
            QueryWrapper<MemberCard> cardWrapper = new QueryWrapper<>();
            cardWrapper.eq("card_no", cardNo);
            cardWrapper.eq("deleted", 0);
            MemberCard memberCard = memberCardService.getOne(cardWrapper);
            
            if (memberCard != null) {
                dto.setEntryType(1); // 会员卡
                dto.setMemberCardId(memberCard.getId());
                found = true;
            } else {
                // 尝试查找单次票（通过销售单号）
                QueryWrapper<TicketSale> saleWrapper = new QueryWrapper<>();
                saleWrapper.eq("sale_no", cardNo);
                saleWrapper.eq("deleted", 0);
                TicketSale ticketSale = ticketSaleService.getOne(saleWrapper);
                
                if (ticketSale != null) {
                    // 检查是否是单次票类型
                    if (ticketSale.getTicketTypeId() != null) {
                        TicketType ticketType = ticketTypeService.getById(ticketSale.getTicketTypeId());
                        if (ticketType != null && ticketType.getTimes() != null && ticketType.getTimes() == 1 && ticketType.getDurationDays() == null) {
                            dto.setEntryType(2); // 单次票
                            dto.setTicketSaleId(ticketSale.getId());
                            found = true;
                        }
                    }
                }
            }
            
            // 如果两种类型都没找到，统一抛出一次异常
            if (!found) {
                throw new BusinessException("未找到对应的会员卡或单次票，请检查卡号或票号是否正确");
            }
        }
        
        if (dto.getEntryType() == null) {
            throw new BusinessException("请提供卡号或票号");
        }

        EntryRecord entryRecord = new EntryRecord();
        entryRecord.setDeviceType(dto.getDeviceType());
        entryRecord.setEntryTime(LocalDateTime.now());
        entryRecord.setStatus(1);

        if (dto.getEntryType() == 1) {
            // 会员卡入场
            MemberCard memberCard;
            // 如果自动识别阶段已经设置了memberCardId，直接使用
            if (dto.getMemberCardId() != null) {
                memberCard = memberCardService.getById(dto.getMemberCardId());
                if (memberCard == null) {
                    throw new BusinessException("会员卡不存在");
                }
            } else if (dto.getCardNo() != null && !dto.getCardNo().trim().isEmpty()) {
                // 如果没有memberCardId但有cardNo，再次查找（这种情况应该很少，因为自动识别阶段应该已经处理了）
                QueryWrapper<MemberCard> wrapper = new QueryWrapper<>();
                wrapper.eq("card_no", dto.getCardNo().trim());
                wrapper.eq("deleted", 0);
                memberCard = memberCardService.getOne(wrapper);
                if (memberCard == null) {
                    throw new BusinessException("会员卡不存在");
                }
            } else {
                throw new BusinessException("会员卡信息不能为空");
            }

            // 检查会员卡状态
            if (memberCard.getStatus() != 1) {
                String statusMsg = memberCard.getStatus() == 2 ? "已用完" : 
                                  memberCard.getStatus() == 3 ? "已过期" : "已退卡";
                throw new BusinessException("会员卡" + statusMsg);
            }

            // 检查有效期
            if (memberCard.getEndDate() != null && memberCard.getEndDate().isBefore(LocalDate.now())) {
                memberCard.setStatus(3); // 已过期
                memberCardService.updateById(memberCard);
                throw new BusinessException("会员卡已过期");
            }

            // 检查剩余次数
            if (memberCard.getRemainingTimes() != null && memberCard.getRemainingTimes() <= 0) {
                memberCard.setStatus(2); // 已用完
                memberCardService.updateById(memberCard);
                throw new BusinessException("会员卡次数已用完");
            }

            // 检查是否已入场未出场
            EntryRecord existEntry = this.getByMemberCardId(memberCard.getId());
            if (existEntry != null) {
                throw new BusinessException("该会员卡已入场，请先出场");
            }

            // 扣减次数
            if (memberCard.getRemainingTimes() != null) {
                memberCard.setRemainingTimes(memberCard.getRemainingTimes() - 1);
                if (memberCard.getRemainingTimes() <= 0) {
                    memberCard.setStatus(2); // 已用完
                }
                memberCardService.updateById(memberCard);
            }

            entryRecord.setMemberCardId(memberCard.getId());
            entryRecord.setMemberId(memberCard.getMemberId());
            entryRecord.setEntryType(1);
        } else if (dto.getEntryType() == 2) {
            // 单次票入场
            TicketSale ticketSale = null;
            // 如果自动识别阶段已经设置了ticketSaleId，直接使用
            if (dto.getTicketSaleId() != null) {
                ticketSale = ticketSaleService.getById(dto.getTicketSaleId());
                if (ticketSale == null) {
                    throw new BusinessException("单次票不存在");
                }
            } else if (dto.getCardNo() != null && !dto.getCardNo().trim().isEmpty()) {
                // 如果没有ticketSaleId但有cardNo，再次查找（这种情况应该很少，因为自动识别阶段应该已经处理了）
                QueryWrapper<TicketSale> wrapper = new QueryWrapper<>();
                wrapper.eq("sale_no", dto.getCardNo().trim());
                wrapper.eq("deleted", 0);
                ticketSale = ticketSaleService.getOne(wrapper);
                if (ticketSale == null) {
                    throw new BusinessException("单次票不存在");
                }
            } else {
                throw new BusinessException("单次票信息不能为空");
            }
            
            // 验证是否是单次票类型（times=1且durationDays为null）
            TicketType ticketType = ticketTypeService.getById(ticketSale.getTicketTypeId());
            if (ticketType == null) {
                throw new BusinessException("票务类型不存在");
            }
            if (ticketType.getTimes() == null || ticketType.getTimes() != 1 || ticketType.getDurationDays() != null) {
                throw new BusinessException("该销售记录不是单次票，请使用会员卡入场");
            }
            
            // 检查单次票是否已使用
            EntryRecord existEntry = this.getByTicketSaleId(ticketSale.getId());
            if (existEntry != null) {
                throw new BusinessException("该单次票已使用");
            }
            
            entryRecord.setTicketSaleId(ticketSale.getId());
            entryRecord.setMemberId(ticketSale.getMemberId());
            entryRecord.setEntryType(2);
        } else {
            throw new BusinessException("无效的入场类型");
        }

        this.save(entryRecord);
        return entryRecord;
    }

    @Override
    @Transactional
    public EntryRecord exit(Long entryRecordId) {
        EntryRecord entryRecord = this.getById(entryRecordId);
        if (entryRecord == null) {
            throw new BusinessException("入场记录不存在");
        }
        if (entryRecord.getStatus() == 2) {
            throw new BusinessException("已出场");
        }
        entryRecord.setExitTime(LocalDateTime.now());
        entryRecord.setStatus(2);
        this.updateById(entryRecord);
        return entryRecord;
    }

    @Override
    public Integer getCurrentInsideCount() {
        QueryWrapper<EntryRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 已入场但未出场
        wrapper.eq("deleted", 0);
        return (int) this.count(wrapper);
    }

    @Override
    public EntryRecord getByMemberCardId(Long memberCardId) {
        QueryWrapper<EntryRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("member_card_id", memberCardId);
        wrapper.eq("status", 1); // 已入场但未出场
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("entry_time");
        wrapper.last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    public EntryRecord getByTicketSaleId(Long ticketSaleId) {
        QueryWrapper<EntryRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("ticket_sale_id", ticketSaleId);
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("entry_time");
        wrapper.last("LIMIT 1");
        return this.getOne(wrapper);
    }
}


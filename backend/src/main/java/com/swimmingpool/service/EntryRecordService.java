package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.EntryRecord;
import com.swimmingpool.dto.EntryDTO;

public interface EntryRecordService extends IService<EntryRecord> {
    EntryRecord entry(EntryDTO dto);
    EntryRecord exit(Long entryRecordId);
    Integer getCurrentInsideCount();
    EntryRecord getByMemberCardId(Long memberCardId);
    EntryRecord getByTicketSaleId(Long ticketSaleId);
}


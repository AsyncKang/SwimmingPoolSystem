package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.TicketSale;
import com.swimmingpool.dto.TicketSaleDTO;

public interface TicketSaleService extends IService<TicketSale> {
    TicketSale createSale(TicketSaleDTO dto);
}


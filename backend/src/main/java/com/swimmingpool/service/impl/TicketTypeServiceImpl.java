package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.TicketType;
import com.swimmingpool.mapper.TicketTypeMapper;
import com.swimmingpool.service.TicketTypeService;
import org.springframework.stereotype.Service;

@Service
public class TicketTypeServiceImpl extends ServiceImpl<TicketTypeMapper, TicketType> implements TicketTypeService {
}


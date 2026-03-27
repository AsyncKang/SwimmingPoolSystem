package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.MemberCard;
import com.swimmingpool.mapper.MemberCardMapper;
import com.swimmingpool.service.MemberCardService;
import org.springframework.stereotype.Service;

@Service
public class MemberCardServiceImpl extends ServiceImpl<MemberCardMapper, MemberCard> implements MemberCardService {
}


package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.Promotion;
import com.swimmingpool.mapper.PromotionMapper;
import com.swimmingpool.service.PromotionService;
import org.springframework.stereotype.Service;

@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionMapper, Promotion> implements PromotionService {
}


package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.Coach;
import com.swimmingpool.mapper.CoachMapper;
import com.swimmingpool.service.CoachService;
import org.springframework.stereotype.Service;

@Service
public class CoachServiceImpl extends ServiceImpl<CoachMapper, Coach> implements CoachService {
}


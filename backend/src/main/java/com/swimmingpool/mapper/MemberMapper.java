package com.swimmingpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swimmingpool.entity.Member;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}


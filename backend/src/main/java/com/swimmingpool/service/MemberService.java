package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.Member;

public interface MemberService extends IService<Member> {
    Member createMember(Member member);
    String generateMemberNo();
}


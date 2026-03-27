package com.swimmingpool.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.entity.Member;
import com.swimmingpool.mapper.MemberMapper;
import com.swimmingpool.service.MemberService;
import org.springframework.stereotype.Service;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {
    
    @Override
    public Member createMember(Member member) {
        if (member.getMemberNo() == null || member.getMemberNo().isEmpty()) {
            member.setMemberNo(generateMemberNo());
        }
        
        // 验证手机号格式
        String phone = member.getPhone();
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("手机号不能为空");
        }
        // 移除可能的空格和特殊字符
        phone = phone.trim().replaceAll("[\\s-]", "");
        if (phone.length() != 11 || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new RuntimeException("手机号必须是11位数字且以1开头");
        }
        member.setPhone(phone);
        
        // 检查手机号是否已存在
        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone);
        wrapper.eq("deleted", 0);
        Member exist = this.getOne(wrapper);
        if (exist != null) {
            throw new RuntimeException("该手机号已注册");
        }
        this.save(member);
        return member;
    }

    @Override
    public String generateMemberNo() {
        String prefix = "M" + DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String suffix = RandomUtil.randomNumbers(4);
        String memberNo = prefix + suffix;
        
        // 检查是否已存在
        QueryWrapper<Member> wrapper = new QueryWrapper<>();
        wrapper.eq("member_no", memberNo);
        while (this.count(wrapper) > 0) {
            suffix = RandomUtil.randomNumbers(4);
            memberNo = prefix + suffix;
            wrapper.clear();
            wrapper.eq("member_no", memberNo);
        }
        return memberNo;
    }
}


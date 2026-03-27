package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.CourseEnrollment;
import com.swimmingpool.entity.Member;
import com.swimmingpool.exception.BusinessException;
import com.swimmingpool.service.CourseEnrollmentService;
import com.swimmingpool.service.MemberService;
import com.swimmingpool.vo.CourseEnrollmentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/course-enrollment")
public class CourseEnrollmentController {
    
    @Autowired
    private CourseEnrollmentService courseEnrollmentService;
    
    @Autowired
    private MemberService memberService;

    @PostMapping("/enroll")
    public Result<CourseEnrollment> enroll(
            @RequestParam Long courseId,
            @RequestParam String memberNo,
            @RequestParam Integer paymentMethod) {
        // 通过会员编号查找会员ID
        QueryWrapper<Member> memberWrapper = new QueryWrapper<>();
        memberWrapper.eq("member_no", memberNo);
        memberWrapper.eq("deleted", 0);
        Member member = memberService.getOne(memberWrapper);
        if (member == null) {
            throw new BusinessException("会员不存在，请检查会员编号是否正确");
        }
        if (member.getStatus() != 1) {
            throw new BusinessException("会员已被禁用");
        }
        CourseEnrollment enrollment = courseEnrollmentService.enroll(courseId, member.getId(), paymentMethod);
        return Result.success(enrollment);
    }

    @PostMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        courseEnrollmentService.cancelEnrollment(id);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<CourseEnrollmentVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) Integer status) {
        Page<CourseEnrollment> page = new Page<>(current, size);
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (courseId != null) {
            wrapper.eq("course_id", courseId);
        }
        if (memberNo != null && !memberNo.isEmpty()) {
            // 通过会员编号查找会员ID
            QueryWrapper<Member> memberWrapper = new QueryWrapper<>();
            memberWrapper.eq("member_no", memberNo);
            memberWrapper.eq("deleted", 0);
            Member member = memberService.getOne(memberWrapper);
            if (member != null) {
                wrapper.eq("member_id", member.getId());
            } else {
                // 如果找不到会员，返回空结果
                wrapper.eq("member_id", -1);
            }
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("enrollment_time");
        Page<CourseEnrollment> result = courseEnrollmentService.page(page, wrapper);
        
        // 转换为VO并填充会员编号和姓名
        List<CourseEnrollment> enrollments = result.getRecords();
        if (enrollments.isEmpty()) {
            return Result.success(new PageResult<>(result.getTotal(), new java.util.ArrayList<>()));
        }
        
        // 批量查询会员信息
        Set<Long> memberIds = enrollments.stream()
                .map(CourseEnrollment::getMemberId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        Map<Long, Member> memberMap = new java.util.HashMap<>();
        if (!memberIds.isEmpty()) {
            QueryWrapper<Member> memberWrapper = new QueryWrapper<>();
            memberWrapper.in("id", memberIds);
            memberWrapper.eq("deleted", 0);
            List<Member> members = memberService.list(memberWrapper);
            if (members != null && !members.isEmpty()) {
                memberMap = members.stream()
                        .collect(Collectors.toMap(Member::getId, m -> m));
            }
        }
        
        // 转换为VO
        final Map<Long, Member> finalMemberMap = memberMap;
        List<CourseEnrollmentVO> voList = enrollments.stream().map(enrollment -> {
            CourseEnrollmentVO vo = new CourseEnrollmentVO();
            BeanUtils.copyProperties(enrollment, vo);
            if (enrollment.getMemberId() != null) {
                Member member = finalMemberMap.get(enrollment.getMemberId());
                if (member != null) {
                    vo.setMemberNo(member.getMemberNo());
                    vo.setMemberName(member.getName());
                }
            }
            return vo;
        }).collect(Collectors.toList());
        
        Page<CourseEnrollmentVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return Result.success(new PageResult<>(voPage.getTotal(), voPage.getRecords()));
    }

    @GetMapping("/by-course/{courseId}")
    public Result<List<CourseEnrollment>> getByCourse(@PathVariable Long courseId) {
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId);
        wrapper.eq("status", 1);
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("enrollment_time");
        List<CourseEnrollment> list = courseEnrollmentService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/by-member/{memberId}")
    public Result<List<CourseEnrollment>> getByMember(@PathVariable Long memberId) {
        QueryWrapper<CourseEnrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.eq("status", 1);
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("enrollment_time");
        List<CourseEnrollment> list = courseEnrollmentService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<CourseEnrollment> getById(@PathVariable Long id) {
        CourseEnrollment enrollment = courseEnrollmentService.getById(id);
        return Result.success(enrollment);
    }
}


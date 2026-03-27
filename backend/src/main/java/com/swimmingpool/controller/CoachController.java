package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.Coach;
import com.swimmingpool.service.CoachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coach")
public class CoachController {
    
    @Autowired
    private CoachService coachService;

    @PostMapping
    public Result<Coach> save(@RequestBody Coach coach) {
        coachService.save(coach);
        return Result.success(coach);
    }

    @GetMapping("/page")
    public Result<PageResult<Coach>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<Coach> page = new Page<>(current, size);
        QueryWrapper<Coach> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Coach> result = coachService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Coach>> list(@RequestParam(required = false) Integer status) {
        QueryWrapper<Coach> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        List<Coach> list = coachService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Coach> getById(@PathVariable Long id) {
        Coach coach = coachService.getById(id);
        return Result.success(coach);
    }

    @PutMapping
    public Result<Coach> update(@RequestBody Coach coach) {
        coachService.updateById(coach);
        return Result.success(coach);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        coachService.removeById(id);
        return Result.success();
    }
}


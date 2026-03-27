package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.dto.LockerUseDTO;
import com.swimmingpool.entity.Locker;
import com.swimmingpool.service.LockerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locker")
public class LockerController {
    
    @Autowired
    private LockerService lockerService;

    @PostMapping
    public Result<Locker> save(@RequestBody Locker locker) {
        lockerService.save(locker);
        return Result.success(locker);
    }

    @PostMapping("/assign")
    public Result<Locker> assignLocker(@RequestBody LockerUseDTO dto) {
        Locker locker = lockerService.assignLocker(dto);
        return Result.success(locker);
    }

    @PostMapping("/release/{id}")
    public Result<?> releaseLocker(@PathVariable Long id) {
        lockerService.releaseLocker(id);
        return Result.success();
    }

    @PostMapping("/open")
    public Result<Locker> openLocker(@RequestParam String bindCode) {
        Locker locker = lockerService.openLocker(bindCode);
        return Result.success(locker);
    }

    @GetMapping("/page")
    public Result<PageResult<Locker>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String lockerNo,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) Integer status) {
        Page<Locker> page = new Page<>(current, size);
        QueryWrapper<Locker> wrapper = new QueryWrapper<>();
        if (lockerNo != null && !lockerNo.isEmpty()) {
            wrapper.like("locker_no", lockerNo);
        }
        if (area != null && !area.isEmpty()) {
            wrapper.eq("area", area);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByAsc("locker_no");
        Page<Locker> result = lockerService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/list")
    public Result<List<Locker>> list(
            @RequestParam(required = false) String area,
            @RequestParam(required = false) Integer status) {
        QueryWrapper<Locker> wrapper = new QueryWrapper<>();
        if (area != null && !area.isEmpty()) {
            wrapper.eq("area", area);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.eq("deleted", 0);
        wrapper.orderByAsc("locker_no");
        List<Locker> list = lockerService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/available")
    public Result<List<Locker>> getAvailableLockers(@RequestParam(required = false) String area) {
        QueryWrapper<Locker> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0); // 空闲
        if (area != null && !area.isEmpty()) {
            wrapper.eq("area", area);
        }
        wrapper.eq("deleted", 0);
        wrapper.orderByAsc("locker_no");
        List<Locker> list = lockerService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Locker> getById(@PathVariable Long id) {
        Locker locker = lockerService.getById(id);
        return Result.success(locker);
    }

    @PutMapping
    public Result<Locker> update(@RequestBody Locker locker) {
        lockerService.updateById(locker);
        return Result.success(locker);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        lockerService.removeById(id);
        return Result.success();
    }
}


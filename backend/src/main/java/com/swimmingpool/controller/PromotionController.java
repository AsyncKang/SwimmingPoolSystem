package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.Promotion;
import com.swimmingpool.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/promotion")
public class PromotionController {
    
    @Autowired
    private PromotionService promotionService;

    @GetMapping("/list")
    public Result<List<Promotion>> list(@RequestParam(required = false) Integer status) {
        QueryWrapper<Promotion> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        LocalDateTime now = LocalDateTime.now();
        wrapper.and(w -> w.isNull("start_time").or().le("start_time", now))
               .and(w -> w.isNull("end_time").or().ge("end_time", now));
        wrapper.orderByDesc("create_time");
        List<Promotion> list = promotionService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<Promotion>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String promotionName,
            @RequestParam(required = false) Integer status) {
        Page<Promotion> page = new Page<>(current, size);
        QueryWrapper<Promotion> wrapper = new QueryWrapper<>();
        if (promotionName != null && !promotionName.isEmpty()) {
            wrapper.like("promotion_name", promotionName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Promotion> result = promotionService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Promotion> getById(@PathVariable Long id) {
        Promotion promotion = promotionService.getById(id);
        return Result.success(promotion);
    }

    @PostMapping
    public Result<Promotion> save(@RequestBody Promotion promotion) {
        promotionService.save(promotion);
        return Result.success(promotion);
    }

    @PutMapping
    public Result<Promotion> update(@RequestBody Promotion promotion) {
        promotionService.updateById(promotion);
        return Result.success(promotion);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        promotionService.removeById(id);
        return Result.success();
    }
}


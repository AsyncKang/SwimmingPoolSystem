package com.swimmingpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swimmingpool.common.PageResult;
import com.swimmingpool.common.Result;
import com.swimmingpool.entity.TicketType;
import com.swimmingpool.service.TicketTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ticket-type")
public class TicketTypeController {
    
    @Autowired
    private TicketTypeService ticketTypeService;

    @GetMapping("/list")
    public Result<List<TicketType>> list(@RequestParam(required = false) Integer status) {
        QueryWrapper<TicketType> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        List<TicketType> list = ticketTypeService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<TicketType>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String typeName,
            @RequestParam(required = false) Integer status) {
        Page<TicketType> page = new Page<>(current, size);
        QueryWrapper<TicketType> wrapper = new QueryWrapper<>();
        if (typeName != null && !typeName.isEmpty()) {
            wrapper.like("type_name", typeName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<TicketType> result = ticketTypeService.page(page, wrapper);
        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<TicketType> getById(@PathVariable Long id) {
        TicketType ticketType = ticketTypeService.getById(id);
        return Result.success(ticketType);
    }

    @PostMapping
    public Result<TicketType> save(@RequestBody TicketType ticketType) {
        ticketTypeService.save(ticketType);
        return Result.success(ticketType);
    }

    @PutMapping
    public Result<TicketType> update(@RequestBody TicketType ticketType) {
        ticketTypeService.updateById(ticketType);
        return Result.success(ticketType);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        ticketTypeService.removeById(id);
        return Result.success();
    }
}


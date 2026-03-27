package com.swimmingpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swimmingpool.dto.LockerUseDTO;
import com.swimmingpool.entity.Locker;
import com.swimmingpool.exception.BusinessException;
import com.swimmingpool.mapper.LockerMapper;
import com.swimmingpool.service.LockerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LockerServiceImpl extends ServiceImpl<LockerMapper, Locker> implements LockerService {
    
    @Override
    @Transactional
    public Locker assignLocker(LockerUseDTO dto) {
        Locker locker;
        
        // 如果指定了储物柜ID，直接使用该储物柜
        if (dto.getLockerId() != null) {
            locker = this.getById(dto.getLockerId());
            if (locker == null) {
                throw new BusinessException("储物柜不存在");
            }
            if (locker.getStatus() != 0) {
                throw new BusinessException("该储物柜不是空闲状态，无法分配");
            }
        } else {
            // 如果没有指定储物柜ID，查找空闲的储物柜
            QueryWrapper<Locker> wrapper = new QueryWrapper<>();
            wrapper.eq("status", 0); // 空闲
            if (dto.getArea() != null && !dto.getArea().isEmpty()) {
                wrapper.eq("area", dto.getArea());
            }
            wrapper.eq("deleted", 0);
            wrapper.last("LIMIT 1");
            locker = this.getOne(wrapper);
            
            if (locker == null) {
                throw new BusinessException("该区域暂无空闲储物柜");
            }
        }

        // 检查绑定码是否已被使用
        if (dto.getBindCode() != null && !dto.getBindCode().trim().isEmpty()) {
            QueryWrapper<Locker> bindCodeWrapper = new QueryWrapper<>();
            bindCodeWrapper.eq("bind_code", dto.getBindCode().trim());
            bindCodeWrapper.eq("status", 1); // 使用中
            bindCodeWrapper.eq("deleted", 0);
            bindCodeWrapper.ne("id", locker.getId()); // 排除当前储物柜
            Locker existingLocker = this.getOne(bindCodeWrapper);
            if (existingLocker != null) {
                throw new BusinessException("该绑定码已被其他储物柜使用");
            }
        }

        // 设置储物柜状态为使用中
        locker.setStatus(1); // 使用中
        locker.setBindCode(dto.getBindCode() != null ? dto.getBindCode().trim() : null);
        // 使用前端传递的开锁方式
        locker.setOpenMethod(dto.getOpenMethod() != null ? dto.getOpenMethod() : 1); // 默认手环
        locker.setStartTime(LocalDateTime.now());
        
        this.updateById(locker);
        return locker;
    }

    @Override
    @Transactional
    public void releaseLocker(Long lockerId) {
        Locker locker = this.getById(lockerId);
        if (locker == null) {
            throw new BusinessException("储物柜不存在");
        }
        
        // 使用 UpdateWrapper 强制更新 null 值
        UpdateWrapper<Locker> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", lockerId);
        updateWrapper.set("status", 0); // 空闲
        updateWrapper.set("open_method", null); // 重置开锁方式
        updateWrapper.set("bind_code", null); // 重置绑定码
        updateWrapper.set("start_time", null); // 重置开始时间
        updateWrapper.set("end_time", LocalDateTime.now()); // 设置结束时间
        
        this.update(updateWrapper);
    }

    @Override
    public Locker openLocker(String bindCode) {
        QueryWrapper<Locker> wrapper = new QueryWrapper<>();
        wrapper.eq("bind_code", bindCode);
        wrapper.eq("status", 1); // 使用中
        wrapper.eq("deleted", 0);
        Locker locker = this.getOne(wrapper);
        if (locker == null) {
            throw new BusinessException("储物柜不存在或未在使用");
        }
        return locker;
    }
}


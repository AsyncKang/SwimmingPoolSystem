package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.Locker;
import com.swimmingpool.dto.LockerUseDTO;

public interface LockerService extends IService<Locker> {
    Locker assignLocker(LockerUseDTO dto);
    void releaseLocker(Long lockerId);
    Locker openLocker(String bindCode);
}


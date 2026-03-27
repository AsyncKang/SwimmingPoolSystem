package com.swimmingpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swimmingpool.entity.Admin;

public interface AdminService extends IService<Admin> {
    String login(String username, String password);
    Admin getByUsername(String username);
}


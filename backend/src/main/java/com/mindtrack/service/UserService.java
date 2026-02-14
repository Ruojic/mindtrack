package com.mindtrack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mindtrack.dto.LoginRequest;
import com.mindtrack.dto.RegisterRequest;
import com.mindtrack.entity.User;
import com.mindtrack.vo.LoginResponse;

public interface UserService extends IService<User> {
    
    LoginResponse login(LoginRequest request);
    
    void register(RegisterRequest request);
    
    User getByUsername(String username);
}

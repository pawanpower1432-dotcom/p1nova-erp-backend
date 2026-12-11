package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoAuthUserDTO;

import java.util.List;

public interface DemoAuthService {

    List<DemoAuthUserDTO> getAllDemoUsers();

    DemoAuthUserDTO getDemoUserById(Long userId);
}
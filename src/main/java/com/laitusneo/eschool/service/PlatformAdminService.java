package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.LoginRequest;
import com.laitusneo.eschool.dto.RegisterRequest;
import com.laitusneo.eschool.dto.UpdatePlatformAdminRequest;
import com.laitusneo.eschool.entity.PlatformAdmin;
import com.laitusneo.eschool.repository.PlatformAdminRepository;
import com.laitusneo.eschool.util.JwtUtil;
import com.laitusneo.eschool.repository.PlatformAdminRepository;
import com.laitusneo.eschool.util.JwtUtil;

public interface PlatformAdminService {

    String register(RegisterRequest request);

    String login(LoginRequest request);

    PlatformAdmin findByUsername(String username);

    String updatePlatformAdmin(String username, UpdatePlatformAdminRequest request);

    String deletePlatformAdmin(String username);
}
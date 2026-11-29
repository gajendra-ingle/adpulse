package com.adpulse.auth.service;

import com.adpulse.auth.dto.UserResponse;
import com.adpulse.auth.mapper.UserMapper;
import com.adpulse.common.dto.PageResponse;
import com.adpulse.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userMapper.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(int page, int size) {
        List<UserResponse> users = userMapper.findPage(size, (long) page * size).stream()
                .map(UserResponse::from)
                .toList();
        return PageResponse.of(users, page, size, userMapper.countAll());
    }
}

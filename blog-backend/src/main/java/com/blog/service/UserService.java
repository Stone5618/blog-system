package com.blog.service;

import com.blog.dto.LoginDTO;
import com.blog.dto.RegisterDTO;
import com.blog.entity.User;
import com.blog.vo.UserVO;

public interface UserService {
    UserVO register(RegisterDTO registerDTO);

    String login(LoginDTO loginDTO);

    UserVO getUserInfo(Long userId);

    UserVO getUserInfoByUsername(String username);

    UserVO updateUser(Long userId, User user);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    UserVO getCurrentUser(String token);
}

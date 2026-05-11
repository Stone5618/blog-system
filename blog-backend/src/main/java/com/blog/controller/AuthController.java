package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.LoginDTO;
import com.blog.dto.RegisterDTO;
import com.blog.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO registerDTO) {
        return Result.success("注册成功", null);
    }

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success("登录成功", null);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出登录成功", null);
    }

    @GetMapping("/userinfo")
    public Result<UserVO> getUserInfo() {
        return Result.success(null);
    }
}

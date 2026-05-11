package com.blog.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String nickname;
    private String bio;
    private String role;
    private LocalDateTime createTime;
}

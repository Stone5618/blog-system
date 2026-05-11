package com.blog.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleVO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Long categoryId;
    private String categoryName;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private Integer viewCount;
    private Integer isTop;
    private Integer isRecommend;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<TagVO> tags;
}

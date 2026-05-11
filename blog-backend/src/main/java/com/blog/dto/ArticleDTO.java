package com.blog.dto;

import lombok.Data;
import java.util.List;

@Data
public class ArticleDTO {
    private Long id;

    private String title;

    private String content;

    private String summary;

    private String coverImage;

    private Long categoryId;

    private List<Long> tagIds;

    private Integer isTop;

    private Integer isRecommend;

    private Integer status;
}

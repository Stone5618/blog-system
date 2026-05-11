package com.blog.common;

public class Constants {
    public static final String JWT_TOKEN = "token";
    public static final String USER_INFO = "user_info";

    public static final String CACHE_ARTICLE_LIST = "article:list:";
    public static final String CACHE_ARTICLE = "article:";
    public static final String CACHE_CATEGORY_ALL = "category:all";
    public static final String CACHE_TAG_ALL = "tag:all";

    public static final Integer ARTICLE_STATUS_DRAFT = 0;
    public static final Integer ARTICLE_STATUS_PUBLISHED = 1;

    public static final Integer COMMENT_STATUS_PENDING = 0;
    public static final Integer COMMENT_STATUS_APPROVED = 1;

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";

    public static final Integer USER_STATUS_NORMAL = 1;
    public static final Integer USER_STATUS_DISABLED = 0;
}

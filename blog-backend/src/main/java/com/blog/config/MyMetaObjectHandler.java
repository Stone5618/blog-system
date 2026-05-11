package com.blog.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        log.info("开始执行自动填充插入操作...");
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        // 默认值
        if (metaObject.hasSetter("status")) {
            Object status = this.getFieldValByName("status", metaObject);
            if (status == null) {
                this.strictInsertFill(metaObject, "status", Integer.class, 1);
            }
        }
        if (metaObject.hasSetter("viewCount")) {
            Object viewCount = this.getFieldValByName("viewCount", metaObject);
            if (viewCount == null) {
                this.strictInsertFill(metaObject, "viewCount", Integer.class, 0);
            }
        }
        if (metaObject.hasSetter("deleted")) {
            Object deleted = this.getFieldValByName("deleted", metaObject);
            if (deleted == null) {
                this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
            }
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        log.info("开始执行自动填充更新操作...");
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}

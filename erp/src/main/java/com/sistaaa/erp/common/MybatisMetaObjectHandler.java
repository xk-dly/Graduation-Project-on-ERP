package com.sistaaa.erp.common;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.sistaaa.erp.security.LoginUserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MybatisMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        strictInsertFill(metaObject, "createdAt", LocalDateTime.class, now);
        strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, now);
        strictInsertFill(metaObject, "isDeleted", Integer.class, 0);

        Long userId = LoginUserContext.getUserIdOrNull();
        if (userId != null) {
            strictInsertFill(metaObject, "createdBy", Long.class, userId);
            strictInsertFill(metaObject, "updatedBy", Long.class, userId);
        }

        if (metaObject.hasSetter("recordId") && getFieldValByName("recordId", metaObject) == null) {
            String entityName = metaObject.getOriginalObject().getClass().getSimpleName();
            strictInsertFill(metaObject, "recordId", String.class,
                    RecordIdGenerator.generate(entityName, null));
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, LocalDateTime.now());
        Long userId = LoginUserContext.getUserIdOrNull();
        if (userId != null) {
            strictUpdateFill(metaObject, "updatedBy", Long.class, userId);
        }
    }
}

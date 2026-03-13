package com.dihuan.dihuan_config_manage_platform_common.mybatisplus;


import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class MybatisMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        Object autoFill = getFieldValByName("autoFill", metaObject);
        if(autoFill == null||(boolean)autoFill==true){
            this.strictInsertFill(metaObject,"createTime",Date.class,new Date());
            this.strictInsertFill(metaObject,"updateTime", Date.class,new Date());
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject,"updateTime",Date.class,new Date());
    }


}

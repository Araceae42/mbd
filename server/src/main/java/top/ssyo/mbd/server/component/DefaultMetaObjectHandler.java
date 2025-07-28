package top.ssyo.mbd.server.component;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DefaultMetaObjectHandler implements MetaObjectHandler {

  @Override
  public void insertFill(MetaObject metaObject) {
    if (metaObject.getValue("createTime") == null) {
      this.setFieldValByName("createTime", LocalDateTime.now(), metaObject);
    }
    if (metaObject.getValue("updateTime") == null) {
      this.setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
    }
  }

  @Override
  public void updateFill(MetaObject metaObject) {
    this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
  }
}
